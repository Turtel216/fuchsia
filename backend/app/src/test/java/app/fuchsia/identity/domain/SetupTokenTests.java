package app.fuchsia.identity.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import app.fuchsia.identity.SetupToken;
import java.security.SecureRandom;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class SetupTokenTests {

    private final SecureRandom random = new SecureRandom();

    @Test
    void generatedTokensCarry256RandomBitsInUrlSafeText() {
        var token = SetupToken.generate(random);

        assertThat(token.value()).hasSize(43).matches("[A-Za-z0-9_-]+");
    }

    @Test
    void generatedTokensDiffer() {
        var tokens = Stream.generate(() -> SetupToken.generate(random))
                .limit(100)
                .map(SetupToken::value)
                .distinct();

        assertThat(tokens).hasSize(100);
    }

    @Test
    void matchesOnlyItsOwnValue() {
        var token = new SetupToken("expected-token");

        assertThat(token.matches("expected-token")).isTrue();
        assertThat(token.matches("expected-token ")).isFalse();
        assertThat(token.matches("EXPECTED-TOKEN")).isFalse();
        assertThat(token.matches("")).isFalse();
    }

    @Test
    void neverPrintsItsValue() {
        assertThat(new SetupToken("secret-value")).hasToString("SetupToken[value=<redacted>]");
    }

    @Test
    void mustNotBeBlank() {
        assertThatIllegalArgumentException().isThrownBy(() -> new SetupToken(" "));
    }
}
