package com.ai.database_project.dto;

import com.ai.database_project.enums.DatabaseType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record IndexRecommendationRequest(
        @NotNull
        DatabaseType databaseType,
        @NotBlank
        String query,
        @NotBlank
        String schema,
        String existingIndexes
) {
}
