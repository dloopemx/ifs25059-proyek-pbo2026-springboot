package org.delcom.ifs25059springbootcompetia.config;

import org.delcom.ifs25059springbootcompetia.domain.exception.AuthorizationException;
import org.delcom.ifs25059springbootcompetia.domain.exception.ConflictException;
import org.delcom.ifs25059springbootcompetia.domain.exception.EntityNotFoundException;
import org.delcom.ifs25059springbootcompetia.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;

import java.io.InputStream;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ApiExceptionHandlerTest {
    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @SuppressWarnings("unused")
    void sampleEndpoint(String body) { }

    private MethodArgumentNotValidException invalid(FieldError error) throws Exception {
        BeanPropertyBindingResult result = new BeanPropertyBindingResult(new Object(), "request");
        if (error != null) result.addError(error);
        MethodParameter parameter = new MethodParameter(getClass().getDeclaredMethod("sampleEndpoint", String.class), 0);
        return new MethodArgumentNotValidException(parameter, result);
    }

    private static void assertResponse(ResponseEntity<Map<String, String>> response, HttpStatus status, String message) {
        assertEquals(status.value(), response.getStatusCode().value());
        assertEquals(message, response.getBody().get("message"));
    }

    @Test void beanValidationErrorsReturnTheFirstFieldMessage() throws Exception {
        assertResponse(handler.handleValidation(invalid(new FieldError("request", "email", "Email tidak valid"))),
                HttpStatus.BAD_REQUEST, "Email tidak valid");
        assertResponse(handler.handleValidation(invalid(new FieldError("request", "email", null, false, null, null, null))),
                HttpStatus.BAD_REQUEST, "Periksa kembali data yang dimasukkan.");
        assertResponse(handler.handleValidation(invalid(null)), HttpStatus.BAD_REQUEST, "Data yang dikirim belum valid.");
    }

    @Test void domainErrorsMapToMatchingStatusCodes() {
        assertResponse(handler.handleNotFound(new EntityNotFoundException("Tim tidak ditemukan.")), HttpStatus.NOT_FOUND, "Tim tidak ditemukan.");
        assertResponse(handler.handleForbidden(new AuthorizationException("Bukan pemilik.")), HttpStatus.FORBIDDEN, "Bukan pemilik.");
        assertResponse(handler.handleConflict(new ConflictException("Email sudah terdaftar.")), HttpStatus.CONFLICT, "Email sudah terdaftar.");
        assertResponse(handler.handleDomain(new ValidationException("Data salah.")), HttpStatus.BAD_REQUEST, "Data salah.");
    }

    @Test void malformedBodyAndOversizedUploadAreClientErrors() {
        HttpInputMessage input = new HttpInputMessage() {
            @Override public InputStream getBody() { return InputStream.nullInputStream(); }
            @Override public HttpHeaders getHeaders() { return new HttpHeaders(); }
        };
        assertResponse(handler.handleUnreadable(new HttpMessageNotReadableException("bad json", input)),
                HttpStatus.BAD_REQUEST, "Format data yang dikirim tidak valid.");
        assertResponse(handler.handleUploadTooLarge(new MaxUploadSizeExceededException(5L * 1024 * 1024)),
                HttpStatus.CONTENT_TOO_LARGE, "Ukuran file maksimal 5 MB.");
    }

    @Test void frameworkErrorsKeepTheirStatusAndOthersBecome500() {
        ResponseEntity<Map<String, String>> notAllowed = handler.handleUnexpected(new ResponseStatusException(HttpStatus.METHOD_NOT_ALLOWED));
        assertEquals(405, notAllowed.getStatusCode().value());
        assertResponse(handler.handleUnexpected(new IllegalStateException("db down")),
                HttpStatus.INTERNAL_SERVER_ERROR, "Terjadi kesalahan pada server. Silakan coba kembali.");
    }
}
