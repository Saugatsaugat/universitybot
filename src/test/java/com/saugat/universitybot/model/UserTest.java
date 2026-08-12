package com.saugat.universitybot.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void testDefaultConstructor() {
        User user = new User();
        assertNotNull(user);
        assertNull(user.getEmail());
        assertNull(user.getMobile());
        assertNull(user.getPass());
    }

    @Test
    void testParameterizedConstructor() {
        User user = new User("test@example.com", "1234567890", "password123");
        assertEquals("test@example.com", user.getEmail());
        assertEquals("1234567890", user.getMobile());
        assertEquals("password123", user.getPass());
    }

    @Test
    void testSettersAndGetters() {
        User user = new User();
        
        user.setEmail("new@example.com");
        assertEquals("new@example.com", user.getEmail());
        
        user.setMobile("9876543210");
        assertEquals("9876543210", user.getMobile());
        
        user.setPass("newpassword");
        assertEquals("newpassword", user.getPass());
    }

    @Test
    void testInheritance() {
        User user = new User();
        assertTrue(user instanceof EntityChangeTracker);
        assertTrue(user instanceof PKEntity);
    }
}
