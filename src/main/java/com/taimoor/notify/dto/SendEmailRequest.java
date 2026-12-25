package com.taimoor.notify.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Map;

/** Request body for POST /api/v1/emails. */
public record SendEmailRequest(
        @NotBlank(message = "Recipient email is required")
        @Email(message = "Recipient must be a valid email address")
        String to,

        @NotBlank(message = "Template key is required")
        String templateKey,

        /** Template variables, e.g. {"name": "Taimoor"} for the welcome template. */
        Map<String, String> variables,

        /** Optional subject override; the template subject is used when absent. */
        @Size(max = 200, message = "Subject must be at most 200 characters")
        String subjectOverride) {
}
