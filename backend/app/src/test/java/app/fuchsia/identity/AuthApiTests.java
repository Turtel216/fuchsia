package app.fuchsia.identity;

import static org.assertj.core.api.Assertions.assertThat;

import app.fuchsia.testing.Accounts;
import app.fuchsia.testing.ApiTest;
import app.fuchsia.testing.CsrfCookie;
import jakarta.servlet.http.Cookie;
import java.util.Objects;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MockMvcTester.MockMvcRequestBuilder;

@ApiTest
class AuthApiTests {

    private static final String PASSWORD = "correct horse battery staple";

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private Accounts accounts;

    @BeforeEach
    void oneMember() {
        accounts.deleteAll();
        accounts.create("alice", PASSWORD, Role.MEMBER);
    }

    @Test
    void signingInStartsASession() {
        var session = signIn("alice", PASSWORD);

        assertThat(mvc.get().uri("/api/v1/auth/me").cookie(session))
                .hasStatusOk()
                .bodyJson()
                .isLenientlyEqualTo("""
                        {"username": "alice", "role": "MEMBER"}""");
    }

    @Test
    void usernamesAreCaseInsensitive() {
        assertThat(login("ALICE", PASSWORD))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.username")
                .isEqualTo("alice");
    }

    @Test
    void aWrongPasswordIsRejected() {
        assertInvalidCredentials(login("alice", "not the right password"));
        assertThat(accounts.countSessions()).isZero();
    }

    @Test
    void anUnknownUserGetsTheSameAnswerAsAWrongPassword() {
        assertInvalidCredentials(login("mallory", PASSWORD));
    }

    @Test
    void aDisabledUserCannotSignIn() {
        accounts.createDisabled("bob", PASSWORD, Role.MEMBER);

        assertInvalidCredentials(login("bob", PASSWORD));
    }

    @Test
    void signingInReplacesTheSessionId() {
        var before = signIn("alice", PASSWORD);

        var after = cookie(
                login("alice", PASSWORD).cookie(before).exchange().getResponse().getCookie("FUCHSIA_SESSION"));

        assertThat(after.getValue()).isNotEqualTo(before.getValue());
        assertThat(mvc.get().uri("/api/v1/auth/me").cookie(before)).hasStatus(HttpStatus.UNAUTHORIZED);
        assertThat(mvc.get().uri("/api/v1/auth/me").cookie(after)).hasStatusOk();
    }

    @Test
    void signingOutEndsTheSessionOnTheServer() {
        var session = signIn("alice", PASSWORD);

        assertThat(mvc.post().uri("/api/v1/auth/logout").cookie(session).with(CsrfCookie.issue(mvc)))
                .hasStatus(HttpStatus.NO_CONTENT);

        assertThat(accounts.countSessions()).isZero();
        assertThat(mvc.get().uri("/api/v1/auth/me").cookie(session)).hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void signingOutNeedsASession() {
        assertThat(mvc.post().uri("/api/v1/auth/logout").with(CsrfCookie.issue(mvc)))
                .hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void anonymousRequestsGetProblemDetails() {
        assertThat(mvc.get().uri("/api/v1/auth/me"))
                .hasStatus(HttpStatus.UNAUTHORIZED)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson()
                .isLenientlyEqualTo("""
                        {"type": "/problems/unauthenticated", "status": 401, "instance": "/api/v1/auth/me"}""");
    }

    @Test
    void blankCredentialsAreAValidationError() {
        assertThat(login("", ""))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson()
                .extractingPath("$.errors[*].field")
                .asArray()
                .containsExactlyInAnyOrder("username", "password");
    }

    /** The web app's flow: a read request hands out the CSRF cookie, and unsafe requests echo it in a header. */
    @Test
    void unsafeRequestsNeedTheCsrfCookieEchoedInTheHeader() {
        var csrf = CsrfCookie.issue(mvc);
        assertThat(csrf.cookie().isHttpOnly()).as("readable by the web app").isFalse();

        var cookieOnly = mvc.post()
                .uri("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(credentials("alice", PASSWORD))
                .cookie(csrf.cookie());
        var cookieAndHeader = mvc.post()
                .uri("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(credentials("alice", PASSWORD))
                .with(csrf);

        assertThat(cookieOnly)
                .hasStatus(HttpStatus.FORBIDDEN)
                .bodyJson()
                .extractingPath("$.type")
                .isEqualTo("/problems/invalid-csrf-token");
        assertThat(cookieAndHeader).hasStatusOk();
    }

    @Test
    void signingInReplacesTheCsrfToken() {
        var before = CsrfCookie.issue(mvc);

        var response = login("alice", PASSWORD).with(before).exchange().getResponse();

        var after = response.getHeaders("Set-Cookie").stream()
                .filter(header -> header.startsWith("XSRF-TOKEN="))
                .toList();
        assertThat(after).last().asString().doesNotStartWith("XSRF-TOKEN=;").doesNotContain(before.value());
    }

    @Test
    void healthIsPublic() {
        assertThat(mvc.get().uri("/actuator/health")).hasStatusOk();
    }

    private Cookie signIn(String username, String password) {
        return cookie(login(username, password).exchange().getResponse().getCookie("FUCHSIA_SESSION"));
    }

    private MockMvcRequestBuilder login(String username, String password) {
        return mvc.post()
                .uri("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(credentials(username, password))
                .with(CsrfCookie.issue(mvc));
    }

    private static void assertInvalidCredentials(MockMvcRequestBuilder request) {
        assertThat(request)
                .hasStatus(HttpStatus.UNAUTHORIZED)
                .bodyJson()
                .extractingPath("$.type")
                .isEqualTo("/problems/invalid-credentials");
    }

    private static String credentials(String username, String password) {
        return """
                {"username": "%s", "password": "%s"}""".formatted(username, password);
    }

    private static Cookie cookie(@Nullable Cookie cookie) {
        return Objects.requireNonNull(cookie, "the response did not set the expected cookie");
    }
}
