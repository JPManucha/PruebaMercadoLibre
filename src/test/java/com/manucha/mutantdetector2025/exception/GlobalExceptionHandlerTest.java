package com.manucha.mutantdetector2025.exception;

import com.manucha.mutantdetector2025.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    private HttpServletRequest mockRequest(String path) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI(path);
        return request;
    }

    @Test
    void handleConstraintViolation_shouldReturn400() {
        ConstraintViolationException ex =
                new ConstraintViolationException("violación de constraint", null);

        ResponseEntity<ErrorResponse> response =
                handler.handleConstraintViolation(ex, mockRequest("/mutant"));

        assertEquals(400, response.getStatusCode().value());
        assertEquals("/mutant", response.getBody().path());
    }

    @Test
    void handleIllegalArgument_shouldReturn400() {
        IllegalArgumentException ex = new IllegalArgumentException("mensaje ilegal");

        ResponseEntity<ErrorResponse> response =
                handler.handleIllegalArgument(ex, mockRequest("/mutant"));

        assertEquals(400, response.getStatusCode().value());
        assertEquals("mensaje ilegal", response.getBody().message());
    }

    @Test
    void handleDnaHashError_shouldReturn500() {
        DnaHashCalculationException ex =
                new DnaHashCalculationException("Error calculando hash SHA-256 del ADN", null);

        ResponseEntity<ErrorResponse> response =
                handler.handleDnaHashError(ex, mockRequest("/mutant"));

        assertEquals(500, response.getStatusCode().value());
        assertEquals("Error calculando hash SHA-256 del ADN", response.getBody().message());
    }

    @Test
    void handleGenericError_shouldReturn500() {
        Exception ex = new Exception("algo muy raro pasó");

        ResponseEntity<ErrorResponse> response =
                handler.handleGenericError(ex, mockRequest("/mutant"));

        assertEquals(500, response.getStatusCode().value());
        assertEquals("Unexpected error", response.getBody().message());
    }
}
