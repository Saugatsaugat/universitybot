package com.saugat.universitybot.controller;

import com.saugat.universitybot.service.IService;
import com.saugat.universitybot.wrapper.UserVo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class UserControllerTest {

    private UserController controller;
    private IService<UserVo, Long> service;

    @BeforeEach
    void setUp() {
        service = mock(IService.class);
        controller = new UserController(service);
    }

    @Test
    void testGetService() {
        IService<UserVo, Long> returnedService = controller.getService();
        assertEquals(service, returnedService);
    }

    @Test
    void testGetResourceName() {
        String resourceName = controller.getResourceName();
        assertEquals("User", resourceName);
    }

    @Test
    void testControllerExtendsAbstractController() {
        assertTrue(controller instanceof AbstractController);
    }
}
