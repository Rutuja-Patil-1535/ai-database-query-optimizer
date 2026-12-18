package com.ai.database_project.security;


import com.ai.database_project.controller.UserController;
import com.ai.database_project.serivce.UserService;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@Import(SecurityConfig.class)
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private PasswordEncoder passwordEncoder;
    @Test
    void shouldRejectUnauthenticatedUser() throws Exception {

        mockMvc.perform(get("/admin/getUsers"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectUserRoleFromAdminEndpoint() throws Exception {

        mockMvc.perform(get("/admin/getUsers")
                        .with(user("john").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowAdminAccess() throws Exception {

        mockMvc.perform(get("/admin/getUsers")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
    }
}
