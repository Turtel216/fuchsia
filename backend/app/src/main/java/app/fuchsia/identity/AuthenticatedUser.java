package app.fuchsia.identity;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * The signed-in user, as other modules see it. This is the principal stored in the server-side session, so it carries
 * only what is needed to make decisions and never the password hash.
 */
public record AuthenticatedUser(UUID id, String username, Role role) implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    public AuthenticatedUser {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(username, "username");
        Objects.requireNonNull(role, "role");
    }
}
