package com.ai.database_project.controller;

import com.ai.database_project.dto.IndexRecommendationRequest;
import com.ai.database_project.serivce.IndexRecommendationService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/indexRecommendation")
public class IndexRecommendationController {
    private final IndexRecommendationService indexRecommendationService;

    public IndexRecommendationController(IndexRecommendationService indexRecommendationService) {
        this.indexRecommendationService = indexRecommendationService;
    }
    @PostMapping
    public String recommendIndex(@Valid @RequestBody IndexRecommendationRequest request){
        return indexRecommendationService.recommendIndexes(request);
    }
}
