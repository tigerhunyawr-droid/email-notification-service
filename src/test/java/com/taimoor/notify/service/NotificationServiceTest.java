package com.taimoor.notify.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.taimoor.notify.email.InMemoryEmailProvider;
import com.taimoor.notify.model.Channel;
import com.taimoor.notify.model.Notification;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Pageable;

@SpringBootTest
class NotificationServiceTest {

    @Autowired
    private NotificationService service;

    @Autowired
    private PreferenceService preferenceService;

    @Autowired
    private InMemoryEmailProvider provider;

    @Test
    void inAppOnlyCreatesNotificationWithoutEmail() {
        provider.clear();

        NotificationService.SendResult result = service.sendNotification(
                "user-1", "Hello", "Body", Set.of(Channel.IN_APP), null);

        assertThat(result.delivered()).containsExactly(Channel.IN_APP);
        assertThat(result.skipped()).isEmpty();
        assertThat(result.notification().getEmailMessageId()).isNull();
        assertThat(provider.getOutbox()).isEmpty();
        assertThat(service.unreadCount("user-1")).isEqualTo(1);
    }

    @Test
    void emailChannelSendsTemplatedEmailAndLinksIt() {
        provider.clear();

        NotificationService.SendResult result = service.sendNotification(
                "user-2", "Report ready", "Your report is ready.",
                Set.of(Channel.EMAIL), "user2@example.com");

        assertThat(result.delivered()).containsExactly(Channel.EMAIL);
        assertThat(result.notification().getEmailMessageId()).isNotBlank();
        assertThat(provider.getOutbox()).hasSize(1);
        assertThat(provider.getOutbox().get(0).subject()).isEqualTo("Report ready");
        assertThat(provider.getOutbox().get(0).htmlBody()).contains("Your report is ready.");
    }

    @Test
    void disabledEmailChannelIsSkippedAndNoMailIsSent() {
        provider.clear();
        preferenceService.upsert("user-3", false, true);

        NotificationService.SendResult result = service.sendNotification(
                "user-3", "Hello", "Body", Set.of(Channel.EMAIL, Channel.IN_APP),
                "user3@example.com");

        assertThat(result.delivered()).containsExactly(Channel.IN_APP);
        assertThat(result.skipped()).containsExactly(Channel.EMAIL);
        assertThat(provider.getOutbox()).isEmpty();
        assertThat(result.notification().getEmailMessageId()).isNull();
    }

    @Test
    void emailChannelWithoutAddressThrows() {
        assertThatThrownBy(() -> service.sendNotification(
                "user-4", "Hello", "Body", Set.of(Channel.EMAIL), null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("email address");
    }

    @Test
    void markReadAndMarkAllRead() {
        service.sendNotification("user-5", "One", "Body", Set.of(Channel.IN_APP), null);
        service.sendNotification("user-5", "Two", "Body", Set.of(Channel.IN_APP), null);
        assertThat(service.unreadCount("user-5")).isEqualTo(2);

        Notification first = service.listNotifications("user-5", false, Pageable.unpaged())
                .getContent().get(0);
        service.markRead(first.getId());
        assertThat(service.unreadCount("user-5")).isEqualTo(1);

        long marked = service.markAllRead("user-5");
        assertThat(marked).isEqualTo(1);
        assertThat(service.unreadCount("user-5")).isZero();
    }
}
