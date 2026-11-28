package app.fuchsia.shared.id;

import java.time.Clock;
import java.util.UUID;
import java.util.random.RandomGenerator;

/**
 * Generates RFC 9562 version 7 UUIDs: a 48-bit Unix timestamp in milliseconds followed by random bits. IDs created
 * later sort later, which keeps B-tree inserts at the right edge of the index instead of scattered across it.
 */
record UuidV7Generator(Clock clock, RandomGenerator random) implements IdGenerator {

    private static final long VERSION_7 = 0x7000L;
    private static final long RAND_A_MASK = 0x0FFFL;
    private static final long VARIANT_RFC_9562 = 0x8000_0000_0000_0000L;
    private static final long RAND_B_MASK = 0x3FFF_FFFF_FFFF_FFFFL;

    @Override
    public UUID newId() {
        var mostSignificant = (clock.millis() << 16) | VERSION_7 | (random.nextLong() & RAND_A_MASK);
        var leastSignificant = VARIANT_RFC_9562 | (random.nextLong() & RAND_B_MASK);
        return new UUID(mostSignificant, leastSignificant);
    }
}
