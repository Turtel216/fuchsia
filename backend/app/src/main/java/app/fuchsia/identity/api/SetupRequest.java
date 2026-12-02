package app.fuchsia.identity.api;

import app.fuchsia.identity.domain.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * The owner account to create on first run. Password rules beyond presence are enforced by the password policy, which
 * reports them in the same shape as these constraints.
 */
record SetupRequest(
        @NotBlank(message = "Enter the setup token from the server log.")
        String setupToken,

        @NotBlank(message = "Choose a username.")
        @Pattern(
                regexp = User.USERNAME_PATTERN,
                message = "Use 3 to 32 letters, digits, dots, dashes or underscores, starting with a letter or digit.")
        String username,

        @NotBlank(message = "Choose a password.") String password) {}
