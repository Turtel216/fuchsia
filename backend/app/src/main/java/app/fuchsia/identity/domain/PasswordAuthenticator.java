package app.fuchsia.identity.domain;

import app.fuchsia.identity.AuthenticatedUser;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** Checks a username and password against the stored accounts. */
@Service
public class PasswordAuthenticator {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    // Verified against when the username is unknown, so that the response time does not reveal whether it exists.
    private final String decoyHash;

    PasswordAuthenticator(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.decoyHash = passwordEncoder.encode("decoy password that never matches");
    }

    // The user these credentials belong to, or empty when they are wrong or the account is disabled.
    public Optional<AuthenticatedUser> authenticate(String username, String password) {
        var user = users.findByUsername(username);
        var passwordMatches =
                passwordEncoder.matches(password, user.map(User::passwordHash).orElse(decoyHash));
        return user.filter(account -> passwordMatches && account.isActive()).map(User::toAuthenticatedUser);
    }
}
