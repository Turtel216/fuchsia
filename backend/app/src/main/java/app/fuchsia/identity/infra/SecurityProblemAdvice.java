package app.fuchsia.identity.infra;

import app.fuchsia.shared.web.Problems;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Renders authentication and authorization failures as problem details, both those raised by controllers and those the
 * security filters hand over.
 */
@RestControllerAdvice
class SecurityProblemAdvice {

    @ExceptionHandler(BadCredentialsException.class)
    ProblemDetail invalidCredentials() {
        return Problems.of(
                HttpStatus.UNAUTHORIZED,
                "invalid-credentials",
                "Invalid credentials",
                "The username or password is incorrect.");
    }

    @ExceptionHandler(AuthenticationException.class)
    ProblemDetail unauthenticated() {
        return Problems.of(HttpStatus.UNAUTHORIZED, "unauthenticated", "Not signed in", "Sign in to continue.");
    }

    /** Distinct from other denials, so the web app knows that fetching a fresh token and retrying will help. */
    @ExceptionHandler(CsrfException.class)
    ProblemDetail invalidCsrfToken() {
        return Problems.of(
                HttpStatus.FORBIDDEN,
                "invalid-csrf-token",
                "Invalid CSRF token",
                "The request did not carry a valid CSRF token.");
    }

    @ExceptionHandler(AccessDeniedException.class)
    ProblemDetail forbidden() {
        return Problems.of(HttpStatus.FORBIDDEN, "forbidden", "Forbidden", "You are not allowed to do this.");
    }
}
