package com.example.documentnlp.dto.opennlp;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record OpenNlpEvaluationResponse(
        int totalSamples,
        int correctPredictions,
        int wrongPredictions,
        double accuracy,
        String evaluationCorpus,
        String modelPath,
        Map<String, Map<String, Integer>> confusionMatrix,
        List<OpenNlpEvaluationSampleResponse> samples,
        LocalDateTime evaluatedAt
) {
}
