package com.quizapp.controller;

import com.quizapp.dto.AdminOverviewDto;
import com.quizapp.service.AdminOverviewService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** The admin dashboard: what's waiting and how the app is doing. ADMIN only (/api/admin/**). */
@RestController
@RequestMapping("/api/admin/overview")
public class AdminOverviewController {

    private final AdminOverviewService overviewService;

    public AdminOverviewController(AdminOverviewService overviewService) {
        this.overviewService = overviewService;
    }

    @GetMapping
    public AdminOverviewDto get() {
        return overviewService.build();
    }
}
