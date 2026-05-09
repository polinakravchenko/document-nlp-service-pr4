package com.example.documentnlp.dto.opennlp;

import java.time.LocalDateTime;

public record OpenNlpTrainingResponse(
        String status,
        String modelPath,
        String trainingCorpus,
        String language,
        LocalDateTime trainedAt
) {
}
