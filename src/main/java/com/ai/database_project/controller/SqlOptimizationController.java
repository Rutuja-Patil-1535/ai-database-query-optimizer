package com.ai.database_project.controller;

import com.ai.database_project.dto.SqlExplainRequest;
import com.ai.database_project.dto.SqlOptimizationResponse;
import com.ai.database_project.dto.SqlOptimizeRequest;
import com.ai.database_project.dto.SqlOptimizeResponse;
import com.ai.database_project.serivce.SqlOptimizationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SqlOptimizationController {
    private final SqlOptimizationService sqlOptimizationService;

    public SqlOptimizationController(
            SqlOptimizationService sqlOptimizationService) {
        this.sqlOptimizationService = sqlOptimizationService;
    }

    @PostMapping("/optimize")
    public SqlOptimizeResponse optimizeSql(
            @Valid @RequestBody SqlOptimizeRequest request) {

        return sqlOptimizationService.optimizeSql(request);
    }
}
