package com.taimoor.notify.template;

import java.util.Map;

/**
 * The built-in template catalogue. Templates live in code (not files) so
 * the service is self-contained and a missing template is a compile-time
 * concern, not a deployment surprise. Each template uses
 * {@code {{variable}}} placeholders; see {@link TemplateService}.
 */
public final class TemplateRegistry {

    private TemplateRegistry() {
    }

    public static final Map<String, EmailTemplate> TEMPLATES = Map.of(
            "welcome", new EmailTemplate(
                    "welcome",
                    "Welcome, {{name}}!",
                    """
                            <html><body>
                            <h1>Welcome, {{name}}!</h1>
                            <p>Thanks for joining us. Your account is ready — you can sign in \
                            and start using the app right away.</p>
                            <p>If you did not create this account, please ignore this email.</p>
                            </body></html>""",
                    """
                            Welcome, {{name}}!

                            Thanks for joining us. Your account is ready — you can sign in \
                            and start using the app right away.

                            If you did not create this account, please ignore this email."""),
            "password-reset", new EmailTemplate(
                    "password-reset",
                    "Reset your password",
                    """
                            <html><body>
                            <h1>Password reset</h1>
                            <p>Hi {{name}},</p>
                            <p>We received a request to reset your password. Click the link \
                            below to choose a new one:</p>
                            <p><a href="{{resetLink}}">Reset my password</a></p>
                            <p>This link expires in {{expiryMinutes}} minutes. If you did not \
                            ask for a reset, you can safely ignore this email.</p>
                            </body></html>""",
                    """
                            Password reset

                            Hi {{name}},

                            We received a request to reset your password. Use the link below \
                            to choose a new one:
                            {{resetLink}}

                            This link expires in {{expiryMinutes}} minutes. If you did not ask \
                            for a reset, you can safely ignore this email."""),
            "notification", new EmailTemplate(
                    "notification",
                    "{{title}}",
                    """
                            <html><body>
                            <h1>{{title}}</h1>
                            <p>Hi {{name}},</p>
                            <p>{{body}}</p>
                            </body></html>""",
                    """
                            {{title}}

                            Hi {{name}},

                            {{body}}"""));

    /** All template keys, for validation and documentation. */
    public static java.util.Set<String> keys() {
        return TEMPLATES.keySet();
    }
}
