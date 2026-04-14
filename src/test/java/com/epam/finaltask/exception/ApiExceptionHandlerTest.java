package com.epam.finaltask.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ApiExceptionHandlerTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void handleBadRequest_IllegalArgument_Returns400() {
        ResponseEntity<?> response = handler.handleBadRequest(new IllegalArgumentException("bad input"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("BAD_REQUEST", getStatusCode(response));
        assertEquals("bad input", getStatusMessage(response));
    }

    @Test
    void handleBadRequest_IllegalState_Returns400() {
        ResponseEntity<?> response = handler.handleBadRequest(new IllegalStateException("illegal state"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("BAD_REQUEST", getStatusCode(response));
    }

    @Test
    void handleAccessDenied_Returns403() {
        ResponseEntity<?> response = handler.handleAccessDenied(new AccessDeniedException("forbidden"));

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals("FORBIDDEN", getStatusCode(response));
        assertEquals("forbidden", getStatusMessage(response));
    }

    @Test
    void handleUnexpected_Returns500() {
        ResponseEntity<?> response = handler.handleUnexpected(new RuntimeException("unexpected"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("INTERNAL_SERVER_ERROR", getStatusCode(response));
        assertEquals("unexpected", getStatusMessage(response));
    }

    private String getStatusCode(ResponseEntity<?> response) {
        com.epam.finaltask.dto.api.ApiResponse<?> body =
                (com.epam.finaltask.dto.api.ApiResponse<?>) response.getBody();
        return body.getStatusCode();
    }

    private String getStatusMessage(ResponseEntity<?> response) {
        com.epam.finaltask.dto.api.ApiResponse<?> body =
                (com.epam.finaltask.dto.api.ApiResponse<?>) response.getBody();
        return body.getStatusMessage();
    }
}
