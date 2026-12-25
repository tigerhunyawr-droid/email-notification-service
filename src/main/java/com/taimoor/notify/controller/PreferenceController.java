package com.taimoor.notify.controller;

import com.taimoor.notify.dto.PreferenceRequest;
import com.taimoor.notify.dto.PreferenceResponse;
import com.taimoor.notify.model.NotificationPreference;
import com.taimoor.notify.service.PreferenceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Per-user channel preferences. GET returns the defaults (everything on)
 * for a user who never set anything; PUT upserts both flags at once.
 */
@RestController
@RequestMapping("/api/v1/preferences")
public class PreferenceController {

    private final PreferenceService preferenceService;

    public PreferenceController(PreferenceService preferenceService) {
        this.preferenceService = preferenceService;
    }

    @GetMapping("/{userId}")
    public PreferenceResponse getPreferences(@PathVariable String userId) {
        return toResponse(preferenceService.getOrDefault(userId));
    }

    @PutMapping("/{userId}")
    public PreferenceResponse updatePreferences(@PathVariable String userId,
                                                @RequestBody PreferenceRequest request) {
        return toResponse(preferenceService.upsert(
                userId, request.emailEnabled(), request.inAppEnabled()));
    }

    static PreferenceResponse toResponse(NotificationPreference preference) {
        return new PreferenceResponse(
                preference.getUserId(), preference.isEmailEnabled(),
                preference.isInAppEnabled(), preference.getUpdatedAt());
    }
}
