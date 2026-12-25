package com.taimoor.notify.email;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class InMemoryEmailProviderTest {

    @Test
    void sendStoresMessageInOutbox() {
        InMemoryEmailProvider provider = new InMemoryEmailProvider();

        String id = provider.send(new OutgoingEmail(
                "a@example.com", "Hi", "<p>Hi</p>", "Hi"));

        assertThat(id).startsWith("inmemory-");
        assertThat(provider.getOutbox()).hasSize(1);
        assertThat(provider.getOutbox().get(0).to()).isEqualTo("a@example.com");
        assertThat(provider.getOutbox().get(0).subject()).isEqualTo("Hi");
    }

    @Test
    void clearEmptiesOutbox() {
        InMemoryEmailProvider provider = new InMemoryEmailProvider();
        provider.send(new OutgoingEmail("a@example.com", "Hi", "<p>Hi</p>", "Hi"));

        provider.clear();

        assertThat(provider.getOutbox()).isEmpty();
    }
}
