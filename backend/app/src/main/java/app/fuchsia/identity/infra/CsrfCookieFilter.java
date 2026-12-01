package app.fuchsia.identity.infra;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Makes sure every response carries the CSRF cookie. Spring Security creates tokens lazily, the first time something
 * reads them, but the web app needs the cookie before its first unsafe request (signing in), and nothing on the server
 * reads the token for it until then.
 */
final class CsrfCookieFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        writeCookie(request);
        chain.doFilter(request, response);
    }

    /** Resolves the request's token, which writes the cookie if the token is new. */
    static void writeCookie(HttpServletRequest request) {
        if (request.getAttribute(CsrfToken.class.getName()) instanceof CsrfToken token) {
            token.getToken();
        }
    }
}
