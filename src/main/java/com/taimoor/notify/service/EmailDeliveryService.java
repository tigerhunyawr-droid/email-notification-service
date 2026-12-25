package com.taimoor.notify.service;

import com.taimoor.notify.config.NotificationProperties;
import com.taimoor.notify.email.EmailProvider;
import com.taimoor.notify.email.EmailSendException;
import com.taimoor.notify.email.OutgoingEmail;
import com.taimoor.notify.model.EmailMessage;
import com.taimoor.notify.model.EmailStatus;
import com.taimoor.notify.repository.EmailMessageRepository;
import com.taimoor.notify.template.TemplateService;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Sends templated email with retry and dead-lettering.
 *
 * <p>Flow: render the template → persist a QUEUED row (the audit trail) →
 * attempt delivery up to {@code notify.max-attempts} times with exponential
 * backoff → SENT on success, DEAD_LETTER when every attempt fails. A
 * dead letter is never retried automatically and never lost: the row keeps
 * the attempt count and the last error for inspection.
 */
@Service
public class EmailDeliveryService {

    private static final Logger log = LoggerFactory.getLogger(EmailDeliveryService.class);

    private final EmailProvider emailProvider;
    private final TemplateService templateService;
    private final EmailMessageRepository repository;
    private final NotificationProperties properties;

    public EmailDeliveryService(EmailProvider emailProvider,
                                TemplateService templateService,
                                EmailMessageRepository repository,
                                NotificationProperties properties) {
        this.emailProvider = emailProvider;
        this.templateService = templateService;
        this.repository = repository;
        this.properties = properties;
    }

    /**
     * Renders the template and delivers the email, retrying on failure.
     * Template errors (unknown key, missing variable) throw before any row
     * is written; a delivery failure after all attempts leaves the row in
     * DEAD_LETTER instead of throwing.
     */
    @Transactional
    public EmailMessage sendEmail(String recipient, String templateKey,
                                  Map<String, String> variables, String subjectOverride) {
        TemplateService.RenderedEmail rendered = templateService.render(templateKey, variables);
        String subject = subjectOverride != null && !subjectOverride.isBlank()
                ? subjectOverride : rendered.subject();
        EmailMessage message = new EmailMessage(recipient, subject, templateKey);
        message = repository.save(message);

        String lastError = null;
        int maxAttempts = properties.maxAttempts();
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            message.setAttempts(attempt);
            try {
                String providerId = emailProvider.send(new OutgoingEmail(
                        recipient, subject, rendered.htmlBody(), rendered.textBody()));
                message.setProviderMessageId(providerId);
                message.setLastError(null);
                message.setSentAt(Instant.now());
                message.setStatus(EmailStatus.SENT);
                return repository.save(message);
            } catch (EmailSendException ex) {
                lastError = ex.getMessage();
                message.setLastError(lastError);
                log.warn("Email {} to {} failed on attempt {}/{}: {}",
                        message.getId(), recipient, attempt, maxAttempts, lastError);
                if (attempt < maxAttempts) {
                    message.setStatus(EmailStatus.FAILED);
                    repository.save(message);
                    sleep(backoffDelayMs(attempt));
                }
            }
        }
        message.setStatus(EmailStatus.DEAD_LETTER);
        return repository.save(message);
    }

    @Transactional(readOnly = true)
    public EmailMessage getEmail(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Email message", id.toString()));
    }

    @Transactional(readOnly = true)
    public Page<EmailMessage> listEmails(EmailStatus status, Pageable pageable) {
        return status == null
                ? repository.findAll(pageable)
                : repository.findByStatus(status, pageable);
    }

    /** Exponential backoff: base * 2^(attempt-1), capped at 30 seconds. */
    long backoffDelayMs(int attempt) {
        long delay = properties.backoffBaseMs() * (1L << (attempt - 1));
        return Math.min(delay, 30_000L);
    }

    private void sleep(long millis) {
        if (millis <= 0) {
            return;
        }
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new EmailSendException("Send interrupted while waiting to retry", ex);
        }
    }
}
