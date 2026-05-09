package com.example.documentnlp.controller;

import com.example.documentnlp.dto.DocumentCreateRequest;
import com.example.documentnlp.dto.DocumentResponse;
import com.example.documentnlp.dto.DocumentSummaryResponse;
import com.example.documentnlp.dto.NPlusOneDemoResponse;
import com.example.documentnlp.entity.DocumentType;
import com.example.documentnlp.service.DocumentService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping("/process")
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentResponse createAndProcess(@Valid @RequestBody DocumentCreateRequest request) {
        return documentService.createAndProcess(request);
    }

    @GetMapping("/{id}")
    public DocumentResponse findById(@PathVariable Long id) {
        return documentService.findById(id);
    }

    @GetMapping
    public List<DocumentSummaryResponse> findSummaries() {
        return documentService.findSummaries();
    }

    @GetMapping("/n-plus-one-demo")
    public NPlusOneDemoResponse demoNPlusOne() {
        return documentService.demoNPlusOne();
    }

    @GetMapping("/optimized")
    public NPlusOneDemoResponse demoOptimizedFetch() {
        return documentService.demoOptimizedFetch();
    }

    @GetMapping("/type/{type}")
    public List<DocumentResponse> findByType(@PathVariable DocumentType type) {
        return documentService.findByType(type);
    }

    @GetMapping("/search")
    public List<DocumentSummaryResponse> searchByFileName(@RequestParam String fileName) {
        return documentService.searchByFileName(fileName);
    }
}
