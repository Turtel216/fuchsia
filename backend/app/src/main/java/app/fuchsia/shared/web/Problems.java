package app.fuchsia.shared.web;

import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

/**
 * RFC 9457 problem details with a stable {@code type} per kind of error. Clients branch on the type, never on the
 * human-readable title or detail, so those can be reworded freely.
 */
public final class Problems {

    private static final String TYPE_PREFIX = "/problems/";

    /** One rejected field; {@code field} is empty when the error concerns the request as a whole. */
    public record FieldViolation(String field, String message) {}

    private Problems() {}

    /**
     * A problem of the given type.
     *
     * @param type the slug that identifies this kind of error, e.g. {@code invalid-credentials}
     * @param title a short summary that is the same for every occurrence of this type
     * @param detail an explanation of this particular occurrence
     */
    public static ProblemDetail of(HttpStatus status, String type, String title, String detail) {
        var problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setType(URI.create(TYPE_PREFIX + type));
        problem.setTitle(title);
        return problem;
    }

    /** A request whose fields failed validation, with one entry per offending field under {@code errors}. */
    public static ProblemDetail validation(List<FieldViolation> violations) {
        var problem =
                of(HttpStatus.BAD_REQUEST, "validation", "Invalid request", "The request contains invalid fields.");
        problem.setProperty("errors", List.copyOf(violations));
        return problem;
    }
}
