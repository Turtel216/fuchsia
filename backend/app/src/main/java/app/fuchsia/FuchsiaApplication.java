package app.fuchsia;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for both runtime roles. The {@code api} profile serves HTTP traffic; the {@code worker} profile processes
 * background jobs. Both are built from this one artifact.
 */
@SpringBootApplication
public class FuchsiaApplication {

    public static void main(String[] args) {
        SpringApplication.run(FuchsiaApplication.class, args);
    }
}
