package dev.pka.web;

import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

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
}
