package com.taimoor.notify.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * One notification delivered to one user. A notification can travel on
 * several channels at once (email + in-app); {@code channels} records which
 * ones actually delivered. If the email channel was used, the sent email is
 * linked so the two can be traced together.
 */
@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /** Application user id — an opaque string, not a foreign key. */
    @Column(nullable = false, length = 100)
    private String userId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 2000)
    private String body;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "notification_channels",
            joinColumns = @JoinColumn(name = "notification_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "channel", nullable = false, length = 20)
    private Set<Channel> channels = new HashSet<>();

    @Column(nullable = false)
    private boolean read;

    /** EmailMessage id when the email channel delivered, otherwise null. */
    @Column(length = 36)
    private String emailMessageId;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected Notification() {
        // JPA
    }

    public Notification(String userId, String title, String body,
                        Set<Channel> channels, String emailMessageId) {
        this.userId = userId;
        this.title = title;
        this.body = body;
        this.channels = new HashSet<>(channels);
        this.emailMessageId = emailMessageId;
    }

    public UUID getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }

    public Set<Channel> getChannels() {
        return Set.copyOf(channels);
    }

    public boolean isRead() {
        return read;
    }

    public void markRead() {
        this.read = true;
    }

    public String getEmailMessageId() {
        return emailMessageId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
