package com.example.documentnlp.controller;

import com.example.documentnlp.dto.opennlp.OpenNlpAnalyzeRequest;
import com.example.documentnlp.dto.opennlp.OpenNlpAnalyzeResponse;
import com.example.documentnlp.dto.opennlp.OpenNlpClassificationResponse;
import com.example.documentnlp.dto.opennlp.OpenNlpEvaluationResponse;
import com.example.documentnlp.dto.opennlp.OpenNlpModelStatusResponse;
import com.example.documentnlp.dto.opennlp.OpenNlpTrainingResponse;
import com.example.documentnlp.opennlp.OpenNlpDocumentCategoryService;
import com.example.documentnlp.opennlp.OpenNlpTextAnalysisService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/opennlp")
public class OpenNlpController {

    private final OpenNlpTextAnalysisService textAnalysisService;
    private final OpenNlpDocumentCategoryService documentCategoryService;

    public OpenNlpController(OpenNlpTextAnalysisService textAnalysisService,
                             OpenNlpDocumentCategoryService documentCategoryService) {
        this.textAnalysisService = textAnalysisService;
        this.documentCategoryService = documentCategoryService;
    }

    @PostMapping("/analyze")
    public OpenNlpAnalyzeResponse analyze(@Valid @RequestBody OpenNlpAnalyzeRequest request) {
        return textAnalysisService.analyze(request.text());
    }

    @PostMapping("/tokenize")
    public List<String> tokenize(@Valid @RequestBody OpenNlpAnalyzeRequest request) {
        return textAnalysisService.tokenize(request.text());
    }

    @PostMapping("/classify")
    public OpenNlpClassificationResponse classify(@Valid @RequestBody OpenNlpAnalyzeRequest request) {
        return documentCategoryService.classify(request.text());
    }

    @PostMapping("/models/doccat/train")
    @ResponseStatus(HttpStatus.CREATED)
    public OpenNlpTrainingResponse trainDocumentCategorizer() {
        return documentCategoryService.trainAndSaveModel();
    }

    @GetMapping("/models/doccat/status")
    public OpenNlpModelStatusResponse documentCategorizerStatus() {
        return documentCategoryService.status();
    }

    @PostMapping("/models/doccat/evaluate")
    public OpenNlpEvaluationResponse evaluateDocumentCategorizer() {
        return documentCategoryService.evaluateModel();
    }
}
