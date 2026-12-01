package app.fuchsia.identity.infra;

import app.fuchsia.identity.AuthenticatedUser;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

/** The Spring Security representation of a signed-in user, however they proved who they are. */
final class UserAuthentication {

    private UserAuthentication() {}

    /** Holds the user as principal and no credentials, so the password never reaches the session store. */
    static Authentication of(AuthenticatedUser user) {
        return UsernamePasswordAuthenticationToken.authenticated(
                user, null, List.of(user.role().authority()));
    }
}
