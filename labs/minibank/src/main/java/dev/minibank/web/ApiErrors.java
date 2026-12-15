package dev.minibank.web;

import dev.minibank.BusinessRuleException;
import dev.minibank.NotFoundException;
import dev.minibank.money.InvalidAmountException;
import dev.minibank.transfer.StepUpRequiredException;
import java.net.URI;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** One place turns exceptions into RFC 9457 problem responses. Details never include internals. */
@RestControllerAdvice
class ApiErrors extends ResponseEntityExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(ApiErrors.class);

    @ExceptionHandler
    ProblemDetail refused(BusinessRuleException e) {
        HttpStatus status = switch (e.code()) {
            case "already-decided" -> HttpStatus.CONFLICT;
            case "same-person" -> HttpStatus.FORBIDDEN;
            default -> HttpStatus.UNPROCESSABLE_CONTENT;
        };
        return problem(status, e.code(), e.getMessage());
    }

    @ExceptionHandler
    ProblemDetail notFound(NotFoundException e) {
        return problem(HttpStatus.NOT_FOUND, "not-found", "Not found");
    }

    @ExceptionHandler
    ProblemDetail invalidAmount(InvalidAmountException e) {
        return problem(HttpStatus.BAD_REQUEST, "invalid-amount", "The amount has too many decimals for this currency");
    }

    /** RFC 9470: tell the client which login strength it needs, so it can send the user back to log in. */
    @ExceptionHandler
    ResponseEntity<ProblemDetail> stepUp(StepUpRequiredException e) {
        String challenge = "Bearer error=\"insufficient_user_authentication\", acr_values=\"" + e.requiredAcr() + "\"";
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .header(HttpHeaders.WWW_AUTHENTICATE, challenge)
                .body(problem(HttpStatus.UNAUTHORIZED, "step-up-required", e.getMessage()));
    }

    /** Let Spring Security answer. Without this, the handler below would turn a 403 into a 500. */
    @ExceptionHandler
    void denied(AccessDeniedException e) {
        throw e;
    }

    @ExceptionHandler
    ProblemDetail unexpected(Exception e) {
        log.error("unexpected failure", e);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "internal-error", "Something went wrong");
    }

    /** Raised when only the body is validated. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException e, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        var fields = e.getBindingResult().getFieldErrors().stream()
                .map(f -> fieldError(f.getField(), f.getDefaultMessage())).toList();
        return handleExceptionInternal(e, invalidFields(fields), headers, status, request);
    }

    /** Raised instead as soon as a header or query parameter has its own constraint. */
    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException e, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        var fields = e.getParameterValidationResults().stream()
                .flatMap(result -> result.getResolvableErrors().stream().map(error -> fieldError(
                        error instanceof FieldError f ? f.getField() : result.getMethodParameter().getParameterName(),
                        error.getDefaultMessage())))
                .toList();
        return handleExceptionInternal(e, invalidFields(fields), headers, status, request);
    }

    private static Map<String, String> fieldError(String field, String message) {
        return Map.of("field", String.valueOf(field), "message", String.valueOf(message));
    }

    private static ProblemDetail invalidFields(List<Map<String, String>> fields) {
        ProblemDetail body = problem(HttpStatus.BAD_REQUEST, "invalid-request", "Some fields are not valid");
        body.setProperty("errors", fields);
        return body;
    }

    private static ProblemDetail problem(HttpStatus status, String code, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setType(URI.create("urn:minibank:problem:" + code));
        return problem;
    }
}
