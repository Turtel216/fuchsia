package app.fuchsia.identity.infra;

import app.fuchsia.identity.domain.PasswordAuthenticator;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

/** Adapts {@link PasswordAuthenticator} to Spring Security. */
final class PasswordAuthenticationProvider implements AuthenticationProvider {

    private final PasswordAuthenticator authenticator;

    PasswordAuthenticationProvider(PasswordAuthenticator authenticator) {
        this.authenticator = authenticator;
    }

    @Override
    public Authentication authenticate(Authentication authentication) {
        if (!(authentication.getCredentials() instanceof String password)) {
            throw new BadCredentialsException("No password given");
        }
        return authenticator
                .authenticate(authentication.getName(), password)
                .map(UserAuthentication::of)
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
