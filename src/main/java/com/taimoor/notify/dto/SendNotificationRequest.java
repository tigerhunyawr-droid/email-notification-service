package com.taimoor.notify.dto;

import com.taimoor.notify.model.Channel;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.Set;

/** Request body for POST /api/v1/notifications. */
public record SendNotificationRequest(
        @NotBlank(message = "User id is required")
        String userId,

        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Title must be at most 200 characters")
        String title,

        @NotBlank(message = "Body is required")
        @Size(max = 2000, message = "Body must be at most 2000 characters")
        String body,

        /** Channels to deliver on, e.g. ["EMAIL", "IN_APP"]. */
        @NotEmpty(message = "At least one channel is required")
        Set<Channel> channels,

        /** Required when EMAIL is among the channels; ignored otherwise. */
        @Email(message = "Email must be a valid email address")
        String email) {
}
