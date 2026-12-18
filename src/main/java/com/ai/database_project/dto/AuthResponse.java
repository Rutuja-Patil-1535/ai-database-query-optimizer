package com.ai.database_project.dto;

import com.ai.database_project.user.Role;

public record AuthResponse(
        String token,
        Role role
) {
}
