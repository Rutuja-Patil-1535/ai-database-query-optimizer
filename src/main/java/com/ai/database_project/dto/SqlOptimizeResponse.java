package com.ai.database_project.dto;


import java.util.List;

public record SqlOptimizeResponse(
        String originalQuery,
        String optimizedQuery,
        String explanation,
        List<String> optimizations,
        List<String> indexSuggestions,
        List<String> warnings
) {}
