package app.fuchsia.shared.persistence;

import java.time.Clock;
import org.flywaydb.core.Flyway;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.flyway.autoconfigure.FlywayMigrationStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Lets exactly one role own the schema, the API applies migrations on start-up while the worker waits until they are in
 * place. The two can be started in any order.
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(MigrationProperties.class)
class MigrationConfiguration {

    @Bean
    FlywayMigrationStrategy flywayMigrationStrategy(MigrationProperties properties, Clock clock) {
        return switch (properties.mode()) {
            case APPLY -> Flyway::migrate;
            case AWAIT ->
                new AwaitingMigrationStrategy(properties.awaitTimeout(), properties.awaitPollInterval(), clock);
        };
    }
}
