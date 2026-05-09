package com.example.documentnlp.service;

import com.example.documentnlp.entity.DocumentType;
import com.example.documentnlp.entity.ExtractedEntity;
import com.example.documentnlp.entity.ExtractedEntityType;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

@Service
public class RuleBasedDocumentNlpService implements DocumentNlpService {

    private static final Pattern DATE_PATTERN = Pattern.compile("\\b(\\d{2}[./-]\\d{2}[./-]\\d{4})\\b");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\\b");
    private static final Pattern PHONE_PATTERN = Pattern.compile("(?:\\+?380|0)\\d{9}\\b");
    private static final Pattern TAX_ID_PATTERN = Pattern.compile("\\b\\d{10}\\b");
    private static final Pattern MONEY_PATTERN = Pattern.compile("\\b\\d+(?:[.,]\\d{1,2})?\\s?(?:UAH|грн|USD|EUR)\\b", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern UKRAINIAN_PERSON_AFTER_CLIENT_PATTERN = Pattern.compile(
            "(?:Клієнт|Client)\\s+([А-ЯІЇЄҐA-Z][а-яіїєґa-z'’`-]+\\s+[А-ЯІЇЄҐA-Z][а-яіїєґa-z'’`-]+)",
            Pattern.UNICODE_CASE
    );

    @Override
    public NlpProcessingResult process(String text) {
        DocumentType documentType = classifyDocument(text);
        List<ExtractedEntity> entities = new ArrayList<>();

        findKeywordEntity(text, documentType).ifPresent(entities::add);
        extractPattern(text, DATE_PATTERN, ExtractedEntityType.DATE, 0.94, entities);
        extractPattern(text, EMAIL_PATTERN, ExtractedEntityType.EMAIL, 0.98, entities);
        extractPattern(text, PHONE_PATTERN, ExtractedEntityType.PHONE, 0.96, entities);
        extractPattern(text, TAX_ID_PATTERN, ExtractedEntityType.TAX_ID, 0.90, entities);
        extractPattern(text, MONEY_PATTERN, ExtractedEntityType.MONEY, 0.88, entities);
        extractPerson(text, entities);
        extractBusinessProcess(text, entities);

        return new NlpProcessingResult(documentType, entities);
    }

    private DocumentType classifyDocument(String text) {
        String normalized = normalize(text);

        if (containsAny(normalized, "паспорт", "passport", "id card", "id-card")) {
            return DocumentType.PASSPORT;
        }
        if (containsAny(normalized, "договір", "контракт", "contract", "agreement")) {
            return DocumentType.CONTRACT;
        }
        if (containsAny(normalized, "рахунок", "invoice", "інвойс", "bill")) {
            return DocumentType.INVOICE;
        }
        if (containsAny(normalized, "довідка", "certificate", "statement")) {
            return DocumentType.CERTIFICATE;
        }
        if (containsAny(normalized, "заява", "application")) {
            return DocumentType.APPLICATION;
        }
        return DocumentType.UNKNOWN;
    }

    private Optional<ExtractedEntity> findKeywordEntity(String text, DocumentType documentType) {
        if (documentType == DocumentType.UNKNOWN) {
            return Optional.empty();
        }

        String keyword = switch (documentType) {
            case PASSPORT -> firstExistingKeyword(text, "паспорт", "passport", "ID card", "id-card");
            case CONTRACT -> firstExistingKeyword(text, "договір", "контракт", "contract", "agreement");
            case INVOICE -> firstExistingKeyword(text, "рахунок", "invoice", "інвойс", "bill");
            case CERTIFICATE -> firstExistingKeyword(text, "довідка", "certificate", "statement");
            case APPLICATION -> firstExistingKeyword(text, "заява", "application");
            case UNKNOWN -> null;
        };

        if (keyword == null) {
            return Optional.empty();
        }

        int start = normalize(text).indexOf(keyword.toLowerCase(Locale.ROOT));
        int end = start >= 0 ? start + keyword.length() : 0;
        return Optional.of(entity(ExtractedEntityType.DOCUMENT_TYPE, documentType.name(), start, end, 0.99));
    }

    private String firstExistingKeyword(String text, String... keywords) {
        String normalized = normalize(text);
        for (String keyword : keywords) {
            if (normalized.contains(keyword.toLowerCase(Locale.ROOT))) {
                return keyword;
            }
        }
        return null;
    }

    private void extractPattern(String text,
                                Pattern pattern,
                                ExtractedEntityType entityType,
                                double confidence,
                                List<ExtractedEntity> target) {
        Matcher matcher = pattern.matcher(text);
        Set<String> uniqueValues = new LinkedHashSet<>();
        while (matcher.find()) {
            String value = matcher.group();
            if (uniqueValues.add(value)) {
                target.add(entity(entityType, value, matcher.start(), matcher.end(), confidence));
            }
        }
    }

    private void extractPerson(String text, List<ExtractedEntity> target) {
        Matcher matcher = UKRAINIAN_PERSON_AFTER_CLIENT_PATTERN.matcher(text);
        if (matcher.find()) {
            String value = matcher.group(1);
            target.add(entity(ExtractedEntityType.PERSON, value, matcher.start(1), matcher.end(1), 0.86));
        }
    }

    private void extractBusinessProcess(String text, List<ExtractedEntity> target) {
        String normalized = normalize(text);
        if (normalized.contains("kyc")) {
            int start = normalized.indexOf("kyc");
            target.add(entity(ExtractedEntityType.PROCESS, "KYC", start, start + 3, 0.99));
        }
        if (normalized.contains("compliance")) {
            int start = normalized.indexOf("compliance");
            target.add(entity(ExtractedEntityType.PROCESS, "COMPLIANCE", start, start + "compliance".length(), 0.94));
        }
    }

    private ExtractedEntity entity(ExtractedEntityType type, String value, int start, int end, double confidence) {
        ExtractedEntity extractedEntity = new ExtractedEntity();
        extractedEntity.setEntityType(type);
        extractedEntity.setValue(value);
        extractedEntity.setStartPosition(Math.max(start, 0));
        extractedEntity.setEndPosition(Math.max(end, 0));
        extractedEntity.setConfidence(confidence);
        return extractedEntity;
    }

    private boolean containsAny(String normalizedText, String... values) {
        for (String value : values) {
            if (normalizedText.contains(value.toLowerCase(Locale.ROOT))) {
                return true;
            }
        }
        return false;
    }

    private String normalize(String text) {
        return text.toLowerCase(Locale.ROOT).trim();
    }
}
