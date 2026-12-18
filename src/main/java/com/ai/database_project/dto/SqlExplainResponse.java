package com.ai.database_project.dto;

import java.util.List;

public record SqlExplainResponse (
        String explanation,
        List<String> observations,
        List<String> optimizationIdeas
){
}
