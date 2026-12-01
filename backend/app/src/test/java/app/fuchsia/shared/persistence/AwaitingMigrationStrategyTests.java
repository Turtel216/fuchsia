package app.fuchsia.shared.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import app.fuchsia.testing.TestDatabase;
import java.time.Clock;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;

class AwaitingMigrationStrategyTests {

    private static final Duration POLL_INTERVAL = Duration.ofMillis(50);

    @Test
    void returnsImmediatelyWhenTheSchemaIsCurrent() {
        var database = TestDatabase.create().migrated();
        var strategy = new AwaitingMigrationStrategy(Duration.ofMillis(1), POLL_INTERVAL, Clock.systemUTC());

        strategy.migrate(database.flyway());

        assertThat(database.flyway().info().pending()).isEmpty();
    }

    @Test
    void returnsOnceAnotherProcessHasAppliedTheMigrations() throws InterruptedException {
        var database = TestDatabase.create();
        var strategy = new AwaitingMigrationStrategy(Duration.ofSeconds(30), POLL_INTERVAL, Clock.systemUTC());

        var waiting = CompletableFuture.runAsync(() -> strategy.migrate(database.flyway()));
        Thread.sleep(POLL_INTERVAL.multipliedBy(5));
        assertThat(waiting).isNotDone();

        database.migrated();

        assertThat(waiting).succeedsWithin(Duration.ofSeconds(10));
    }

    @Test
    void givesUpWhenTheMigrationsAreNotAppliedInTime() {
        var database = TestDatabase.create();
        var strategy = new AwaitingMigrationStrategy(Duration.ofMillis(200), POLL_INTERVAL, Clock.systemUTC());

        assertThatIllegalStateException()
                .isThrownBy(() -> strategy.migrate(database.flyway()))
                .withMessageContaining("waiting for migrations [V001");
        assertThat(database.flyway().info().pending()).isNotEmpty();
    }
}
