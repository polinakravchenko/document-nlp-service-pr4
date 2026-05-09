package com.example.documentnlp.dto.opennlp;

import java.util.List;

public record OpenNlpAnalyzeResponse(
        String originalText,
        List<String> sentences,
        List<String> tokens,
        List<ParsedSentenceResponse> parsedSentences,
        OpenNlpClassificationResponse classification
) {
}
