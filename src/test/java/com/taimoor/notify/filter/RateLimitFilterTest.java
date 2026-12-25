package com.taimoor.notify.filter;

import static org.assertj.core.api.Assertions.assertThat;

import com.taimoor.notify.config.NotificationProperties;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class RateLimitFilterTest {

    private static NotificationProperties properties(int perMinute, boolean enabled) {
        return new NotificationProperties(
                new NotificationProperties.Email("inmemory"), 3, 0,
                new NotificationProperties.RateLimit(perMinute, enabled));
    }

    @Test
    void thirdRequestInAMinuteIsRejected() throws Exception {
        RateLimitFilter filter = new RateLimitFilter(properties(2, true));
        FilterChain chain = (req, res) -> ((MockHttpServletResponse) res).setStatus(200);

        MockHttpServletResponse first = new MockHttpServletResponse();
        filter.doFilter(newPostRequest(), first, chain);
        MockHttpServletResponse second = new MockHttpServletResponse();
        filter.doFilter(newPostRequest(), second, chain);
        MockHttpServletResponse third = new MockHttpServletResponse();
        filter.doFilter(newPostRequest(), third, chain);

        assertThat(first.getStatus()).isEqualTo(200);
        assertThat(second.getStatus()).isEqualTo(200);
        assertThat(third.getStatus()).isEqualTo(429);
        assertThat(third.getContentAsString()).contains("Too many requests");
    }

    @Test
    void disabledLimiterLetsEverythingThrough() throws Exception {
        RateLimitFilter filter = new RateLimitFilter(properties(1, false));
        FilterChain chain = (req, res) -> ((MockHttpServletResponse) res).setStatus(200);

        for (int i = 0; i < 5; i++) {
            MockHttpServletResponse response = new MockHttpServletResponse();
            filter.doFilter(newPostRequest(), response, chain);
            assertThat(response.getStatus()).isEqualTo(200);
        }
    }

    @Test
    void getRequestsAreNotLimited() throws Exception {
        RateLimitFilter filter = new RateLimitFilter(properties(1, true));
        FilterChain chain = (req, res) -> ((MockHttpServletResponse) res).setStatus(200);

        for (int i = 0; i < 5; i++) {
            MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/emails");
            MockHttpServletResponse response = new MockHttpServletResponse();
            filter.doFilter(request, response, chain);
            assertThat(response.getStatus()).isEqualTo(200);
        }
    }

    private MockHttpServletRequest newPostRequest() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/emails");
        request.setRemoteAddr("127.0.0.1");
        return request;
    }
}
