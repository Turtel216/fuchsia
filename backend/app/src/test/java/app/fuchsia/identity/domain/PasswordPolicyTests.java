package app.fuchsia.identity.domain;

import static org.assertj.core.api.Assertions.assertThat;

import app.fuchsia.identity.PasswordPolicy;
import app.fuchsia.identity.PasswordPolicy.Violation;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PasswordPolicyTests {

    private final PasswordPolicy policy = new PasswordPolicy(List.of("Password1234", "qwertyuiopasdfgh"));

    @Test
    void acceptsALongUncommonPassword() {
        assertThat(policy.check("correct horse battery staple")).isEmpty();
    }

    @Test
    void acceptsExactlyTheMinimumLength() {
        assertThat(policy.check("a".repeat(PasswordPolicy.MIN_LENGTH))).isEmpty();
    }

    @Test
    void rejectsAPasswordOneShorterThanTheMinimum() {
        assertThat(policy.check("a".repeat(PasswordPolicy.MIN_LENGTH - 1))).contains(Violation.TOO_SHORT);
    }

    @Test
    void rejectsAPasswordLongerThanTheMaximum() {
        assertThat(policy.check("a".repeat(PasswordPolicy.MAX_LENGTH + 1))).contains(Violation.TOO_LONG);
    }

    /** Each of these emoji is two UTF-16 units, so counting chars would wrongly see twelve. */
    @Test
    void countsCharactersNotUtf16Units() {
        assertThat(policy.check("🎬".repeat(6))).contains(Violation.TOO_SHORT);
        assertThat(policy.check("🎬".repeat(12))).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"Password1234", "password1234", "PASSWORD1234", "QwertyuiopAsdfgh"})
    void rejectsBreachedPasswordsWhateverTheirCase(String password) {
        assertThat(policy.check(password)).contains(Violation.COMMONLY_USED);
    }
}
