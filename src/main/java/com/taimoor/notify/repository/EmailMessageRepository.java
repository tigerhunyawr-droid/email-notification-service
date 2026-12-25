package com.taimoor.notify.repository;

import com.taimoor.notify.model.EmailMessage;
import com.taimoor.notify.model.EmailStatus;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmailMessageRepository extends JpaRepository<EmailMessage, UUID> {

    Page<EmailMessage> findByStatus(EmailStatus status, Pageable pageable);

    Page<EmailMessage> findByRecipient(String recipient, Pageable pageable);
}
