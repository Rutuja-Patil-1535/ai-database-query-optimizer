package com.ai.database_project.controller;

import com.ai.database_project.dto.SqlExplainRequest;
import com.ai.database_project.dto.SqlExplainResponse;
import com.ai.database_project.serivce.SqlExplainService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sqlExplain")
public class SqlExplainController {
    public final SqlExplainService service;

    public SqlExplainController(SqlExplainService service) {
        this.service = service;
    }
    @PostMapping("/explain")
    public SqlExplainResponse explainSql(@Valid @RequestBody SqlExplainRequest request){
        return service.explainSql(request);
    }
}
