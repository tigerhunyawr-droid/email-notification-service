package com.taimoor.notify.filter;

import com.taimoor.notify.config.NotificationProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Rate limiting: a fixed-window counter per client IP, applied to the
 * send endpoints only ({@code POST /api/v1/emails} and
 * {@code POST /api/v1/notifications}) — the two calls that make the service
 * do real work. In-memory and per-instance, good enough for a single-node
 * service; a distributed deployment would move this to Redis.
 *
 * <p>The filter writes its own 429 response in the same RFC 7807 shape as
 * the rest of the API: exceptions thrown here never reach the controller
 * advice, so throwing would surface as a plain 500 instead.
 */
public class RateLimitFilter extends OncePerRequestFilter {

    private final NotificationProperties properties;
    private final ConcurrentMap<String, Deque<Long>> requestsByIp = new ConcurrentHashMap<>();

    public RateLimitFilter(NotificationProperties properties) {
        this.properties = properties;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !properties.rateLimit().enabled()
                || !"POST".equalsIgnoreCase(request.getMethod())
                || (!"/api/v1/emails".equals(request.getRequestURI())
                        && !"/api/v1/notifications".equals(request.getRequestURI()));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String clientIp = clientIp(request);
        long nowSeconds = Instant.now().getEpochSecond();
        Deque<Long> timestamps = requestsByIp.computeIfAbsent(clientIp, k -> new ArrayDeque<>());
        synchronized (timestamps) {
            while (!timestamps.isEmpty() && timestamps.peekFirst() <= nowSeconds - 60) {
                timestamps.pollFirst();
            }
            if (timestamps.size() >= properties.rateLimit().perMinute()) {
                writeTooManyRequests(request, response, clientIp);
                return;
            }
            timestamps.addLast(nowSeconds);
        }
        chain.doFilter(request, response);
    }

    private void writeTooManyRequests(HttpServletRequest request, HttpServletResponse response,
                                      String clientIp) throws IOException {
        String body = "{\"type\":\"https://github.com/tigerhunyawr-droid/email-notification-service#error-responses\","
                + "\"title\":\"Too many requests\","
                + "\"status\":429,"
                + "\"detail\":\"Too many requests from " + clientIp + " — at most "
                + properties.rateLimit().perMinute() + " sends per minute are allowed.\","
                + "\"instance\":\"" + request.getRequestURI() + "\"}";
        response.setStatus(429); // HttpStatus.TOO_MANY_REQUESTS
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(body);
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
