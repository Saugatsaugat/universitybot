package com.saugat.universitybot.exceptions;

import com.saugat.universitybot.wrapper.api.APIErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
        request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/api/test");
    }

    @Test
    void testHandleBusinessException() {
        BusinessException ex = new BusinessException(
                "ERR001",
                HttpStatus.CONFLICT,
                "VALIDATION_ERROR",
                "Invalid input data"
        );

        ResponseEntity<APIErrorResponse> response = exceptionHandler.handleBusiness(ex, request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        APIErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals("409 CONFLICT", body.status);
        assertEquals("VALIDATION_ERROR", body.error);
        assertEquals("Invalid input data", body.message);
        assertEquals("/api/test", body.path);
        assertNotNull(body.requestId);
        assertNotNull(body.timestamp);
    }

    @Test
    void testHandleResourceNotFoundException() {
        ResourceNotFoundException ex = new ResourceNotFoundException("User not found with id: 123");

        ResponseEntity<APIErrorResponse> response = exceptionHandler.handleResourceNotFound(ex, request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        APIErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals("404 NOT_FOUND", body.status);
        assertEquals("RESOURCE_NOT_FOUND", body.error);
        assertEquals("User not found with id: 123", body.message);
        assertEquals("/api/test", body.path);
        assertNotNull(body.requestId);
        assertNotNull(body.timestamp);
    }

    @Test
    void testHandleGeneralException() {
        Exception ex = new RuntimeException("Unexpected error occurred");

        ResponseEntity<APIErrorResponse> response = exceptionHandler.handleGeneral(ex, request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        APIErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals("503 SERVICE_UNAVAILABLE", body.status);
        assertEquals("INTERNAL_SERVER_ERROR", body.error);
        assertEquals("Unexpected error occurred", body.message);
        assertEquals("/api/test", body.path);
        assertNotNull(body.requestId);
        assertNotNull(body.timestamp);
    }

    @Test
    void testGenerateRequestId() {
        String requestId1 = exceptionHandler.generateRequestId();
        String requestId2 = exceptionHandler.generateRequestId();

        assertNotNull(requestId1);
        assertNotNull(requestId2);
        assertNotEquals(requestId1, requestId2);
    }

    @Test
    void testGenerateRequestIdFormat() {
        String requestId = exceptionHandler.generateRequestId();
        
        assertNotNull(requestId);
        assertTrue(requestId.matches("[a-f0-9-]{36}"), "Request ID should be a valid UUID format");
    }
}
