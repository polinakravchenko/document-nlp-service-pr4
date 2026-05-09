package com.example.documentnlp.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.documentnlp.entity.DocumentEntity;
import com.example.documentnlp.entity.DocumentStatus;
import com.example.documentnlp.entity.DocumentType;
import com.example.documentnlp.entity.ExtractedEntity;
import com.example.documentnlp.entity.ExtractedEntityType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class DocumentRepositoryTest {

    @Autowired
    private DocumentRepository documentRepository;

    @Test
    void findAllWithExtractedEntities_shouldLoadRelatedCollection() {
        DocumentEntity document = new DocumentEntity();
        document.setFileName("passport_test.txt");
        document.setOriginalText("Клієнт Іван Петренко завантажив паспорт.");
        document.setDocumentType(DocumentType.PASSPORT);
        document.setStatus(DocumentStatus.PROCESSED);

        ExtractedEntity entity = new ExtractedEntity();
        entity.setEntityType(ExtractedEntityType.DOCUMENT_TYPE);
        entity.setValue("PASSPORT");
        entity.setStartPosition(0);
        entity.setEndPosition(8);
        entity.setConfidence(0.99);
        document.addExtractedEntity(entity);

        documentRepository.saveAndFlush(document);

        assertThat(documentRepository.findAllWithExtractedEntities())
                .hasSize(1)
                .first()
                .satisfies(saved -> assertThat(saved.getExtractedEntities()).hasSize(1));
    }
}
