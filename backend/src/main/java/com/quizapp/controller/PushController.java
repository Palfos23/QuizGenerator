package com.quizapp.controller;

import com.quizapp.dto.PushDeviceRequest;
import com.quizapp.dto.PushDeviceSettingsDto;
import com.quizapp.service.push.PushNotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

// Push notifications in the iOS app. Signed-in players only: falls under SecurityConfig's
// anyRequest().hasAnyRole("USER", "ADMIN") catch-all, which keeps guests out (they have no account to notify).
@RestController
@RequestMapping("/api/push")
public class PushController {

    private final PushNotificationService pushService;

    public PushController(PushNotificationService pushService) {
        this.pushService = pushService;
    }

    /** Registers this phone (or updates its settings) and returns what it gets notified about. */
    @PutMapping("/devices")
    public PushDeviceSettingsDto register(@RequestBody PushDeviceRequest request, Authentication authentication) {
        return pushService.register(authentication.getName(), request);
    }

    /** Called on sign-out, while the old sign-in still works. */
    @PostMapping("/devices/unregister")
    public ResponseEntity<Void> unregister(@RequestBody PushDeviceRequest request, Authentication authentication) {
        pushService.unregister(authentication.getName(), request.getToken());
        return ResponseEntity.noContent().build();
    }
}
