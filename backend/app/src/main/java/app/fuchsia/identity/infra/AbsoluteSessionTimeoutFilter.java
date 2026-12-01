package app.fuchsia.identity.infra;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Ends sessions older than a fixed lifetime, which the session store cannot do by itself, it only knows an idle
 * timeout, and a session in daily use would otherwise never expire. It must run before the security context is loaded
 * from the session, so that the request carrying an expired session is already treated as anonymous.
 */
final class AbsoluteSessionTimeoutFilter extends OncePerRequestFilter {

    private final Duration lifetime;
    private final Clock clock;

    AbsoluteSessionTimeoutFilter(Duration lifetime, Clock clock) {
        this.lifetime = lifetime;
        this.clock = clock;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        var session = request.getSession(false);
        if (session != null && hasOutlived(session)) {
            session.invalidate();
        }
        chain.doFilter(request, response);
    }

    private boolean hasOutlived(HttpSession session) {
        var expiresAt = Instant.ofEpochMilli(session.getCreationTime()).plus(lifetime);
        return !clock.instant().isBefore(expiresAt);
    }
}
