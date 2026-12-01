package app.fuchsia.identity.infra;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * How long a sign-in lasts beyond the idle timeout, which is Spring Session's own {@code spring.session.timeout}.
 *
 * @param absoluteTimeout how long a session survives after sign-in however active it is, so that a forgotten device
 *     does not stay signed in forever
 */
@ConfigurationProperties("fuchsia.identity.sessions")
record SessionProperties(@DefaultValue("90d") Duration absoluteTimeout) {

    SessionProperties {
        if (!absoluteTimeout.isPositive()) {
            throw new IllegalArgumentException(
                    "fuchsia.identity.sessions.absolute-timeout must be positive, but was " + absoluteTimeout);
        }
    }
}
