package app.fuchsia.identity.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Credentials to sign in with. Only presence and a generous upper bound are checked: the password policy applies when a
 * password is chosen, not when it is used.
 */
record LoginRequest(
        @NotBlank(message = "Enter your username.") @Size(max = 64, message = "That username is too long.")
        String username,

        @NotBlank(message = "Enter your password.") @Size(max = 1024, message = "That password is too long.")
        String password) {}
