package com.example.documentnlp.dto.opennlp;

public record OpenNlpClassificationResponse(
        String category,
        double confidence,
        String allResults,
        boolean modelAvailable,
        String modelPath
) {
}
