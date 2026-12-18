package com.ai.database_project.dto;

import java.util.List;

public record SqlOptimizationResponse(
        String originalSql,
        List<String> queryPlan,
        String optimizationSuggestions

) {
}
