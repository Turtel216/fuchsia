package app.fuchsia.identity.api;

import app.fuchsia.identity.AuthenticatedUser;
import app.fuchsia.identity.infra.BrowserSessions;
import app.fuchsia.shared.web.ProblemResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "Signing in and out with a server-side session")
class AuthController {

    private final AuthenticationManager authenticationManager;
    private final BrowserSessions sessions;

    AuthController(AuthenticationManager authenticationManager, BrowserSessions sessions) {
        this.authenticationManager = authenticationManager;
        this.sessions = sessions;
    }

    @PostMapping("/login")
    @Operation(summary = "Sign in with username and password")
    @ApiResponse(responseCode = "200", description = "Signed in; the response sets the session cookie")
    @ApiResponse(
            responseCode = "401",
            description = "The username or password is wrong, or the account is disabled",
            content =
                    @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemResponse.class)))
    UserResponse login(
            @Valid @RequestBody LoginRequest body, HttpServletRequest request, HttpServletResponse response) {
        var authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(body.username(), body.password()));
        sessions.signIn(authentication, request, response);
        return UserResponse.of(principalOf(authentication));
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Sign out and end the session on the server")
    void logout(Authentication authentication, HttpServletRequest request, HttpServletResponse response) {
        sessions.signOut(authentication, request, response);
    }

    @GetMapping("/me")
    @Operation(
            summary = "Get the signed-in user",
            description =
                    "Also issues the CSRF cookie, so the web app can call this first and then make unsafe requests.")
    @ApiResponse(responseCode = "200", description = "The signed-in user")
    @ApiResponse(
            responseCode = "401",
            description = "Not signed in",
            content =
                    @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemResponse.class)))
    UserResponse me(@AuthenticationPrincipal AuthenticatedUser user) {
        return UserResponse.of(user);
    }

    private static AuthenticatedUser principalOf(Authentication authentication) {
        if (authentication.getPrincipal() instanceof AuthenticatedUser user) {
            return user;
        }
        throw new IllegalStateException("Unexpected principal " + authentication.getPrincipal());
    }
}
