package app.fuchsia.testing;

import app.fuchsia.identity.Role;
import app.fuchsia.identity.domain.User;
import app.fuchsia.identity.domain.UserRepository;
import app.fuchsia.shared.id.IdGenerator;
import java.time.Clock;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;

public class Accounts {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final IdGenerator ids;
    private final Clock clock;
    private final JdbcClient jdbc;

    Accounts(UserRepository users, PasswordEncoder passwordEncoder, IdGenerator ids, Clock clock, JdbcClient jdbc) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.ids = ids;
        this.clock = clock;
        this.jdbc = jdbc;
    }

    public User create(String username, String password, Role role) {
        return users.save(User.create(ids.newId(), username, passwordEncoder.encode(password), role, clock.instant()));
    }

    public User createDisabled(String username, String password, Role role) {
        var user = create(username, password, role);

        return users.save(new User(
                user.id(),
                user.username(),
                user.passwordHash(),
                user.role(),
                User.Status.DISABLED,
                user.createdAt(),
                clock.instant(),
                user.version()));
    }

    public void deleteAll() {
        jdbc.sql("TRUNCATE users, spring_session CASCADE").update();
    }

    public long countSessions() {
        return jdbc.sql("SELECT count(*) FROM spring_session").query(Long.class).single();
    }
}
