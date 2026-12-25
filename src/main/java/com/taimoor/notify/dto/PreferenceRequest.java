package com.taimoor.notify.dto;

/** Request body for PUT /api/v1/preferences/{userId}. */
public record PreferenceRequest(boolean emailEnabled, boolean inAppEnabled) {
}
