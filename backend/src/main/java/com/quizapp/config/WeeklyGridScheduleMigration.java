package com.quizapp.config;

import com.quizapp.service.WeeklyGridScheduleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * One-off move from "every grid has a fixed week" to "grids are an undated pool, and weekly_grid_slots says which
 * grid each week gets" (see WeeklyGridScheduleService). Runs at startup, after Hibernate's ddl-auto=update has
 * created weekly_grid_slots and before the web server or the scheduler start, so no request can draw a week
 * before the old dates are carried over.
 *
 * 1. grids.week_start_date was NOT NULL. ddl-auto=update adds columns but never relaxes a constraint, so new
 *    undated grids would fail to insert in Postgres without this explicit ALTER. Checked every startup, run once.
 * 2. Every grid with a date gets a slot for that date's week - past weeks so the archive and the weekly standings
 *    still show the right grid per week, the current week, and future weeks so what an admin had planned stays
 *    planned. Two grids on the same week (the old form refused that, but just in case): the oldest keeps it, the
 *    other just joins the pool. Grids keep their old date in the column, untouched, as a record.
 *    Runs only while weekly_grid_slots is still empty - once there's any slot the schedule is live, and re-running
 *    would bring back old dates an admin has since changed.
 */
@Component
public class WeeklyGridScheduleMigration implements SmartInitializingSingleton {

    private static final Logger log = LoggerFactory.getLogger(WeeklyGridScheduleMigration.class);

    private final JdbcTemplate jdbc;
    private final TransactionTemplate transaction;

    public WeeklyGridScheduleMigration(JdbcTemplate jdbc, PlatformTransactionManager transactionManager) {
        this.jdbc = jdbc;
        this.transaction = new TransactionTemplate(transactionManager);
    }

    @Override
    public void afterSingletonsInstantiated() {
        relaxLegacyDateColumn();
        try {
            transaction.executeWithoutResult(status -> carryOverDates());
        } catch (RuntimeException e) {
            log.error("Weekly grid migration failed - old grid dates were not carried over (will retry next startup)", e);
        }
    }

    public void relaxLegacyDateColumn() {
        try {
            List<String> nullable = jdbc.queryForList(
                    "SELECT is_nullable FROM information_schema.columns "
                            + "WHERE LOWER(table_name) = 'grids' AND LOWER(column_name) = 'week_start_date'",
                    String.class);
            if (nullable.stream().noneMatch("NO"::equalsIgnoreCase)) return;
            jdbc.execute("ALTER TABLE grids ALTER COLUMN week_start_date DROP NOT NULL");
            log.info("Weekly grid migration: grids.week_start_date is now nullable");
        } catch (RuntimeException e) {
            log.error("Weekly grid migration: could not drop NOT NULL on grids.week_start_date - creating undated grids will fail", e);
        }
    }

    public void carryOverDates() {
        Integer existing = jdbc.queryForObject("SELECT COUNT(*) FROM weekly_grid_slots", Integer.class);
        if (existing != null && existing > 0) return;

        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT id, week_start_date FROM grids WHERE week_start_date IS NOT NULL ORDER BY id");
        if (rows.isEmpty()) return;

        // Week (Monday) -> grid, the oldest grid winning a shared week.
        TreeMap<LocalDate, Long> gridByWeek = new TreeMap<>();
        for (Map<String, Object> row : rows) {
            LocalDate date = toLocalDate(row.get("week_start_date"));
            Long id = ((Number) row.get("id")).longValue();
            if (date != null) gridByWeek.putIfAbsent(WeeklyGridScheduleService.weekStart(date), id);
        }

        LocalDate today = LocalDate.now();
        Instant now = Instant.now();
        for (Map.Entry<LocalDate, Long> e : gridByWeek.entrySet()) {
            LocalDate week = e.getKey();
            // Assigned "as of" the week's Monday for weeks that have begun, so every attempt made during the week
            // counts as this week's; "now" for future ones, so an old test play doesn't lock them.
            Instant assignedAt = week.isAfter(today) ? now : week.atStartOfDay(ZoneId.systemDefault()).toInstant();
            jdbc.update("INSERT INTO weekly_grid_slots (week_start_date, grid_id, manual, assigned_at) VALUES (?, ?, ?, ?)",
                    Date.valueOf(week), e.getValue(), true, Timestamp.from(assignedAt));
        }
        log.info("Weekly grid migration: carried {} dated grid(s) over into weekly_grid_slots ({} dated grids in all)",
                gridByWeek.size(), rows.size());
    }

    private static LocalDate toLocalDate(Object value) {
        if (value == null) return null;
        if (value instanceof LocalDate d) return d;
        if (value instanceof Date d) return d.toLocalDate();
        if (value instanceof java.util.Date d) return new Date(d.getTime()).toLocalDate();
        return LocalDate.parse(value.toString().substring(0, 10));
    }
}
