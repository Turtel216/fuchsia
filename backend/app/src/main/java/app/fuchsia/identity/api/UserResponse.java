package app.fuchsia.identity.api;

import app.fuchsia.identity.AuthenticatedUser;
import app.fuchsia.identity.Role;
import java.util.UUID;

/** A signed-in user as the web app sees them. */
record UserResponse(UUID id, String username, Role role) {

    static UserResponse of(AuthenticatedUser user) {
        return new UserResponse(user.id(), user.username(), user.role());
    }
}
