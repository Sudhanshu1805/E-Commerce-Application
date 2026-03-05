package com.sudhanshu.ecommerce.common;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail handleBadCredentials(BadCredentialsException ex, HttpServletRequest req) {
        ProblemDetail pd = problem(HttpStatus.UNAUTHORIZED, "Invalid credentials",
                "Email or password is incorrect", req);
        return pd;
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDenied(AccessDeniedException ex, HttpServletRequest req) {
        // Authenticated but lacks permissions (e.g., missing ROLE_ADMIN)
        return problem(HttpStatus.FORBIDDEN, "Access denied",
                "You do not have permission to perform this action", req);
    }

    @ExceptionHandler(JwtException.class)
    public ProblemDetail handleJwt(JwtException ex, HttpServletRequest req) {
        // Invalid/expired token
        return problem(HttpStatus.UNAUTHORIZED, "Invalid token",
                "Your token is invalid or expired", req);
    }

    // ---------- Validation ----------

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpServletRequest req) {
        ProblemDetail pd = problem(HttpStatus.BAD_REQUEST, "Validation failed",
                "One or more request fields are invalid", req);

        List<Map<String, Object>> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("field", fe.getField());
                    m.put("rejectedValue", fe.getRejectedValue());
                    m.put("message", fe.getDefaultMessage());
                    return m;
                })
                .toList();

        pd.setProperty("errors", errors);
        return pd;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest req) {
        ProblemDetail pd = problem(HttpStatus.BAD_REQUEST, "Constraint violation",
                "One or more constraints were violated", req);

        List<Map<String, Object>> errors = ex.getConstraintViolations().stream()
                .map(v -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("property", v.getPropertyPath().toString());
                    m.put("invalidValue", v.getInvalidValue());
                    m.put("message", v.getMessage());
                    return m;
                })
                .toList();

        pd.setProperty("errors", errors);
        return pd;
    }

    // ---------- Client Errors ----------

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest req) {
        return problem(HttpStatus.BAD_REQUEST, "Bad request", ex.getMessage(), req);
    }

    // ---------- Catch-all (last resort) ----------

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleOther(Exception ex, HttpServletRequest req) {
        // Avoid leaking internals; log ex server-side if desired.
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Server error",
                "An unexpected error occurred", req);
    }

    private ProblemDetail problem(HttpStatus status, String title, String detail, HttpServletRequest req) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setTitle(title);
        pd.setProperty("timestamp", OffsetDateTime.now().toString());
        pd.setInstance(URI.create(req.getRequestURI()));
        return pd;
    }
}