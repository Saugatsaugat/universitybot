package com.saugat.universitybot.exceptions;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ResourceNotFoundExceptionTest {

    @Test
    void testConstructorWithMessage() {
        ResourceNotFoundException ex = new ResourceNotFoundException("User not found with id: 123");
        assertEquals("User not found with id: 123", ex.getMessage());
    }

    @Test
    void testConstructorWithNullMessage() {
        ResourceNotFoundException ex = new ResourceNotFoundException(null);
        assertNull(ex.getMessage());
    }

    @Test
    void testConstructorWithEmptyMessage() {
        ResourceNotFoundException ex = new ResourceNotFoundException("");
        assertEquals("", ex.getMessage());
    }

    @Test
    void testIsRuntimeException() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Resource not found");
        assertTrue(ex instanceof RuntimeException);
    }

    @Test
    void testCanBeThrown() {
        assertThrows(ResourceNotFoundException.class, () -> {
            throw new ResourceNotFoundException("Test resource not found");
        });
    }
}
