package com.taimoor.notify.template;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import org.junit.jupiter.api.Test;

class TemplateServiceTest {

    private final TemplateService service = new TemplateService();

    @Test
    void rendersWelcomeTemplateWithVariables() {
        TemplateService.RenderedEmail rendered =
                service.render("welcome", Map.of("name", "Taimoor"));

        assertThat(rendered.subject()).isEqualTo("Welcome, Taimoor!");
        assertThat(rendered.htmlBody()).contains("<h1>Welcome, Taimoor!</h1>");
        assertThat(rendered.textBody()).contains("Welcome, Taimoor!");
    }

    @Test
    void rendersPasswordResetTemplate() {
        TemplateService.RenderedEmail rendered = service.render("password-reset",
                Map.of("name", "Taimoor", "resetLink", "https://example.com/reset?token=abc",
                        "expiryMinutes", "30"));

        assertThat(rendered.subject()).isEqualTo("Reset your password");
        assertThat(rendered.htmlBody()).contains("https://example.com/reset?token=abc");
        assertThat(rendered.htmlBody()).contains("30 minutes");
    }

    @Test
    void unknownTemplateThrows() {
        assertThatThrownBy(() -> service.render("nope", Map.of()))
                .isInstanceOf(TemplateNotFoundException.class)
                .hasMessageContaining("nope");
    }

    @Test
    void missingVariableThrowsAndNamesIt() {
        assertThatThrownBy(() -> service.render("welcome", Map.of()))
                .isInstanceOf(TemplateRenderException.class)
                .hasMessageContaining("name");
    }

    @Test
    void htmlBodyEscapesVariableValues() {
        TemplateService.RenderedEmail rendered = service.render("welcome",
                Map.of("name", "<b>Alice</b>"));

        assertThat(rendered.htmlBody()).contains("&lt;b&gt;Alice&lt;/b&gt;");
        assertThat(rendered.htmlBody()).doesNotContain("<b>Alice</b>");
        // Plain text is not escaped.
        assertThat(rendered.textBody()).contains("<b>Alice</b>");
    }
}
