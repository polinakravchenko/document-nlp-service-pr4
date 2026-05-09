package com.example.documentnlp.dto.opennlp;

import java.util.List;

public record ParsedSentenceResponse(
        String sentence,
        List<String> tokens,
        String parserMode,
        String parseTree
) {
}
