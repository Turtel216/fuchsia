package app.fuchsia.identity.api;

import app.fuchsia.identity.domain.SetupOutcome.AlreadyCompleted;
import app.fuchsia.identity.domain.SetupOutcome.Completed;
import app.fuchsia.identity.domain.SetupOutcome.InvalidToken;
import app.fuchsia.identity.domain.SetupOutcome.WeakPassword;
import app.fuchsia.identity.domain.SetupService;
import app.fuchsia.identity.infra.BrowserSessions;
import app.fuchsia.shared.web.ProblemException;
import app.fuchsia.shared.web.ProblemResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/setup")
@Tag(name = "Setup", description = "First-run creation of the owner account")
class SetupController {

    private final SetupService setup;
    private final BrowserSessions sessions;

    SetupController(SetupService setup, BrowserSessions sessions) {
        this.setup = setup;
        this.sessions = sessions;
    }

    @GetMapping("/status")
    @Operation(summary = "Tell whether the install still needs its owner account")
    SetupStatusResponse status() {
        return new SetupStatusResponse(setup.isRequired());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create the owner account and sign in as the owner",
            description =
                    "Needs the one-time setup token that the API prints to its log while the install has no owner. Works exactly once per install.")
    @ApiResponse(responseCode = "201", description = "The owner account exists and this browser is signed in")
    @ApiResponse(
            responseCode = "400",
            description = "A field is invalid, the setup token is wrong, or the password is too weak",
            content =
                    @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemResponse.class)))
    @ApiResponse(
            responseCode = "409",
            description = "Setup has already been completed",
            content =
                    @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemResponse.class)))
    UserResponse completeSetup(
            @Valid @RequestBody SetupRequest body, HttpServletRequest request, HttpServletResponse response) {
        return switch (setup.createOwner(body.setupToken(), body.username(), body.password())) {
            case Completed(var owner) -> {
                sessions.signIn(owner, request, response);
                yield UserResponse.of(owner);
            }
            case AlreadyCompleted() ->
                throw new ProblemException(
                        HttpStatus.CONFLICT,
                        "setup-completed",
                        "Setup already completed",
                        "This install already has an owner. Sign in instead.");
            case InvalidToken() ->
                throw ProblemException.invalidField("setupToken", "This is not the setup token from the server log.");
            case WeakPassword(var violation) -> throw ProblemException.invalidField("password", violation.message());
        };
    }
}
