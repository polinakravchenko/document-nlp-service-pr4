package com.example.documentnlp.dto;

import com.example.documentnlp.entity.ExtractedEntityType;

public record ExtractedEntityResponse(
        Long id,
        ExtractedEntityType entityType,
        String value,
        int startPosition,
        int endPosition,
        double confidence
) {
}
