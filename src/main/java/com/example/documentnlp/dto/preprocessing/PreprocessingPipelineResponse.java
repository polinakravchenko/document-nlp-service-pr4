package com.example.documentnlp.dto.preprocessing;

import com.example.documentnlp.dto.opennlp.OpenNlpClassificationResponse;
import java.util.List;

public record PreprocessingPipelineResponse(
        String originalText,
        String normalizedText,
        List<String> originalTokens,
        List<String> normalizedTokens,
        List<String> stemmedTokens,
        List<PreprocessingStepResponse> steps,
        OpenNlpClassificationResponse classification
) {
}
