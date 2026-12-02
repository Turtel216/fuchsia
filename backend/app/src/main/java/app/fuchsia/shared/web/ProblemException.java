package app.fuchsia.shared.web;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

/** Ends a request with a problem-details response; thrown from controllers when a request cannot be served. */
public class ProblemException extends ErrorResponseException {

    private static final long serialVersionUID = 1L;

    /** A problem of the given type; see {@link Problems#of(HttpStatus, String, String, String)}. */
    public ProblemException(HttpStatus status, String type, String title, String detail) {
        this(Problems.of(status, type, title, detail));
    }

    private ProblemException(ProblemDetail problem) {
        super(HttpStatus.valueOf(problem.getStatus()), problem, null);
    }

    /** A validation failure detected beyond Bean Validation, reported in the same shape. */
    public static ProblemException invalidField(String field, String message) {
        return new ProblemException(Problems.validation(List.of(new Problems.FieldViolation(field, message))));
    }
}
