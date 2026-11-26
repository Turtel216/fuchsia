package app.fuchsia;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

class FuchsiaApplicationTests {

    @Test
    void apiRoleServesApplicationTraffic() {
        try (var context = start("api", "--server.port=0")) {
            assertThat(localPort(context, "local.server.port"))
                    .hasValueSatisfying(port -> assertThat(port).isPositive());
        }
    }

    @Test
    void workerRoleListensOnlyOnTheManagementPort() {
        try (var context = start("worker", "--management.server.port=0")) {
            assertThat(localPort(context, "local.server.port")).isEmpty();
            assertThat(localPort(context, "local.management.port"))
                    .hasValueSatisfying(port -> assertThat(port).isPositive());
        }
    }

    private static ConfigurableApplicationContext start(String profile, String... args) {
        return new SpringApplicationBuilder(FuchsiaApplication.class)
                .profiles(profile)
                .run(args);
    }

    private static Optional<Integer> localPort(ConfigurableApplicationContext context, String property) {
        return Optional.ofNullable(context.getEnvironment().getProperty(property, Integer.class))
                .filter(port -> port > 0);
    }
}
