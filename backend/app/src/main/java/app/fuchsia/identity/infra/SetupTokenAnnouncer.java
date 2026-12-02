package app.fuchsia.identity.infra;

import app.fuchsia.identity.domain.SetupService;
import app.fuchsia.identity.domain.SetupToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Prints the setup token while the install has no owner. Only the API does this: it is the process that accepts the
 * token, and a token printed by the worker would never match.
 */
@Component
@Profile("api")
class SetupTokenAnnouncer {

    private static final Logger log = LoggerFactory.getLogger(SetupTokenAnnouncer.class);

    private final SetupService setup;
    private final SetupToken token;

    SetupTokenAnnouncer(SetupService setup, SetupToken token) {
        this.setup = setup;
        this.token = token;
    }

    @EventListener(ApplicationReadyEvent.class)
    void announce() {
        if (setup.isRequired()) {
            log.warn(
                    "This install has no owner yet. Open /setup in the web app and enter this one-time setup token: {}",
                    token.value());
        }
    }
}
