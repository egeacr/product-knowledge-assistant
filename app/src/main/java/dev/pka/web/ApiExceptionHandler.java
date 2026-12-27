package dev.pka.web;

import dev.pka.product.ProductNotFoundException;
import org.springframework.http.*;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * One place that turns exceptions into HTTP error responses (week 3, T3.1).
 * Read docs/lessons/03-errors-and-validation.md first.
 *
 * <p>Every error body is a {@link org.springframework.http.ProblemDetail} (RFC 9457, content type
 * {@code application/problem+json}): {@code type, title, status, detail, instance} + our own properties.
 *
 * <p>Extending {@link ResponseEntityExceptionHandler} gives correct answers for Spring MVC's own errors
 * for free (malformed JSON → 400, wrong HTTP method → 405, unknown URL → 404).
 *
 * <p>TODO (T3.1): add three handlers.
 * <ol>
 *   <li>{@code ProductNotFoundException} → 404, title {@code "Product not found"},
 *       detail = the exception message. Then remove {@code @ResponseStatus} from the exception.</li>
 *   <li>Override {@code handleMethodArgumentNotValid(...)} → 400, title {@code "Validation failed"},
 *       and a property {@code errors}: a map of field name → message,
 *       e.g. {@code {"message": "message must not be blank"}}.</li>
 *   <li>Any other {@code Exception} → 500, title {@code "Internal error"},
 *       detail {@code "Unexpected error"}. Never send {@code ex.getMessage()} to the client
 *       (it can contain internals). Log the exception with {@code log.error(...)} instead.</li>
 * </ol>
 * Tests: {@code ApiErrorHandlingTest}, {@code ChatControllerTest}.
 */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {
    @ExceptionHandler(ProductNotFoundException.class)
    ProblemDetail handleNotFound(ProductNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Product not found");
        return problem;
    }

    @ExceptionHandler(Exception.class)
    ProblemDetail handleUnexpected(Exception ex) {
        logger.error("Unexpected error", ex);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error");
        problem.setTitle("Internal error");
        return problem;
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        Map<String, String> errors = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField, FieldError::getDefaultMessage,
                        (first, second) -> first));

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Request is not valid");
        problem.setTitle("Validation failed");
        problem.setProperty("errors", errors);
        return ResponseEntity.badRequest().body(problem);
    }
}
