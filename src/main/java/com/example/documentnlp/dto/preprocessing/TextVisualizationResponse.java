package com.example.documentnlp.dto.preprocessing;

import java.util.List;

public record TextVisualizationResponse(
        String originalText,
        String flow,
        List<TextVisualizationNode> nodes,
        List<TextVisualizationEdge> edges
) {
}
