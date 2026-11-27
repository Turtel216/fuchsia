package app.fuchsia.shared.persistence;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * How this process treats database schema migrations on start-up.
 *
 * @param mode whether to apply pending migrations or wait for another process to apply them
 * @param awaitTimeout how long to wait for pendin migrations before giving up, when awaiting
 * @param awaitPollInterval how ofen to check for pending migrations, when awaiting
 */
@ConfigurationProperties("fuchsia.database.migrations")
record MigrationProperties(
        @DefaultValue("apply") Mode mode,
        @DefaultValue("5m") Duration awaitTimeout,
        @DefaultValue("2s") Duration awaitPollInterval) {

    enum Mode {
        /** Apply pending migrations; exactly one role does this. */
        APPLY,
        /** Wait until another process has applied every migration this build knows about. */
        AWAIT
    }

    MigrationProperties {
        requirePositive("await-timeout", awaitTimeout);
        requirePositive("await-poll-interval", awaitPollInterval);
    }

    private static void requirePositive(String name, Duration value) {
        if (!value.isPositive()) {
            throw new IllegalArgumentException(
                    "fuchsia.database.migrations.%s must be positive, but was %s".formatted(name, value));
        }
    }
}
