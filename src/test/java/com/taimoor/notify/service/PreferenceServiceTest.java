package com.taimoor.notify.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.taimoor.notify.model.NotificationPreference;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class PreferenceServiceTest {

    @Autowired
    private PreferenceService service;

    @Test
    void unknownUserGetsDefaultsBothEnabled() {
        NotificationPreference preference = service.getOrDefault("new-user");

        assertThat(preference.isEmailEnabled()).isTrue();
        assertThat(preference.isInAppEnabled()).isTrue();
    }

    @Test
    void upsertPersistsAndOverrides() {
        NotificationPreference saved = service.upsert("user-9", false, true);

        assertThat(saved.isEmailEnabled()).isFalse();
        assertThat(saved.isInAppEnabled()).isTrue();

        NotificationPreference again = service.getOrDefault("user-9");
        assertThat(again.isEmailEnabled()).isFalse();

        service.upsert("user-9", true, false);
        assertThat(service.getOrDefault("user-9").isEmailEnabled()).isTrue();
        assertThat(service.getOrDefault("user-9").isInAppEnabled()).isFalse();
    }
}
