package com.example.documentnlp.dto.preprocessing;

public record TextVisualizationEdge(
        String from,
        String to,
        String operation,
        int characterDelta,
        int tokenDelta
) {
}
