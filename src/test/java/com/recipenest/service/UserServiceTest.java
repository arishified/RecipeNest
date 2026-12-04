package com.recipenest.service;

import com.recipenest.dao.UserDAO;
import com.recipenest.exception.ServiceException;
import com.recipenest.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserDAO userDAO;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userDAO);
    }

    @Test
    void register_validInput_createsUser() throws Exception {
        when(userDAO.getUserByEmail("arshu@example.com")).thenReturn(null);
        when(userDAO.registerUser(any(User.class))).thenReturn(true);

        boolean result = userService.register("Arshu", "arshu@example.com", "StrongPass1");

        assertTrue(result);
        verify(userDAO).registerUser(any(User.class));
    }

    @Test
    void register_duplicateEmail_throwsServiceException() throws Exception {
        when(userDAO.getUserByEmail("arshu@example.com")).thenReturn(new User());

        assertThrows(ServiceException.class, () ->
                userService.register("Arshu", "arshu@example.com", "StrongPass1"));
        verify(userDAO, never()).registerUser(any());
    }

    @Test
    void register_shortPassword_throwsServiceException() {
        assertThrows(ServiceException.class, () ->
                userService.register("Arshu", "arshu@example.com", "123"));
        verifyNoInteractions(userDAO);
    }

    @Test
    void authenticate_validCredentials_returnsUser() throws Exception {
        User stored = new User();
        stored.setUserId(1);
        stored.setName("Arshu");
        stored.setEmail("arshu@example.com");
        stored.setPassword("hashedSecret");

        when(userDAO.getUserByEmail("arshu@example.com")).thenReturn(stored);
        when(userDAO.verifyPassword("Secret123", "hashedSecret")).thenReturn(true);

        User authenticated = userService.authenticate("arshu@example.com", "Secret123");

        assertEquals(1, authenticated.getUserId());
        assertEquals("Arshu", authenticated.getName());
    }

    @Test
    void authenticate_wrongPassword_throwsServiceException() throws Exception {
        User stored = new User();
        stored.setEmail("arshu@example.com");
        stored.setPassword("hashedSecret");

        when(userDAO.getUserByEmail("arshu@example.com")).thenReturn(stored);
        when(userDAO.verifyPassword("WrongPass", "hashedSecret")).thenReturn(false);

        assertThrows(ServiceException.class, () ->
                userService.authenticate("arshu@example.com", "WrongPass"));
    }
}