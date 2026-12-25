package com.taimoor.notify.repository;

import com.taimoor.notify.model.NotificationPreference;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationPreferenceRepository
        extends JpaRepository<NotificationPreference, String> {
}
