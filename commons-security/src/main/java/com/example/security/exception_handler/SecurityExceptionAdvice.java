package com.example.security.exception_handler;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Spring consults @ControllerAdvice beans in order, and the first one with a matching handler wins. The security
// advice needs HIGHEST_PRECEDENCE order so that GlobalExceptionHandler's @ExceptionHandler(Exception.class)
// does not swallow AccessDeniedException thrown by @PreAuthorize.
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SecurityExceptionAdvice {

    // @PreAuthorize might throw AccessDeniedException for unauthenticated calls with anonymous principals.
    // @PreAuthorize throws AccessDeniedException when permitAll URLs are annotated with it.
    @ExceptionHandler(AccessDeniedException.class)   // Also covers AuthorizationDeniedException
    public void handleAccessDeniedException(AccessDeniedException exception) {
        throw exception;    // Let Spring Security's filter chain handle it
    }

    @ExceptionHandler(AuthenticationException.class)
    public void handleAuthenticationException(AuthenticationException exception) {
        throw exception;    // Rethrow so the filter chain's entry point handles it
    }

    // You could also handle the exceptions like this
//    @ExceptionHandler(AccessDeniedException.class)
//    public ResponseEntity<Map<String, Object>> handleAccessDenied(AccessDeniedException ex,
//                                                                  HttpServletRequest request) {
//        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
//            "timestamp", Instant.now().toString(),
//            "status", 403,
//            "error", "Forbidden",
//            "message", "You do not have enough permissions to access this resource",
//            "path", request.getRequestURI()
//        ));
//    }
}
