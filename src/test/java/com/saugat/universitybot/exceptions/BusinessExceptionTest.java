package com.saugat.universitybot.exceptions;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;

class BusinessExceptionTest {

    @Test
    void testConstructorAndGetters() {
        BusinessException ex = new BusinessException(
                "ERR001",
                HttpStatus.BAD_REQUEST,
                "VALIDATION_ERROR",
                "Invalid input data"
        );

        assertEquals("ERR001", ex.getCode());
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("VALIDATION_ERROR", ex.getError());
        assertEquals("Invalid input data", ex.getMessage());
    }

    @Test
    void testIsRuntimeException() {
        BusinessException ex = new BusinessException(
                "ERR002",
                HttpStatus.CONFLICT,
                "CONFLICT_ERROR",
                "Resource conflict"
        );

        assertTrue(ex instanceof RuntimeException);
    }

    @Test
    void testWithConflictStatus() {
        BusinessException ex = new BusinessException(
                "ERR003",
                HttpStatus.CONFLICT,
                "DUPLICATE_RESOURCE",
                "Resource already exists"
        );

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("DUPLICATE_RESOURCE", ex.getError());
    }

    @Test
    void testWithNotFoundStatus() {
        BusinessException ex = new BusinessException(
                "ERR004",
                HttpStatus.NOT_FOUND,
                "NOT_FOUND",
                "Resource not found"
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        assertEquals("NOT_FOUND", ex.getError());
    }
}
