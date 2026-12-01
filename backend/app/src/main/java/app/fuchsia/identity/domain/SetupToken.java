package app.fuchsia.identity.domain;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.random.RandomGenerator;

/**
 * The one-time secret that proves the person completing first-run setup can read the server's log, and therefore runs
 * the server. It lives only in memory: every start of an unconfigured install prints a fresh one.
 */
public record SetupToken(String value) {

    private static final int RANDOM_BYTES = 32;

    public SetupToken {
        if (value.isBlank()) {
            throw new IllegalArgumentException("A setup token must not be blank");
        }
    }

    public static SetupToken generate(RandomGenerator random) {
        var bytes = new byte[RANDOM_BYTES];
        random.nextBytes(bytes);
        return new SetupToken(Base64.getUrlEncoder().withoutPadding().encodeToString(bytes));
    }

    /**
     * Compares in constant time. Hashing both sides first gives inputs of equal length, so not even the length of the
     * token leaks through timing.
     */
    public boolean matches(String candidate) {
        return MessageDigest.isEqual(sha256(value), sha256(candidate));
    }

    /** Keeps the secret out of logs and debugger views; read {@link #value()} explicitly where it must be shown. */
    @Override
    public String toString() {
        return "SetupToken[value=<redacted>]";
    }

    private static byte[] sha256(String text) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(text.getBytes(UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Every Java platform is required to support SHA-256", e);
        }
    }
}
