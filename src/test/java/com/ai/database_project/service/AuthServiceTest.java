package com.ai.database_project.service;

import com.ai.database_project.dto.AuthResponse;
import com.ai.database_project.dto.LoginRequest;
import com.ai.database_project.dto.RegisterRequest;
import com.ai.database_project.dto.UserRegiResponse;
import com.ai.database_project.exception.EmailAlreadyExistsException;
import com.ai.database_project.security.JwtService;
import com.ai.database_project.serivce.AuthService;
import com.ai.database_project.user.Role;
import com.ai.database_project.user.User;
import com.ai.database_project.user.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;


    // 1. Successful registration
    @Test
    void shouldRegisterUserSuccessfully() {

        RegisterRequest request = new RegisterRequest(
                "John",
                "john@gmail.com",
                "password123"
        );

        when(userRepository.existsByEmail(request.email()))
                .thenReturn(false);

        when(passwordEncoder.encode(request.password()))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserRegiResponse response = authService.register(request);

        assertEquals("John", response.name());
        assertEquals("john@gmail.com", response.email());
        assertEquals(Role.USER, response.role());

        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));
    }


    // 2. Duplicate email
    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {

        RegisterRequest request = new RegisterRequest(
                "John",
                "john@gmail.com",
                "password123"
        );

        when(userRepository.existsByEmail(request.email()))
                .thenReturn(true);

        assertThrows(
                EmailAlreadyExistsException.class,
                () -> authService.register(request)
        );

        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(anyString());
    }


    // 3. Successful login
    @Test
    void shouldLoginUserSuccessfully() {

        LoginRequest request = new LoginRequest(
                "john@gmail.com",
                "password123"
        );

        User user = User.builder()
                .name("John")
                .email("john@gmail.com")
                .password("encodedPassword")
                .role(Role.USER)
                .build();

        when(userRepository.findByEmail(request.email()))
                .thenReturn(Optional.of(user));

        when(jwtService.generateToken(user))
                .thenReturn("mock-jwt-token");

        AuthResponse response = authService.login(request);

        assertEquals("mock-jwt-token", response.token());
        assertEquals(Role.USER, response.role());

        verify(authenticationManager).authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ));

        verify(jwtService).generateToken(user);
    }


    // 4. Invalid login credentials
    @Test
    void shouldThrowExceptionWhenLoginAuthenticationFails() {

        LoginRequest request = new LoginRequest(
                "john@gmail.com",
                "wrongPassword"
        );

        when(authenticationManager.authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ))).thenThrow(new BadCredentialsException("Invalid credentials"));

        assertThrows(
                BadCredentialsException.class,
                () -> authService.login(request)
        );

        verify(userRepository, never()).findByEmail(anyString());
        verify(jwtService, never()).generateToken(any(User.class));
    }
}

