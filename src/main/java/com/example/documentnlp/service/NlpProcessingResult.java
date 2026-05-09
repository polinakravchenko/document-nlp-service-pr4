package com.example.documentnlp.service;

import com.example.documentnlp.entity.DocumentType;
import com.example.documentnlp.entity.ExtractedEntity;
import java.util.List;

public record NlpProcessingResult(
        DocumentType documentType,
        List<ExtractedEntity> extractedEntities
) {
}
