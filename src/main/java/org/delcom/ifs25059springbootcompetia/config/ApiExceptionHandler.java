package org.delcom.ifs25059springbootcompetia.config;

import org.delcom.ifs25059springbootcompetia.domain.exception.AuthorizationException;
import org.delcom.ifs25059springbootcompetia.domain.exception.ConflictException;
import org.delcom.ifs25059springbootcompetia.domain.exception.DomainException;
import org.delcom.ifs25059springbootcompetia.domain.exception.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.Map;

/** Maps domain and framework exceptions to JSON {"message": ...} responses with proper HTTP status codes. */
@RestControllerAdvice
public class ApiExceptionHandler {
    private static final Logger LOG = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getDefaultMessage() == null ? "Periksa kembali data yang dimasukkan." : error.getDefaultMessage())
                .orElse("Data yang dikirim belum valid.");
        return body(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleUnreadable(HttpMessageNotReadableException exception) {
        return body(HttpStatus.BAD_REQUEST, "Format data yang dikirim tidak valid.");
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, String>> handleUploadTooLarge(MaxUploadSizeExceededException exception) {
        return body(HttpStatus.CONTENT_TOO_LARGE, "Ukuran file maksimal 5 MB.");
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(EntityNotFoundException exception) {
        return body(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(AuthorizationException.class)
    public ResponseEntity<Map<String, String>> handleForbidden(AuthorizationException exception) {
        return body(HttpStatus.FORBIDDEN, exception.getMessage());
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<Map<String, String>> handleConflict(ConflictException exception) {
        return body(HttpStatus.CONFLICT, exception.getMessage());
    }

    /** ValidationException and any other DomainException are client errors. */
    @ExceptionHandler(DomainException.class)
    public ResponseEntity<Map<String, String>> handleDomain(DomainException exception) {
        return body(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleUnexpected(Exception exception) {
        if (exception instanceof ErrorResponse response) {
            // Spring MVC errors (404 route, 405 method, missing parameter, ...) keep their own status.
            return ResponseEntity.status(response.getStatusCode())
                    .body(Map.of("message", "Permintaan tidak dapat diproses (" + response.getStatusCode().value() + ")."));
        }
        LOG.error("Kesalahan tak terduga pada API", exception);
        return body(HttpStatus.INTERNAL_SERVER_ERROR, "Terjadi kesalahan pada server. Silakan coba kembali.");
    }

    private static ResponseEntity<Map<String, String>> body(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("message", message));
    }
}
