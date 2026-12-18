package com.ai.database_project.dto;

import com.ai.database_project.user.Role;

public record UserRegiResponse(
        Long id,
        String name,
        String email,
        Role role
) {
}
