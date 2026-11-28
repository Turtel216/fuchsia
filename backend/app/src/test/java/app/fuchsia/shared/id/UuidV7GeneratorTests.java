package app.fuchsia.shared.id;

import static org.assertj.core.api.Assertions.assertThat;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.UUID;
import java.util.stream.LongStream;
import org.junit.jupiter.api.Test;

class UuidV7GeneratorTests {

    private static final Instant NOW = Instant.parse("2026-11-28T16:45:00.123Z");

    @Test
    void producesVersion7WithTheRfcVariant() {
        var id = generatorAt(NOW).newId();

        assertThat(id.version()).isEqualTo(7);
        assertThat(id.variant()).isEqualTo(2);
    }

    @Test
    void startsWithTheMillisecondTimestamp() {
        var id = generatorAt(NOW).newId();

        assertThat(id.getMostSignificantBits() >>> 16).isEqualTo(NOW.toEpochMilli());
    }

    @Test
    void idsFromLaterMillisecondsSortLater() {
        var ids = LongStream.range(0, 100)
                .mapToObj(offset -> generatorAt(NOW.plusMillis(offset)).newId())
                .toList();

        // UUID.compareTo compares signed longs, the textual form is what PostgreSQL
        // orders by.
        assertThat(ids).isSortedAccordingTo(Comparator.comparing(UUID::toString));
    }

    @Test
    void idsWithinOneMillisecondDiffer() {
        var generator = generatorAt(NOW);

        var ids = LongStream.range(0, 1_000).mapToObj(i -> generator.newId()).distinct();

        assertThat(ids).hasSize(1_000);
    }

    private static UuidV7Generator generatorAt(Instant instant) {
        return new UuidV7Generator(Clock.fixed(instant, ZoneOffset.UTC), new SecureRandom());
    }
}
