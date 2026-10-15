package com.saugat.universitybot.exceptions;

import com.saugat.universitybot.wrapper.api.APIErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.stream.Stream;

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

    @ParameterizedTest
    @MethodSource("provideExceptionScenarios")
    void testExceptionHandlersReturnCorrectResponse(Exception exception, HttpStatus expectedStatus, String expectedError) {
        ResponseEntity<APIErrorResponse> response;

        if (exception instanceof BusinessException) {
            response = exceptionHandler.handleBusiness((BusinessException) exception, request);
        } else if (exception instanceof ResourceNotFoundException) {
            response = exceptionHandler.handleResourceNotFound((ResourceNotFoundException) exception, request);
        } else {
            response = exceptionHandler.handleGeneral(exception, request);
        }

        assertEquals(expectedStatus, response.getStatusCode());
        APIErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(expectedStatus.toString(), body.status);
        assertEquals(expectedError, body.error);
        assertEquals(exception.getMessage(), body.message);
        assertEquals("/api/test", body.path);
        assertNotNull(body.requestId);
        assertNotNull(body.timestamp);
    }

    private static Stream<Arguments> provideExceptionScenarios() {
        return Stream.of(
                Arguments.of(
                        new BusinessException("ERR001", HttpStatus.CONFLICT, "VALIDATION_ERROR", "Invalid input data"),
                        HttpStatus.CONFLICT,
                        "VALIDATION_ERROR"
                ),
                Arguments.of(
                        new ResourceNotFoundException("User not found with id: 123"),
                        HttpStatus.NOT_FOUND,
                        "RESOURCE_NOT_FOUND"
                ),
                Arguments.of(
                        new RuntimeException("Unexpected error occurred"),
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "INTERNAL_SERVER_ERROR"
                )
        );
    }

    @Test
    void testGenerateRequestIdUniqueness() {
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
