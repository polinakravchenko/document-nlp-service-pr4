package com.example.documentnlp.dto;

import java.util.List;

public record NPlusOneDemoResponse(
        String mode,
        String explanation,
        int documentsCount,
        int extractedEntitiesCount,
        List<DocumentResponse> documents
) {
}
