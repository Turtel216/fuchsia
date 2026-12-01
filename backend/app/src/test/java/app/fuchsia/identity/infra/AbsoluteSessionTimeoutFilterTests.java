package app.fuchsia.identity.infra;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;

class AbsoluteSessionTimeoutFilterTests {

    private static final Duration LIFETIME = Duration.ofDays(90);

    @Test
    void keepsASessionYoungerThanTheLifetime() throws Exception {
        var session = new MockHttpSession();

        filterAt(createdAt(session).plus(LIFETIME).minusSeconds(1), session);

        assertThat(session.isInvalid()).isFalse();
    }

    @Test
    void endsASessionOnceItReachesTheLifetime() throws Exception {
        var session = new MockHttpSession();

        filterAt(createdAt(session).plus(LIFETIME), session);

        assertThat(session.isInvalid()).isTrue();
    }

    @Test
    void passesRequestsWithoutASessionThrough() throws Exception {
        var request = new MockHttpServletRequest();
        var chain = new MockFilterChain();

        new AbsoluteSessionTimeoutFilter(LIFETIME, Clock.systemUTC())
                .doFilter(request, new MockHttpServletResponse(), chain);

        assertThat(chain.getRequest()).isSameAs(request);
        assertThat(request.getSession(false)).isNull();
    }

    private static void filterAt(Instant now, MockHttpSession session) throws Exception {
        var request = new MockHttpServletRequest();
        request.setSession(session);
        var chain = new MockFilterChain();

        new AbsoluteSessionTimeoutFilter(LIFETIME, Clock.fixed(now, ZoneOffset.UTC))
                .doFilter(request, new MockHttpServletResponse(), chain);

        assertThat(chain.getRequest())
                .as("the request continues down the chain")
                .isSameAs(request);
    }

    private static Instant createdAt(MockHttpSession session) {
        return Instant.ofEpochMilli(session.getCreationTime());
    }
}
