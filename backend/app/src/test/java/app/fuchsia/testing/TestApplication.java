package app.fuchsia.testing;

import app.fuchsia.FuchsiaApplication;
import java.util.stream.Stream;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

/** Starts the real application in one of its roles against a test database. */
public final class TestApplication {

    private TestApplication() {}

    public static ConfigurableApplicationContext start(String profile, TestDatabase database, String... args) {
        var arguments = Stream.concat(Stream.of(database.springArguments()), Stream.of(args))
                .toArray(String[]::new);
        return new SpringApplicationBuilder(FuchsiaApplication.class)
                .profiles(profile)
                .run(arguments);
    }
}
