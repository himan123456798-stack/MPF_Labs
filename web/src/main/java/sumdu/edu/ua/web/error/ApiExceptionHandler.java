package sumdu.edu.ua.web.error;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.servlet.ModelAndView;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;
import java.util.NoSuchElementException;

@ControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> badRequest(IllegalArgumentException e) {
        return error(HttpStatus.BAD_REQUEST, e);
    }

    @ExceptionHandler(NoSuchElementException.class)
    public Object notFound(NoSuchElementException e, HttpServletRequest request) {
        if (request.getServletPath().startsWith("/api/")) {
            return error(HttpStatus.NOT_FOUND, e);
        }
        return new ModelAndView("error/404", HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public Object forbidden(AccessDeniedException e, HttpServletRequest request) {
        if (request.getServletPath().startsWith("/api/")) {
            return error(HttpStatus.FORBIDDEN, e);
        }
        return new ModelAndView("error/403", HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> conflict(IllegalStateException e) {
        return error(HttpStatus.CONFLICT, e);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> internalError(Exception e) {
        log.error("Unexpected request failure", e);
        return ResponseEntity.internalServerError()
                .body(Map.of("status", 500, "message", "Internal server error"));
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception e, Object body,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        log.warn("HTTP {}: {}", status.value(), e.getClass().getSimpleName());
        String message = status.is5xxServerError() ? "Internal server error"
                : "Invalid HTTP request";
        return super.handleExceptionInternal(e,
                Map.of("status", status.value(), "message", message), headers, status, request);
    }

    private ResponseEntity<Map<String, Object>> error(HttpStatus status, Exception e) {
        log.warn("HTTP {}: {}", status.value(), e.getMessage());
        return ResponseEntity.status(status)
                .body(Map.of("status", status.value(), "message", String.valueOf(e.getMessage())));
    }
}
