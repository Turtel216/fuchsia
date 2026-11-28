package app.fuchsia.shared.openapi;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Document-level metadata for the generated OpenAPI specification. The server is the relative root because the web app
 * and the API share an origin, declaring it also keeps the generated document independent of the host it was generated
 * on.
 */
@Configuration(proxyBeanMethods = false)
class OpenApiConfiguration {

    @Bean
    OpenAPI openApi() {
        return new OpenAPI()
                .info(new Info().title("Fuchsia API").version("v1"))
                .servers(List.of(new Server().url("/")));
    }
}
