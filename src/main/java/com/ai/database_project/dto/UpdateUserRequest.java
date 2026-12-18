package com.ai.database_project.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UpdateUserRequest(
        @NotBlank
        String name,

        @Email(message="email format is wrong")
        @NotBlank(message = "Email is required")
        String email
) {
}
