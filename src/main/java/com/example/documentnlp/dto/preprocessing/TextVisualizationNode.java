package com.example.documentnlp.dto.preprocessing;

public record TextVisualizationNode(
        int order,
        String label,
        String textPreview,
        int characterCount,
        int tokenCount
) {
}
