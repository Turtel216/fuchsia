package app.fuchsia;

import static app.fuchsia.testing.TestApplication.start;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import app.fuchsia.testing.TestDatabase;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.context.ConfigurableApplicationContext;

class FuchsiaApplicationTests {

    @Test
    void apiRoleMigratesTheSchemaAndServesApplicationTraffic() {
        var database = TestDatabase.create();

        try (var context = start("api", database, "--server.port=0")) {
            assertThat(localPort(context, "local.server.port"))
                    .hasValueSatisfying(port -> assertThat(port).isPositive());
            assertThat(database.flyway().info().pending()).isEmpty();
        }
    }

    @Test
    void workerRoleListensOnlyOnTheManagementPort() {
        var database = TestDatabase.create().migrated();

        try (var context = start("worker", database, "--management.server.port=0")) {
            assertThat(localPort(context, "local.server.port")).isEmpty();
            assertThat(localPort(context, "local.management.port"))
                    .hasValueSatisfying(port -> assertThat(port).isPositive());
        }
    }

    @Test
    void workerRoleNeverMigratesTheSchemaItself() {
        var database = TestDatabase.create();

        var impatient = new String[] {
            "--management.server.port=0",
            "--fuchsia.database.migrations.await-timeout=500ms",
            "--fuchsia.database.migrations.await-poll-interval=100ms"
        };

        assertThatThrownBy(() -> start("worker", database, impatient).close())
                .rootCause()
                .hasMessageStartingWith("Gave up after");
        assertThat(database.flyway().info().pending()).isNotEmpty();
    }

    private static Optional<Integer> localPort(ConfigurableApplicationContext context, String property) {
        return Optional.ofNullable(context.getEnvironment().getProperty(property, Integer.class))
                .filter(port -> port > 0);
    }
}
