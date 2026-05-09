package com.example.documentnlp.controller;

import com.example.documentnlp.dto.preprocessing.PreprocessRequest;
import com.example.documentnlp.dto.preprocessing.PreprocessingComparisonResponse;
import com.example.documentnlp.dto.preprocessing.PreprocessingPipelineResponse;
import com.example.documentnlp.dto.preprocessing.TextVisualizationResponse;
import com.example.documentnlp.preprocessing.TextPreprocessingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/preprocessing")
public class PreprocessingController {

    private final TextPreprocessingService preprocessingService;

    public PreprocessingController(TextPreprocessingService preprocessingService) {
        this.preprocessingService = preprocessingService;
    }

    @PostMapping("/pipeline")
    public PreprocessingPipelineResponse pipeline(@Valid @RequestBody PreprocessRequest request) {
        return preprocessingService.runPipeline(request.text());
    }

    @PostMapping("/compare")
    public PreprocessingComparisonResponse compare(@Valid @RequestBody PreprocessRequest request) {
        return preprocessingService.compareMethods(request.text());
    }

    @PostMapping("/visualize")
    public TextVisualizationResponse visualize(@Valid @RequestBody PreprocessRequest request) {
        return preprocessingService.visualize(request.text());
    }
}
