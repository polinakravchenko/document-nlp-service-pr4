package com.example.documentnlp.service;

import com.example.documentnlp.dto.opennlp.OpenNlpClassificationResponse;
import com.example.documentnlp.entity.DocumentType;
import com.example.documentnlp.opennlp.OpenNlpDocumentCategoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Service
@Primary
public class OpenNlpDocumentNlpService implements DocumentNlpService {

    private static final Logger log = LoggerFactory.getLogger(OpenNlpDocumentNlpService.class);

    private final OpenNlpDocumentCategoryService documentCategoryService;
    private final RuleBasedDocumentNlpService fallbackService;

    public OpenNlpDocumentNlpService(OpenNlpDocumentCategoryService documentCategoryService,
                                     RuleBasedDocumentNlpService fallbackService) {
        this.documentCategoryService = documentCategoryService;
        this.fallbackService = fallbackService;
    }

    @Override
    public NlpProcessingResult process(String text) {
        NlpProcessingResult fallbackResult = fallbackService.process(text);
        OpenNlpClassificationResponse classification = documentCategoryService.classify(text);

        if (!classification.modelAvailable()) {
            log.debug("OpenNLP DocCat model is not available. Rule-based classification result will be used.");
            return fallbackResult;
        }

        DocumentType documentType = toDocumentType(classification.category(), fallbackResult.documentType());
        return new NlpProcessingResult(documentType, fallbackResult.extractedEntities());
    }

    private DocumentType toDocumentType(String category, DocumentType fallback) {
        if (category == null || category.isBlank()) {
            return fallback;
        }
        try {
            return DocumentType.valueOf(category.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            log.warn("OpenNLP DocCat returned unknown category '{}'. Fallback type {} will be used.", category, fallback);
            return fallback;
        }
    }
}
