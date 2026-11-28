package app.fuchsia.shared.id;

import java.security.SecureRandom;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class IdConfiguration {

    @Bean
    IdGenerator idGenerator(Clock clock) {
        // SecureRandom is thread-safe, so one generator can serve every request thread.
        return new UuidV7Generator(clock, new SecureRandom());
    }
}
