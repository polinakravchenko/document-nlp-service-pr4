package com.example.documentnlp.dto.preprocessing;

import java.util.List;

public record PreprocessingComparisonResponse(
        String originalText,
        List<TokenizerComparisonItem> tokenizationMethods,
        List<TokenizerComparisonItem> stemmingMethods
) {
}
