package com.taimoor.notify.service;

import com.taimoor.notify.model.Channel;
import com.taimoor.notify.model.EmailMessage;
import com.taimoor.notify.model.Notification;
import com.taimoor.notify.model.NotificationPreference;
import com.taimoor.notify.repository.NotificationRepository;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Sends notifications and tracks them.
 *
 * <p>Delivery respects the user's preferences: a channel the user turned
 * off is skipped, never sent, and reported as skipped in the response. An
 * email notification is rendered from the {@code notification} template and
 * linked to its email row, so an email failure is visible on the
 * notification itself. Every send is persisted as one Notification row,
 * even if every channel was skipped — the row is the audit trail.
 */
@Service
public class NotificationService {

    private final NotificationRepository repository;
    private final PreferenceService preferenceService;
    private final EmailDeliveryService emailDeliveryService;

    public NotificationService(NotificationRepository repository,
                               PreferenceService preferenceService,
                               EmailDeliveryService emailDeliveryService) {
        this.repository = repository;
        this.preferenceService = preferenceService;
        this.emailDeliveryService = emailDeliveryService;
    }

    /** Result of one send: what delivered, what was skipped, and the row. */
    public record SendResult(Notification notification,
                             Set<Channel> delivered,
                             Set<Channel> skipped) {
    }

    @Transactional
    public SendResult sendNotification(String userId, String title, String body,
                                       Set<Channel> channels, String email) {
        if (channels.contains(Channel.EMAIL)
                && (email == null || email.isBlank())) {
            throw new IllegalArgumentException(
                    "An email address is required when the EMAIL channel is requested.");
        }
        NotificationPreference preference = preferenceService.getOrDefault(userId);
        Set<Channel> delivered = EnumSet.noneOf(Channel.class);
        Set<Channel> skipped = EnumSet.noneOf(Channel.class);
        String emailMessageId = null;

        if (channels.contains(Channel.IN_APP)) {
            if (preference.isInAppEnabled()) {
                delivered.add(Channel.IN_APP);
            } else {
                skipped.add(Channel.IN_APP);
            }
        }
        if (channels.contains(Channel.EMAIL)) {
            if (preference.isEmailEnabled()) {
                EmailMessage sent = emailDeliveryService.sendEmail(email, "notification",
                        Map.of("name", userId, "title", title, "body", body), null);
                emailMessageId = sent.getId().toString();
                delivered.add(Channel.EMAIL);
            } else {
                skipped.add(Channel.EMAIL);
            }
        }

        Notification notification = new Notification(
                userId, title, body, delivered, emailMessageId);
        notification = repository.save(notification);
        return new SendResult(notification, delivered, skipped);
    }

    @Transactional(readOnly = true)
    public Page<Notification> listNotifications(String userId, boolean unreadOnly, Pageable pageable) {
        return unreadOnly
                ? repository.findByUserIdAndReadFalse(userId, pageable)
                : repository.findByUserId(userId, pageable);
    }

    @Transactional(readOnly = true)
    public long unreadCount(String userId) {
        return repository.countByUserIdAndReadFalse(userId);
    }

    @Transactional
    public Notification markRead(UUID id) {
        Notification notification = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", id.toString()));
        notification.markRead();
        return repository.save(notification);
    }

    /** Marks every unread notification of a user as read; returns how many. */
    @Transactional
    public long markAllRead(String userId) {
        Page<Notification> unread = repository.findByUserIdAndReadFalse(
                userId, Pageable.unpaged());
        unread.forEach(Notification::markRead);
        repository.saveAll(unread.getContent());
        return unread.getTotalElements();
    }
}
