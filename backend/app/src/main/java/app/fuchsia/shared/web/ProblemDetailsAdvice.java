package app.fuchsia.shared.web;

import app.fuchsia.shared.web.Problems.FieldViolation;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Renders every error the framework raises as problem details. Bean Validation failures additionally list each
 * offending field under {@code errors}, so forms can show the message next to the input it belongs to.
 */
@RestControllerAdvice
class ProblemDetailsAdvice extends ResponseEntityExceptionHandler {

    @Override
    protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        var result = exception.getBindingResult();
        var violations = Stream.concat(result.getFieldErrors().stream(), result.getGlobalErrors().stream())
                .map(ProblemDetailsAdvice::toViolation)
                .toList();
        return handleExceptionInternal(exception, Problems.validation(violations), headers, status, request);
    }

    private static FieldViolation toViolation(ObjectError error) {
        var field = error instanceof FieldError fieldError ? fieldError.getField() : "";
        return new FieldViolation(field, String.valueOf(error.getDefaultMessage()));
    }
}
