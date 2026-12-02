package app.fuchsia.identity.domain;

import app.fuchsia.identity.Role;
import app.fuchsia.identity.domain.SetupOutcome.AlreadyCompleted;
import app.fuchsia.identity.domain.SetupOutcome.Completed;
import app.fuchsia.identity.domain.SetupOutcome.InvalidToken;
import app.fuchsia.identity.domain.SetupOutcome.WeakPassword;
import app.fuchsia.shared.id.IdGenerator;
import java.time.Clock;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** First-run setup: turns a fresh install into one with an owner, exactly once. */
@Service
public class SetupService {

    private final UserRepository users;
    private final SetupToken setupToken;
    private final PasswordPolicy passwordPolicy;
    private final PasswordEncoder passwordEncoder;
    private final IdGenerator ids;
    private final Clock clock;

    SetupService(
            UserRepository users,
            SetupToken setupToken,
            PasswordPolicy passwordPolicy,
            PasswordEncoder passwordEncoder,
            IdGenerator ids,
            Clock clock) {
        this.users = users;
        this.setupToken = setupToken;
        this.passwordPolicy = passwordPolicy;
        this.passwordEncoder = passwordEncoder;
        this.ids = ids;
        this.clock = clock;
    }

    /** Whether the install still has no owner. */
    public boolean isRequired() {
        return !users.existsByRole(Role.OWNER);
    }

    /**
     * Creates the owner account. The checks run in this order so that, once setup is done, every caller learns that and
     * nothing else, whatever token or password they send.
     */
    public SetupOutcome createOwner(String token, String username, String password) {
        if (!isRequired()) {
            return new AlreadyCompleted();
        }
        if (!setupToken.matches(token)) {
            return new InvalidToken();
        }
        return passwordPolicy
                .check(password)
                .<SetupOutcome>map(WeakPassword::new)
                .orElseGet(() -> insertOwner(username, password));
    }

    private SetupOutcome insertOwner(String username, String password) {
        var owner = User.create(ids.newId(), username, passwordEncoder.encode(password), Role.OWNER, clock.instant());
        try {
            return new Completed(users.save(owner).toAuthenticatedUser());
        } catch (DataIntegrityViolationException e) {
            // A concurrent request created the owner between the check above and this insert; the single-owner
            // index rejected this one.
            return new AlreadyCompleted();
        }
    }
}
