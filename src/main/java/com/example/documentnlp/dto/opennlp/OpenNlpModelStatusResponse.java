package com.example.documentnlp.dto.opennlp;

public record OpenNlpModelStatusResponse(
        boolean modelExists,
        String modelPath,
        String trainingCorpus,
        String evaluationCorpus,
        boolean autoTrainOnStartup,
        String language
) {
}
