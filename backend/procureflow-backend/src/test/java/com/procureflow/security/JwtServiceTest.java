package com.procureflow.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.procureflow.user.Role;
import com.procureflow.user.User;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private static final String SECRET = "test-secret-that-is-at-least-32-characters-long";

    private User manager() {
        User user = mock(User.class);
        when(user.getEmail()).thenReturn("manager@test.com");
        when(user.getRole()).thenReturn(Role.MANAGER);
        return user;
    }

    @Test
    void tokenContainsEmailAndRole() {
        JwtService jwt = new JwtService(SECRET, 60);

        var claims = jwt.parse(jwt.createToken(manager()));

        assertEquals("manager@test.com", claims.getSubject());
        assertEquals("MANAGER", claims.get("role", String.class));
    }

    @Test
    void expiredTokenIsRefused() {
        JwtService jwt = new JwtService(SECRET, -1); // expired one minute ago
        String token = jwt.createToken(manager());

        assertThrows(JwtException.class, () -> jwt.parse(token));
    }

    @Test
    void tokenSignedWithAnotherSecretIsRefused() {
        String token = new JwtService(SECRET, 60).createToken(manager());
        JwtService other = new JwtService("another-secret-that-is-also-at-least-32-chars", 60);

        assertThrows(JwtException.class, () -> other.parse(token));
    }
}