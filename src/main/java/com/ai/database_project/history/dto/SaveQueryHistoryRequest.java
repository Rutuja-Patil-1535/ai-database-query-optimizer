package com.ai.database_project.history.dto;

import com.ai.database_project.enums.DatabaseType;
import com.ai.database_project.history.OperationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SaveQueryHistoryRequest(
        @NotBlank
        String sqlQuery,

        @NotNull
        OperationType operationType,

        String result,

        @NotNull
        DatabaseType databaseType
) {
}
