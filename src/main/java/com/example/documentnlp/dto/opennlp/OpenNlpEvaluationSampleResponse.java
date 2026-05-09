package com.example.documentnlp.dto.opennlp;

public record OpenNlpEvaluationSampleResponse(
        String expectedCategory,
        String predictedCategory,
        double confidence,
        boolean correct,
        String text
) {
}
