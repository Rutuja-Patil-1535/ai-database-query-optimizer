
package com.ai.database_project.security;

import com.ai.database_project.user.User;
import com.ai.database_project.user.Role;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;
    private User user;

    @BeforeEach
    void setUp() {

        // Base64-encoded 256-bit secret for testing
        String secret = "MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=";

        jwtService = new JwtService(secret, 3600000);

        user = User.builder()
                .id(1L)
                .name("John")
                .email("john@gmail.com")
                .password("encodedPassword")
                .role(Role.USER)
                .build();
    }

    @Test
    void shouldGenerateTokenSuccessfully() {

        String token = jwtService.generateToken(user);

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void shouldExtractUsernameSuccessfully() {

        String token = jwtService.generateToken(user);

        String username = jwtService.extractUsername(token);

        assertEquals("john@gmail.com", username);
    }

    @Test
    void shouldValidateTokenSuccessfully() {

        String token = jwtService.generateToken(user);

        boolean result = jwtService.isTokenValid(token, user);

        assertTrue(result);
    }

    @Test
    void shouldReturnFalseForDifferentUsername() {

        String token = jwtService.generateToken(user);

        UserDetails anotherUser =
                org.springframework.security.core.userdetails.User
                        .withUsername("another@gmail.com")
                        .password("password")
                        .authorities("ROLE_USER")
                        .build();

        boolean result = jwtService.isTokenValid(token, anotherUser);

        assertFalse(result);
    }
}

