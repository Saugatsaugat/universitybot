package com.saugat.universitybot.controller;

import com.saugat.universitybot.service.IService;
import com.saugat.universitybot.wrapper.UserVo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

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

    @Test
    void testPingEndpoint() {
        ResponseEntity<String> response = controller.ping();
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Hello from User", response.getBody());
    }

    @Test
    void testGetMappingById() {
        Long testId = 1L;
        UserVo mockUser = new UserVo();
        mockUser.setId(testId);
        when(service.get(testId)).thenReturn(mockUser);

        ResponseEntity<?> response = controller.get(testId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(service).get(testId);
    }

    @Test
    void testGetMappingAll() {
        List<UserVo> mockUsers = List.of(new UserVo(), new UserVo());
        when(service.getAll()).thenReturn(mockUsers);

        ResponseEntity<?> response = controller.get();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(service).getAll();
    }

    @Test
    void testPostMapping() {
        UserVo newUser = new UserVo();
        UserVo createdUser = new UserVo();
        when(service.create(newUser)).thenReturn(createdUser);

        ResponseEntity<?> response = controller.create(newUser);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(service).create(newUser);
    }

    @Test
    void testPutMapping() {
        Long testId = 1L;
        UserVo updatedUser = new UserVo();
        when(service.edit(updatedUser, testId)).thenReturn(updatedUser);

        ResponseEntity<?> response = controller.edit(updatedUser, testId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(service).edit(updatedUser, testId);
    }

    @Test
    void testDeleteMapping() {
        Long testId = 1L;
        doNothing().when(service).delete(testId);

        ResponseEntity<?> response = controller.delete(testId);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(service).delete(testId);
    }
}
