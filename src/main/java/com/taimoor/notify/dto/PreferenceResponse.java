package com.taimoor.notify.dto;

import java.time.Instant;

/** Response for a user's channel preferences. */
public record PreferenceResponse(
        String userId,
        boolean emailEnabled,
        boolean inAppEnabled,
        Instant updatedAt) {
}
