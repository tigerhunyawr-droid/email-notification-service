package com.taimoor.notify.template;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

/**
 * Renders templates by replacing {@code {{variable}}} placeholders.
 *
 * <p>Two rules keep this safe:
 * <ul>
 *   <li>Every placeholder in the template must have a value — a missing
 *       variable is a 400 error, not a silently half-rendered email.</li>
 *   <li>Values inserted into the HTML body are HTML-escaped, so a variable
 *       can never break the markup or inject HTML of its own.</li>
 * </ul>
 */
@Service
public class TemplateService {

    private static final Pattern PLACEHOLDER = Pattern.compile("\\{\\{\\s*([a-zA-Z][a-zA-Z0-9_]*)\\s*\\}\\}");

    /** Rendered subject + bodies for one template and one set of variables. */
    public record RenderedEmail(String subject, String htmlBody, String textBody) {
    }

    public RenderedEmail render(String templateKey, Map<String, String> variables) {
        EmailTemplate template = TemplateRegistry.TEMPLATES.get(templateKey);
        if (template == null) {
            throw new TemplateNotFoundException(templateKey);
        }
        Map<String, String> vars = variables == null ? Map.of() : variables;
        return new RenderedEmail(
                renderText(template.subject(), vars, templateKey),
                renderHtml(template.htmlBody(), vars, templateKey),
                renderText(template.textBody(), vars, templateKey));
    }

    private String renderText(String template, Map<String, String> vars, String key) {
        return replace(template, vars, key, false);
    }

    private String renderHtml(String template, Map<String, String> vars, String key) {
        return replace(template, vars, key, true);
    }

    private String replace(String template, Map<String, String> vars, String key, boolean escapeHtml) {
        Matcher matcher = PLACEHOLDER.matcher(template);
        StringBuilder out = new StringBuilder();
        while (matcher.find()) {
            String name = matcher.group(1);
            String value = vars.get(name);
            if (value == null) {
                throw new TemplateRenderException("Template '" + key
                        + "' needs a value for variable '" + name + "'.");
            }
            matcher.appendReplacement(out, Matcher.quoteReplacement(
                    escapeHtml ? escapeHtml(value) : value));
        }
        matcher.appendTail(out);
        return out.toString();
    }

    /** Minimal HTML escaping: enough for values inside text and attributes. */
    static String escapeHtml(String value) {
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
