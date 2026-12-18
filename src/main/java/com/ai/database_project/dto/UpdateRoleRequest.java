package com.ai.database_project.dto;

import com.ai.database_project.user.Role;
import org.jetbrains.annotations.NotNull;

public record UpdateRoleRequest(
        @NotNull
        Role role
) {
}
