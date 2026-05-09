package com.example.documentnlp.dto.preprocessing;

import java.util.List;

public record PreprocessingStepResponse(
        int order,
        String stage,
        String description,
        String text,
        List<String> tokens,
        int characterCount,
        int tokenCount,
        int uniqueTokenCount
) {
}
