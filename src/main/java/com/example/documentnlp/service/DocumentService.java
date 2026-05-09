package com.example.documentnlp.service;

import com.example.documentnlp.dto.DocumentCreateRequest;
import com.example.documentnlp.dto.DocumentResponse;
import com.example.documentnlp.dto.DocumentSummaryResponse;
import com.example.documentnlp.dto.ExtractedEntityResponse;
import com.example.documentnlp.dto.NPlusOneDemoResponse;
import com.example.documentnlp.entity.DocumentEntity;
import com.example.documentnlp.entity.DocumentStatus;
import com.example.documentnlp.entity.DocumentType;
import com.example.documentnlp.entity.ExtractedEntity;
import com.example.documentnlp.exception.DocumentNotFoundException;
import com.example.documentnlp.repository.DocumentRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DocumentService {

    private static final Logger log = LoggerFactory.getLogger(DocumentService.class);

    private final DocumentRepository documentRepository;
    private final DocumentNlpService documentNlpService;

    public DocumentService(DocumentRepository documentRepository, DocumentNlpService documentNlpService) {
        this.documentRepository = documentRepository;
        this.documentNlpService = documentNlpService;
    }

    @Transactional
    public DocumentResponse createAndProcess(DocumentCreateRequest request) {
        NlpProcessingResult processingResult = documentNlpService.process(request.text());

        DocumentEntity document = new DocumentEntity();
        document.setFileName(request.fileName());
        document.setOriginalText(request.text());
        document.setDocumentType(processingResult.documentType());
        document.setStatus(DocumentStatus.PROCESSED);
        document.replaceExtractedEntities(processingResult.extractedEntities());

        DocumentEntity saved = documentRepository.save(document);
        log.info("Document was processed: id={}, type={}, entities={}",
                saved.getId(), saved.getDocumentType(), saved.getExtractedEntities().size());

        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public DocumentResponse findById(Long id) {
        DocumentEntity document = documentRepository.findByIdWithExtractedEntities(id)
                .orElseThrow(() -> new DocumentNotFoundException(id));
        return mapToResponse(document);
    }

    @Transactional(readOnly = true)
    public List<DocumentSummaryResponse> findSummaries() {
        return documentRepository.findDocumentSummaries();
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> findAllPotentialNPlusOne() {
        return documentRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> findAllOptimized() {
        return documentRepository.findAllWithExtractedEntities()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> findByType(DocumentType type) {
        return documentRepository.findByDocumentTypeWithJoinFetch(type)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DocumentSummaryResponse> searchByFileName(String fileName) {
        return documentRepository.searchSummariesByFileName(fileName);
    }

    @Transactional(readOnly = true)
    public NPlusOneDemoResponse demoNPlusOne() {
        List<DocumentResponse> documents = findAllPotentialNPlusOne();
        int entitiesCount = countEntities(documents);
        return new NPlusOneDemoResponse(
                "N_PLUS_ONE_DEMO",
                "This endpoint intentionally uses repository.findAll() and then accesses lazy extractedEntities while mapping every document. Check Hibernate SQL logs: one query loads documents and additional queries load collections.",
                documents.size(),
                entitiesCount,
                documents
        );
    }

    @Transactional(readOnly = true)
    public NPlusOneDemoResponse demoOptimizedFetch() {
        List<DocumentResponse> documents = findAllOptimized();
        int entitiesCount = countEntities(documents);
        return new NPlusOneDemoResponse(
                "OPTIMIZED_ENTITY_GRAPH",
                "This endpoint uses @EntityGraph(attributePaths = \"extractedEntities\") and loads documents with their extracted entities more efficiently.",
                documents.size(),
                entitiesCount,
                documents
        );
    }

    private int countEntities(List<DocumentResponse> documents) {
        return documents.stream()
                .mapToInt(document -> document.extractedEntities().size())
                .sum();
    }

    private DocumentResponse mapToResponse(DocumentEntity document) {
        List<ExtractedEntityResponse> extractedEntities = document.getExtractedEntities()
                .stream()
                .map(this::mapToResponse)
                .toList();

        return new DocumentResponse(
                document.getId(),
                document.getFileName(),
                document.getDocumentType(),
                document.getStatus(),
                document.getOriginalText(),
                document.getCreatedAt(),
                document.getUpdatedAt(),
                extractedEntities
        );
    }

    private ExtractedEntityResponse mapToResponse(ExtractedEntity entity) {
        return new ExtractedEntityResponse(
                entity.getId(),
                entity.getEntityType(),
                entity.getValue(),
                entity.getStartPosition(),
                entity.getEndPosition(),
                entity.getConfidence()
        );
    }
}
