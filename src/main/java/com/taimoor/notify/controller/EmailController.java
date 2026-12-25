package com.taimoor.notify.controller;

import com.taimoor.notify.dto.PageResponse;
import com.taimoor.notify.dto.SendEmailRequest;
import com.taimoor.notify.dto.SendEmailResponse;
import com.taimoor.notify.model.EmailMessage;
import com.taimoor.notify.model.EmailStatus;
import com.taimoor.notify.service.EmailDeliveryService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Templated email: send one, look one up, or list them.
 *
 * <p>Sending is asynchronous in spirit but synchronous in this service:
 * POST returns 202 with the message's final status — SENT when the provider
 * accepted it, DEAD_LETTER when every attempt failed. Either way the row
 * is the audit trail.
 */
@RestController
@RequestMapping("/api/v1/emails")
public class EmailController {

    private final EmailDeliveryService emailDeliveryService;

    public EmailController(EmailDeliveryService emailDeliveryService) {
        this.emailDeliveryService = emailDeliveryService;
    }

    @PostMapping
    public ResponseEntity<SendEmailResponse> sendEmail(@Valid @RequestBody SendEmailRequest request) {
        EmailMessage message = emailDeliveryService.sendEmail(
                request.to(), request.templateKey(),
                request.variables(), request.subjectOverride());
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(toResponse(message));
    }

    @GetMapping("/{id}")
    public SendEmailResponse getEmail(@PathVariable UUID id) {
        return toResponse(emailDeliveryService.getEmail(id));
    }

    @GetMapping
    public PageResponse<SendEmailResponse> listEmails(
            @RequestParam(required = false) EmailStatus status,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<EmailMessage> page = emailDeliveryService.listEmails(status, pageable);
        return new PageResponse<>(
                page.map(EmailController::toResponse).getContent(),
                page.getNumber(), page.getSize(), page.getTotalElements(),
                page.getTotalPages(), page.isFirst(), page.isLast());
    }

    static SendEmailResponse toResponse(EmailMessage message) {
        return new SendEmailResponse(
                message.getId(), message.getRecipient(), message.getSubject(),
                message.getTemplateKey(), message.getStatus(), message.getAttempts(),
                message.getProviderMessageId(), message.getLastError(),
                message.getCreatedAt(), message.getSentAt());
    }
}
