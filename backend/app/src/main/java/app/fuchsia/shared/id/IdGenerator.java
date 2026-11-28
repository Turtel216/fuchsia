package app.fuchsia.shared.id;

import java.util.UUID;

/** Source of new primary keys. Injected rather than called statically, so tests can predict the IDs they get. */
@FunctionalInterface
public interface IdGenerator {

    UUID newId();
}
