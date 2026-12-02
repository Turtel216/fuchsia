package app.fuchsia.testing;

import jakarta.servlet.http.Cookie;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Stream;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/**
 * A CSRF token obtained the way the web app obtains one: from the cookie on a read request, echoed in the header of an
 * unsafe one. Preferred over Spring Security's {@code csrf()} test support, which swaps the token repository of the
 * shared filter chain and so changes what later requests see.
 */
public record CsrfCookie(Cookie cookie) implements RequestPostProcessor {

    public static CsrfCookie issue(MockMvcTester mvc) {
        var response = mvc.get().uri("/api/v1/setup/status").exchange().getResponse();
        return new CsrfCookie(Objects.requireNonNull(response.getCookie("XSRF-TOKEN"), "no XSRF-TOKEN cookie issued"));
    }

    public String value() {
        return cookie.getValue();
    }

    /** Sends the cookie, keeping any others on the request, and echoes its value in the header. */
    @Override
    public MockHttpServletRequest postProcessRequest(MockHttpServletRequest request) {
        var others = Stream.ofNullable(request.getCookies()).flatMap(Arrays::stream);
        request.setCookies(Stream.concat(others, Stream.of(cookie)).toArray(Cookie[]::new));
        request.addHeader("X-XSRF-TOKEN", cookie.getValue());
        return request;
    }
}
