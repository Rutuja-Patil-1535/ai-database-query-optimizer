package com.ai.database_project.dto;

import java.util.List;


public record QueryPlanResponse(

        String planExplanation,

        List<String> executionSteps,

        List<String> performanceBottlenecks,

        List<String> optimizationSuggestions,

        String overallAssessment

) {}

