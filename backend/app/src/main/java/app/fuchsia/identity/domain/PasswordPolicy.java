package app.fuchsia.identity.domain;

import static java.util.stream.Collectors.toUnmodifiableSet;

import java.util.Collection;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * Decides whether a password is acceptable for a new or changed account: long enough to resist guessing, and not one of
 * the passwords attackers try first because they appear in breach dumps.
 */
public final class PasswordPolicy {

    public static final int MIN_LENGTH = 12;

    /** Generous for passphrases, but bounded so a request cannot make the server hash megabytes. */
    public static final int MAX_LENGTH = 128;

    public enum Violation {
        TOO_SHORT("Use at least " + MIN_LENGTH + " characters."),
        TOO_LONG("Use at most " + MAX_LENGTH + " characters."),
        COMMONLY_USED("This password appears in lists of breached passwords. Choose another one.");

        private final String message;

        Violation(String message) {
            this.message = message;
        }

        public String message() {
            return message;
        }
    }

    private final Set<String> breachedPasswords;

    public PasswordPolicy(Collection<String> breachedPasswords) {
        this.breachedPasswords =
                breachedPasswords.stream().map(PasswordPolicy::normalize).collect(toUnmodifiableSet());
    }

    /** The first rule the password breaks, or empty when it is acceptable. */
    public Optional<Violation> check(String password) {
        // Count code points rather than UTF-16 units, so a password of emoji is not credited with double its length.
        var length = password.codePointCount(0, password.length());
        if (length < MIN_LENGTH) {
            return Optional.of(Violation.TOO_SHORT);
        }
        if (length > MAX_LENGTH) {
            return Optional.of(Violation.TOO_LONG);
        }
        if (breachedPasswords.contains(normalize(password))) {
            return Optional.of(Violation.COMMONLY_USED);
        }
        return Optional.empty();
    }

    /** Matching ignores case: changing the case of a well-known password does not make it any less well known. */
    private static String normalize(String password) {
        return password.toLowerCase(Locale.ROOT);
    }
}
