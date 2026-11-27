package app.fuchsia.testing;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * An empty PostgreSQL database owned by a single test. All databases live on one server container that is started once
 * per test JVM, so tests stay isolated without paying for a container each.
 */
public record TestDatabase(String url, String username, String password) {

    private static final PostgreSQLContainer SERVER = new PostgreSQLContainer("postgres:18.7");

    static {
        SERVER.start();
    }

    public static TestDatabase create() {
        var name = "test_" + UUID.randomUUID().toString().replace("-", "");
        try (var connection =
                        DriverManager.getConnection(SERVER.getJdbcUrl(), SERVER.getUsername(), SERVER.getPassword());
                var statement = connection.createStatement()) {
            statement.execute("CREATE DATABASE " + name);
        } catch (SQLException e) {
            throw new IllegalStateException("Could not create test database " + name, e);
        }
        var url = "jdbc:postgresql://%s:%d/%s"
                .formatted(SERVER.getHost(), SERVER.getMappedPort(PostgreSQLContainer.POSTGRESQL_PORT), name);
        return new TestDatabase(url, SERVER.getUsername(), SERVER.getPassword());
    }

    /** Applies every migration, as the API does on start-up. */
    public TestDatabase migrated() {
        flyway().migrate();
        return this;
    }

    public Flyway flyway() {
        return Flyway.configure().dataSource(url, username, password).load();
    }

    /** Command-line arguments that point a Spring application at this database. */
    public String[] springArguments() {
        return new String[] {
            "--spring.datasource.url=" + url,
            "--spring.datasource.username=" + username,
            "--spring.datasource.password=" + password
        };
    }
}
