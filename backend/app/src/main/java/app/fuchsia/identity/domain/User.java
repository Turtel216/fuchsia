package app.fuchsia.identity.domain;

import app.fuchsia.identity.AuthenticatedUser;
import app.fuchsia.identity.Role;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Table;

@Table("users")
public record User(
        @Id UUID id,
        String username,
        String passwordHash,
        Role role,
        Status status,
        Instant createdAt,
        Instant updatedAt,
        @Version int version) {

    // Letters, digits, dots, dashes and underscores, 3 to 32 of them, starting with a letter or digit.
    public static final String USERNAME_PATTERN = "^[A-Za-z0-9][A-Za-z0-9._-]{2,31}$";

    public enum Status {
        ACTIVE,
        // Cannot sign in, kept so that the users uploads and history stay attributed
        DISABLED
    }

    public static User create(UUID id, String username, String passwordHash, Role role, Instant now) {
        return new User(id, username, passwordHash, role, Status.ACTIVE, now, now, 0);
    }

    public boolean isActive() {
        return status == Status.ACTIVE;
    }

    public AuthenticatedUser toAuthenticatedUser() {
        return new AuthenticatedUser(id, username, role);
    }

    // Leaves the password hash out, obviously
    @Override
    public String toString() {
        return "User[id=%s, username=%s, role=%s, status=%s]".formatted(id, username, role, status);
    }
}
