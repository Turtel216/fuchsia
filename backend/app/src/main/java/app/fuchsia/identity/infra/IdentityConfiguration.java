package app.fuchsia.identity.infra;

import static java.nio.charset.StandardCharsets.UTF_8;

import app.fuchsia.identity.domain.PasswordPolicy;
import app.fuchsia.identity.domain.SetupToken;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.security.SecureRandom;
import java.util.Map;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration(proxyBeanMethods = false)
class IdentityConfiguration {

    private static final Resource BREACHED_PASSWORDS = new ClassPathResource("identity/breached-passwords.txt");

    /**
     * Argon2id with the parameters OWASP recommends: 19 MiB of memory, 2 iterations, parallelism 1. Hashes are stored
     * with an <code>{argon2}</code> prefix, so they can be migrated to new parameters or algorithms one sign-in at a
     * time.
     */
    @Bean
    PasswordEncoder passwordEncoder() {
        var argon2 = new Argon2PasswordEncoder(16, 32, 1, 19 * 1024, 2);
        return new DelegatingPasswordEncoder("argon2", Map.of("argon2", argon2));
    }

    @Bean
    PasswordPolicy passwordPolicy() {
        try (var reader = new BufferedReader(new InputStreamReader(BREACHED_PASSWORDS.getInputStream(), UTF_8))) {
            return new PasswordPolicy(reader.lines()
                    .filter(line -> !line.isBlank() && !line.startsWith("#"))
                    .toList());
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + BREACHED_PASSWORDS, e);
        }
    }

    @Bean
    SetupToken setupToken() {
        return SetupToken.generate(new SecureRandom());
    }
}
