package app.fuchsia.identity.domain;

import app.fuchsia.identity.AuthenticatedUser;

/** Every way an attempt to complete first-run setup can end. */
public sealed interface SetupOutcome {

    /** The owner account now exists. */
    record Completed(AuthenticatedUser owner) implements SetupOutcome {}

    /** An owner already exists; setup can only ever run once. */
    record AlreadyCompleted() implements SetupOutcome {}

    /** The setup token does not match the one in the server log. */
    record InvalidToken() implements SetupOutcome {}

    /** The chosen password is not acceptable. */
    record WeakPassword(PasswordPolicy.Violation violation) implements SetupOutcome {}
}
