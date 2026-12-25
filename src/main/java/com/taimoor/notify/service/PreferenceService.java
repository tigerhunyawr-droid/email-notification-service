package com.taimoor.notify.service;

import com.taimoor.notify.model.NotificationPreference;
import com.taimoor.notify.repository.NotificationPreferenceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Per-user channel preferences. A missing row means "everything on": the
 * service can notify a user it has never seen without any setup, and a user
 * only gets a row once they change a setting.
 */
@Service
public class PreferenceService {

    private final NotificationPreferenceRepository repository;

    public PreferenceService(NotificationPreferenceRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public NotificationPreference getOrDefault(String userId) {
        return repository.findById(userId)
                .orElseGet(() -> new NotificationPreference(userId, true, true));
    }

    @Transactional
    public NotificationPreference upsert(String userId, boolean emailEnabled, boolean inAppEnabled) {
        NotificationPreference preference = repository.findById(userId)
                .orElseGet(() -> new NotificationPreference(userId, emailEnabled, inAppEnabled));
        preference.setEmailEnabled(emailEnabled);
        preference.setInAppEnabled(inAppEnabled);
        return repository.save(preference);
    }
}
