package com.ai.database_project.history.dto;

import com.ai.database_project.enums.DatabaseType;
import com.ai.database_project.history.OperationType;

import java.time.LocalDateTime;

public record QueryHistoryResponse(
        Long id,
        String sqlQuery,
        OperationType operationType,
        String result,
        LocalDateTime createdAt,
        DatabaseType databaseType
) {
}
