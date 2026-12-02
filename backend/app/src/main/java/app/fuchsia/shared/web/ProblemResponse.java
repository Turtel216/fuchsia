package app.fuchsia.shared.web;

import app.fuchsia.shared.web.Problems.FieldViolation;
import io.swagger.v3.oas.annotations.media.Schema;
import java.net.URI;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * The shape of every error response, for the API description only. At runtime the body is Spring's
 * {@link org.springframework.http.ProblemDetail}, whose Java form (with its {@code properties} map) differs from the
 * JSON it produces; this record describes the JSON.
 *
 * @param type identifies the kind of error, e.g. {@code /problems/invalid-credentials}; clients branch on this
 * @param title a summary that is the same for every error of this type
 * @param status the HTTP status code
 * @param detail what went wrong with this request
 * @param instance the path of the request that failed
 * @param errors the rejected fields, for {@code /problems/validation} only
 */
@Schema(name = "Problem")
public record ProblemResponse(
        URI type,
        String title,
        int status,
        String detail,
        URI instance,
        @Nullable List<FieldViolation> errors) {}
