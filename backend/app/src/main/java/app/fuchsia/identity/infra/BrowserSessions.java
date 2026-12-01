package app.fuchsia.identity.infra;

import app.fuchsia.identity.AuthenticatedUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;

/**
 * Starts and ends the server-side session behind the session cookie. Sign-in and sign-out are ordinary JSON endpoints
 * rather than Spring Security's form login, so this does what its login and logout filters would otherwise do.
 */
public final class BrowserSessions {

    private final SessionAuthenticationStrategy sessionAuthenticationStrategy;
    private final SecurityContextRepository securityContextRepository;
    private final LogoutHandler logoutHandler;

    BrowserSessions(
            SessionAuthenticationStrategy sessionAuthenticationStrategy,
            SecurityContextRepository securityContextRepository,
            LogoutHandler logoutHandler) {
        this.sessionAuthenticationStrategy = sessionAuthenticationStrategy;
        this.securityContextRepository = securityContextRepository;
        this.logoutHandler = logoutHandler;
    }

    /**
     * Signs the user in for the rest of this session. The session ID and the CSRF token are replaced, so neither value
     * known before sign-in (possibly planted by an attacker) is worth anything after it.
     */
    public void signIn(Authentication authentication, HttpServletRequest request, HttpServletResponse response) {
        sessionAuthenticationStrategy.onAuthentication(authentication, request, response);
        // The replacement CSRF token is created lazily; issue it now, so the next unsafe request can carry it
        // without the web app having to make a read request first.
        CsrfCookieFilter.writeCookie(request);
        // Stored for the requests that follow. This one has already passed authorization, so nothing in it reads the
        // context any more and there is no need to place it in the thread-bound holder as well.
        securityContextRepository.saveContext(new SecurityContextImpl(authentication), request, response);
    }

    /** Signs in a user who has just proven who they are by other means than a password, such as during setup. */
    public void signIn(AuthenticatedUser user, HttpServletRequest request, HttpServletResponse response) {
        signIn(UserAuthentication.of(user), request, response);
    }

    /**
     * Deletes the session from the store, so the cookie is worthless even if it was copied, and drops the CSRF token.
     */
    public void signOut(
            @Nullable Authentication authentication, HttpServletRequest request, HttpServletResponse response) {
        logoutHandler.logout(request, response, authentication);
    }
}
