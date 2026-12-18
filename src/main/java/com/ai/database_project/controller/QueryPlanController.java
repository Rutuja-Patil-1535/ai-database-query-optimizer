package com.ai.database_project.controller;

import com.ai.database_project.dto.QueryPlanRequest;
import com.ai.database_project.dto.QueryPlanResponse;
import com.ai.database_project.serivce.QueryPlanService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/queryPlan")
public class QueryPlanController {

    private final QueryPlanService queryPlanService;

    public QueryPlanController(QueryPlanService queryPlanService) {
        this.queryPlanService = queryPlanService;
    }

    @PostMapping
    public QueryPlanResponse getQueryPlan(@Valid @RequestBody QueryPlanRequest request) {
        return queryPlanService.analyzeQueryPlan(request);
    }
}
