package com.quizapp.controller;

import com.quizapp.dto.WeeklyGridPlanDto;
import com.quizapp.service.WeeklyGridScheduleService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/** The admin planning page for Ukens grid - see WeeklyGridScheduleService. Under /api/admin, so admin-only. */
@RestController
@RequestMapping("/api/admin/weekly-grid")
public class AdminWeeklyGridController {

    private final WeeklyGridScheduleService scheduleService;

    public AdminWeeklyGridController(WeeklyGridScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @GetMapping("/plan")
    public WeeklyGridPlanDto plan() {
        return scheduleService.plan();
    }

    @PostMapping("/plan/{week}/reroll")
    public WeeklyGridPlanDto reroll(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate week) {
        scheduleService.reroll(week);
        return scheduleService.plan();
    }

    @PostMapping("/plan/{week}/choose")
    public WeeklyGridPlanDto choose(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate week,
                                    @RequestBody WeeklyGridPlanDto.ChooseRequest request) {
        scheduleService.choose(week, request.gridId());
        return scheduleService.plan();
    }

    @PostMapping("/plan/{week}/keep")
    public WeeklyGridPlanDto keep(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate week) {
        scheduleService.keep(week);
        return scheduleService.plan();
    }

    @GetMapping("/pool")
    public List<WeeklyGridPlanDto.PoolGrid> pool(@RequestParam(required = false) String search) {
        return scheduleService.pool(search);
    }
}
