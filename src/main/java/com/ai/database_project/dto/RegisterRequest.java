package com.ai.database_project.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest (
        @NotBlank(message = "Name is required")
        String name,
        @Email(message="email format is wrong")
        @NotBlank(message = "Email is required")
        String email,
        @NotBlank(message = "Password is required")
        @Size(min=8,message="Password length must be at least 8 characters")
        String password
){
}
