package com.quizapp.service;

import com.quizapp.dto.AdminOverviewDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

// The admin dashboard's numbers. The database is shared with the other tests, so this checks the shape, not exact counts.
@SpringBootTest
class AdminOverviewServiceTest {

    @Autowired private AdminOverviewService overviewService;

    @Test
    void theOverviewHasTheCountersAndTheLastTwoWeeksOfTheDailyQuiz() {
        AdminOverviewDto o = overviewService.build();
        assertThat(o.today()).isEqualTo(LocalDate.now());
        assertThat(o.counts()).isNotNull();
        assertThat(o.counts().dailyAnswersPending()).isGreaterThanOrEqualTo(0);
        assertThat(o.counts().reportsOpen()).isGreaterThanOrEqualTo(0);
        assertThat(o.activity()).hasSize(14);
        assertThat(o.activity().get(13).date()).as("oldest first, ending today").isEqualTo(LocalDate.now());
        assertThat(o.playersToday()).isEqualTo(o.activity().get(13).players());
        assertThat(o.totalUsers()).isGreaterThanOrEqualTo(0);
        assertThat(o.advent()).isNotNull();
    }
}
