package com.quizapp.controller;

import com.quizapp.dto.AdventDto.*;
import com.quizapp.service.AdventAdminService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

/** The game master's side of the advent calendar. /api/admin/** is already admin-only in SecurityConfig. */
@RestController
@RequestMapping("/api/admin/advent")
public class AdminAdventController {

    private final AdventAdminService adminService;

    public AdminAdventController(AdventAdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping
    public AdminSeasonDto season() {
        return adminService.season();
    }

    /** Draw the extra prize again, leaving out everyone drawn before (and the top three). */
    @PostMapping("/draw/redraw")
    public AdminSeasonDto redraw() {
        return adminService.redraw();
    }

    @GetMapping("/days/{day}")
    public AdminDayDto day(@PathVariable int day) {
        return adminService.day(day);
    }

    @PutMapping("/days/{day}")
    public AdminDayDto save(@PathVariable int day, @RequestBody AdminDayRequest request) {
        return adminService.saveDay(day, request);
    }

    @GetMapping("/test")
    public TestModeDto testMode() {
        return adminService.testMode();
    }

    @PutMapping("/test")
    public TestModeDto setTestDate(@RequestBody TestDateRequest request) {
        return adminService.setTestDate(request.date());
    }

    @PostMapping("/test/reset")
    public TestModeDto resetTestData() {
        return adminService.resetTestData();
    }

    @GetMapping("/days/{day}/review")
    public ReviewDto review(@PathVariable int day) {
        return adminService.review(day);
    }

    @PutMapping("/days/{day}/decision")
    public ReviewDto decide(@PathVariable int day, @RequestBody DecisionRequest request) {
        return adminService.decide(day, request);
    }

    @PutMapping("/days/{day}/group")
    public ReviewDto group(@PathVariable int day, @RequestBody GroupRequest request) {
        return adminService.group(day, request);
    }

    @PostMapping("/complaints/{id}/accept")
    public ReviewDto acceptComplaint(@PathVariable long id, @RequestBody(required = false) ComplaintAcceptRequest request) {
        return adminService.acceptComplaint(id, request == null ? null : request.answerIndex());
    }

    @PostMapping("/complaints/{id}/reject")
    public ReviewDto rejectComplaint(@PathVariable long id, @RequestBody(required = false) ComplaintRejectRequest request) {
        return adminService.rejectComplaint(id, request == null ? null : request.note());
    }

    @PostMapping("/complaints/{id}/reopen")
    public ReviewDto reopenComplaint(@PathVariable long id) {
        return adminService.reopenComplaint(id);
    }

    @GetMapping("/change-requests")
    public List<AdminChangeRequestDto> changeRequests() {
        return adminService.changeRequests();
    }

    @PostMapping("/change-requests/{id}/accept")
    public List<AdminChangeRequestDto> acceptChange(@PathVariable long id, @RequestBody(required = false) ChangeRequestDecision request) {
        return adminService.decideChange(id, true, request == null ? null : request.note());
    }

    @PostMapping("/change-requests/{id}/reject")
    public List<AdminChangeRequestDto> rejectChange(@PathVariable long id, @RequestBody(required = false) ChangeRequestDecision request) {
        return adminService.decideChange(id, false, request == null ? null : request.note());
    }

    @PostMapping("/days/{day}/approve")
    public ReviewDto approve(@PathVariable int day, @RequestBody ApproveRequest request) {
        return adminService.approve(day, request.approved());
    }
}
