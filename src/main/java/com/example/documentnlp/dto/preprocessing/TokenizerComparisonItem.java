package com.example.documentnlp.dto.preprocessing;

import java.util.List;

public record TokenizerComparisonItem(
        String method,
        String description,
        List<String> tokens,
        int tokenCount,
        int uniqueTokenCount
) {
}
