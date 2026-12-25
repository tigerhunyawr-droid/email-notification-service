package com.taimoor.notify.repository;

import com.taimoor.notify.model.Notification;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    Page<Notification> findByUserId(String userId, Pageable pageable);

    Page<Notification> findByUserIdAndReadFalse(String userId, Pageable pageable);

    long countByUserIdAndReadFalse(String userId);
}
