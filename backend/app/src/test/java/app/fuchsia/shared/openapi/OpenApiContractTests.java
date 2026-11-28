package app.fuchsia.shared.openapi;

import static org.assertj.core.api.Assertions.assertThat;

import app.fuchsia.testing.TestApplication;
import app.fuchsia.testing.TestDatabase;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import org.junit.jupiter.api.Test;

/**
 * Keeps the committed OpenAPI specification in step with the code. Run with {@code -Dfuchsia.openapi.update=true} (or
 * {@code ./gradlew :app:updateOpenApi}) to rewrite the committed file instead of comparing against it.
 */
class OpenApiContractTests {

    private static final Path SPECIFICATION = Path.of(Objects.requireNonNull(
            System.getProperty("fuchsia.openapi.specification"),
            "System property fuchsia.openapi.specification must point at the committed openapi.yaml"));

    @Test
    void committedSpecificationMatchesTheApplication() throws IOException, InterruptedException {
        var generated = generateSpecification();

        if (Boolean.getBoolean("fuchsia.openapi.update")) {
            Files.createDirectories(SPECIFICATION.getParent());
            Files.writeString(SPECIFICATION, generated);
            return;
        }

        assertThat(SPECIFICATION)
                .as("%s is out of date; regenerate it with ./gradlew :app:updateOpenApi", SPECIFICATION)
                .exists()
                .hasContent(generated);
    }

    private static String generateSpecification() throws IOException, InterruptedException {
        try (var context = TestApplication.start("api", TestDatabase.create(), "--server.port=0");
                var http = HttpClient.newHttpClient()) {
            var port = context.getEnvironment().getRequiredProperty("local.server.port");
            var request = HttpRequest.newBuilder(URI.create("http://localhost:%s/v3/api-docs.yaml".formatted(port)))
                    .build();
            var response = http.send(request, BodyHandlers.ofString());
            assertThat(response.statusCode()).as("GET %s", request.uri()).isEqualTo(200);
            return response.body();
        }
    }
}
