package com.taimoor.notify.email;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * The default provider: instead of sending mail, it keeps every message in
 * a thread-safe outbox that tests (and local demos) can inspect. Nothing
 * ever leaves the machine, so development and CI can never spam a real
 * inbox by accident.
 */
public class InMemoryEmailProvider implements EmailProvider {

    private final List<SentEmail> outbox = new CopyOnWriteArrayList<>();

    @Override
    public String send(OutgoingEmail email) {
        String messageId = "inmemory-" + UUID.randomUUID();
        outbox.add(new SentEmail(email.to(), email.subject(), email.htmlBody(),
                email.textBody(), messageId, Instant.now()));
        return messageId;
    }

    /** All messages "sent" so far, oldest first. */
    public List<SentEmail> getOutbox() {
        return new ArrayList<>(outbox);
    }

    /** Empties the outbox. Useful between tests. */
    public void clear() {
        outbox.clear();
    }
}
