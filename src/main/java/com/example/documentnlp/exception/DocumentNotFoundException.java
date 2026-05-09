package com.example.documentnlp.exception;

public class DocumentNotFoundException extends RuntimeException {

    public DocumentNotFoundException(Long id) {
        super("Document was not found by id: " + id);
    }
}
