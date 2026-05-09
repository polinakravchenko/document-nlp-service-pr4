package com.example.documentnlp.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.documentnlp.entity.DocumentType;
import com.example.documentnlp.entity.ExtractedEntityType;
import org.junit.jupiter.api.Test;

class RuleBasedDocumentNlpServiceTest {

    private final RuleBasedDocumentNlpService service = new RuleBasedDocumentNlpService();

    @Test
    void process_shouldClassifyPassportAndExtractEntities() {
        NlpProcessingResult result = service.process(
                "Клієнт Іван Петренко завантажив паспорт для KYC перевірки 12.04.2026. Email ivan@example.com"
        );

        assertThat(result.documentType()).isEqualTo(DocumentType.PASSPORT);
        assertThat(result.extractedEntities())
                .extracting("entityType")
                .contains(
                        ExtractedEntityType.DOCUMENT_TYPE,
                        ExtractedEntityType.PERSON,
                        ExtractedEntityType.PROCESS,
                        ExtractedEntityType.DATE,
                        ExtractedEntityType.EMAIL
                );
    }
}
