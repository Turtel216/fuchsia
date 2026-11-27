package app.fuchsia.shared.persistence;

import static java.util.stream.Collectors.joining;

import java.time.Clock;
import java.time.Duration;
import java.util.Arrays;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.flyway.autoconfigure.FlywayMigrationStrategy;

/**
 * Blocks start-up until another process has brought the schema up to the version this build expects, without ever
 * migrating it itself. A schema that is already ahead of this build is accepted, so this process may lag one release
 * behind the one that migrates.
 */
record AwaitingMigrationStrategy(Duration timeout, Duration pollInterval, Clock clock)
        implements FlywayMigrationStrategy {

    private static final Logger log = LoggerFactory.getLogger(AwaitingMigrationStrategy.class);

    @Override
    public void migrate(Flyway flyway) {
        var deadline = clock.instant().plus(timeout);
        var pending = flyway.info().pending();
        if (pending.length > 0) {
            log.info("Waiting up to {} for mirgations {} to be applied by another process", timeout, describe(pending));
        }
        while (pending.length > 0) {
            if (clock.instant().isAfter(deadline)) {
                throw new IllegalStateException("Gave up after %s waiting for migrations %s to be applied"
                        .formatted(timeout, describe(pending)));
            }
            sleep(pollInterval);
            pending = flyway.info().pending();
        }
    }

    private static String describe(MigrationInfo[] migrations) {
        return Arrays.stream(migrations)
                .map(migration -> "V" + migration.getVersion())
                .collect(joining(", ", "[", "]"));
    }

    private static void sleep(Duration duration) {
        try {
            Thread.sleep(duration);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for migrations", e);
        }
    }
}
