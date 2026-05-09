package com.example.documentnlp.dto;

import com.example.documentnlp.entity.DocumentStatus;
import com.example.documentnlp.entity.DocumentType;
import java.time.LocalDateTime;

public record DocumentSummaryResponse(
        Long id,
        String fileName,
        DocumentType documentType,
        DocumentStatus status,
        LocalDateTime createdAt,
        long extractedEntityCount
) {
}
