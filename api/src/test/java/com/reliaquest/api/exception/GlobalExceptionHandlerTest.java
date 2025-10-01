package com.reliaquest.api.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    @DisplayName("Should handle EmployeeNotFoundException with 404")
    void testHandleEmployeeNotFound() {
        EmployeeNotFoundException ex = new EmployeeNotFoundException("Employee not found");

        ResponseEntity<ErrorResponse> response = handler.handleEmployeeNotFound(ex);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Employee not found", response.getBody().getMessage());
        assertEquals(HttpStatus.NOT_FOUND.name(), response.getBody().getStatus());
        assertNotNull(response.getBody().getTimeStamp());
    }

    @Test
    @DisplayName("Should handle EmployeeCreationException with 400")
    void testHandleEmployeeCreation() {
        EmployeeCreationException ex = new EmployeeCreationException("Creation failed");

        ResponseEntity<ErrorResponse> response = handler.handleEmployeeCreation(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Creation failed", response.getBody().getMessage());
        assertEquals(HttpStatus.BAD_REQUEST.name(), response.getBody().getStatus());
        assertNotNull(response.getBody().getTimeStamp());
    }

    @Test
    @DisplayName("Should handle WebClientResponseException with 429 Too Many Requests")
    void testHandleWebClientException_TooManyRequests() {
        WebClientResponseException ex = WebClientResponseException.create(
                429, "Too Many Requests", null, null, null);

        ResponseEntity<ErrorResponse> response = handler.handleWebClientException(ex);

        assertEquals(HttpStatus.TOO_MANY_REQUESTS, response.getStatusCode());
        assertEquals("Rate limit exceeded: Too many requests to external service", response.getBody().getMessage());
        assertEquals(HttpStatus.TOO_MANY_REQUESTS.name(), response.getBody().getStatus());
        assertNotNull(response.getBody().getTimeStamp());
    }

    @Test
    @DisplayName("Should handle WebClientResponseException with other status")
    void testHandleWebClientException_OtherStatus() {
        WebClientResponseException ex = WebClientResponseException.create(
                503, "Service Unavailable", null, null, null);

        ResponseEntity<ErrorResponse> response = handler.handleWebClientException(ex);

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("External service error"));
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE.name(), response.getBody().getStatus());
        assertNotNull(response.getBody().getTimeStamp());
    }

    @Test
    @DisplayName("Should handle MethodArgumentNotValidException with validation error messages")
    void testHandleValidationException() {
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError error1 = new FieldError("object", "field1", "must not be blank");
        FieldError error2 = new FieldError("object", "field2", "must be positive");

        when(bindingResult.getFieldErrors()).thenReturn(List.of(error1, error2));
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);

        ResponseEntity<ErrorResponse> response = handler.handleValidationException(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        String message = response.getBody().getMessage();
        assertTrue(message.contains("field1: must not be blank"));
        assertTrue(message.contains("field2: must be positive"));
        assertEquals(HttpStatus.BAD_REQUEST.name(), response.getBody().getStatus());
        assertNotNull(response.getBody().getTimeStamp());
    }

    @Test
    @DisplayName("Should handle generic Exception with 500")
    void testHandleGenericException() {
        Exception ex = new Exception("Something went wrong");

        ResponseEntity<ErrorResponse> response = handler.handleGenericException(ex);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Unexpected error"));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.name(), response.getBody().getStatus());
        assertNotNull(response.getBody().getTimeStamp());
    }
}
