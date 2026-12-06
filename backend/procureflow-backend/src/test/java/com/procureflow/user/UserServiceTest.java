package com.procureflow.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

class UserServiceTest {

    private UserRepository repository;
    private PasswordEncoder encoder;
    private UserService service;
    private User manager;

    @BeforeEach
    void setUp() {
        repository = mock(UserRepository.class);
        encoder = mock(PasswordEncoder.class);
        service = new UserService(repository, encoder);
        manager = new User("Manager", "manager@test.com", "hash", Role.MANAGER, null);
        when(encoder.encode(any())).thenReturn("hash-of-password");
        when(repository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void shortPasswordIsRefused() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createUser("Ann", "ann@test.com", "short", Role.EMPLOYEE, 1L));
    }

    @Test
    void duplicateEmailIsRefused() {
        when(repository.existsByEmail("ann@test.com")).thenReturn(true);
        assertThrows(IllegalStateException.class,
                () -> service.createUser("Ann", "ann@test.com", "longenough1", Role.MANAGER, null));
    }

    @Test
    void employeeNeedsManager() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createUser("Ann", "ann@test.com", "longenough1", Role.EMPLOYEE, null));
    }

    @Test
    void managerIdMustBeAManager() {
        User notManager = new User("Bob", "bob@test.com", "hash", Role.EMPLOYEE, null);
        when(repository.findById(2L)).thenReturn(Optional.of(notManager));
        assertThrows(IllegalArgumentException.class,
                () -> service.createUser("Ann", "ann@test.com", "longenough1", Role.EMPLOYEE, 2L));
    }

    @Test
    void employeeIsCreatedUnderManagerWithHashedPassword() {
        when(repository.findById(1L)).thenReturn(Optional.of(manager));

        User created = service.createUser("Ann", "Ann@Test.com", "longenough1", Role.EMPLOYEE, 1L);

        assertEquals("ann@test.com", created.getEmail());
        assertEquals("hash-of-password", created.getPasswordHash());
        assertEquals(manager, created.getManager());
    }
}