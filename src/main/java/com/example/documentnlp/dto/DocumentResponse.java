package com.example.documentnlp.dto;

import com.example.documentnlp.entity.DocumentStatus;
import com.example.documentnlp.entity.DocumentType;
import java.time.LocalDateTime;
import java.util.List;

public record DocumentResponse(
        Long id,
        String fileName,
        DocumentType documentType,
        DocumentStatus status,
        String originalText,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<ExtractedEntityResponse> extractedEntities
) {
}
