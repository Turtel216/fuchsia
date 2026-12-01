package app.fuchsia.identity.domain;

import app.fuchsia.identity.Role;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.Repository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends Repository<User, UUID> {
    User save(User user);

    @Query("SELECT * FROM users WHERE username = CAST(:username AS citext)")
    Optional<User> findByUsername(String username);

    boolean existsByRole(Role role);
}
