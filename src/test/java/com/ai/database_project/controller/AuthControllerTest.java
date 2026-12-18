package com.ai.database_project.controller;

import com.ai.database_project.dto.AuthResponse;
import com.ai.database_project.dto.LoginRequest;
import com.ai.database_project.dto.RegisterRequest;
import com.ai.database_project.dto.UserRegiResponse;
import com.ai.database_project.security.JwtService;
import com.ai.database_project.serivce.AuthService;
import com.ai.database_project.user.Role;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    // 1. Registration test
    @Test
    void shouldRegisterUserSuccessfully() throws Exception {

        RegisterRequest request = new RegisterRequest(
                "John",
                "john@gmail.com",
                "password123"
        );

        UserRegiResponse response = new UserRegiResponse(
                1L,
                "John",
                "john@gmail.com",
                Role.USER
        );

        when(authService.register(any(RegisterRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))

                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("John"))
                .andExpect(jsonPath("$.email").value("john@gmail.com"))
                .andExpect(jsonPath("$.role").value("USER"));
    }


    // 2. Login test
    @Test
    void shouldLoginUserSuccessfully() throws Exception {

        LoginRequest request = new LoginRequest(
                "john@gmail.com",
                "password123"
        );

        AuthResponse response = new AuthResponse(
                "mock-jwt-token",
                Role.USER
        );

        when(authService.login(any(LoginRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("mock-jwt-token"))
                .andExpect(jsonPath("$.role").value("USER"));
    }
}

