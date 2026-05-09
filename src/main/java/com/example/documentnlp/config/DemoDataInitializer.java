package com.example.documentnlp.config;

import com.example.documentnlp.dto.DocumentCreateRequest;
import com.example.documentnlp.repository.DocumentRepository;
import com.example.documentnlp.service.DocumentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(2)
public class DemoDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataInitializer.class);

    private final boolean enabled;
    private final DocumentRepository documentRepository;
    private final DocumentService documentService;

    public DemoDataInitializer(@Value("${nlp.demo-data.enabled:true}") boolean enabled,
                               DocumentRepository documentRepository,
                               DocumentService documentService) {
        this.enabled = enabled;
        this.documentRepository = documentRepository;
        this.documentService = documentService;
    }

    @Override
    public void run(String... args) {
        if (!enabled || documentRepository.count() > 0) {
            return;
        }

        documentService.createAndProcess(new DocumentCreateRequest(
                "passport_ivan_petrenko.txt",
                "Клієнт Іван Петренко завантажив паспорт для проходження KYC перевірки 12.04.2026. Email ivan.petrenko@example.com"
        ));
        documentService.createAndProcess(new DocumentCreateRequest(
                "contract_tfl_2026.txt",
                "Client John Smith signed contract with organization The Fintech Lab for compliance process on 15.04.2026. Phone +380501112233"
        ));
        documentService.createAndProcess(new DocumentCreateRequest(
                "invoice_april_2026.txt",
                "Рахунок на суму 1200.50 UAH був сформований для клієнта. Дата оплати 20.04.2026. ІПН 1234567890"
        ));
        documentService.createAndProcess(new DocumentCreateRequest(
                "application_kyc_review.txt",
                "Клієнт Олена Шевченко подала заяву на повторну KYC перевірку 25.04.2026. Телефон 0501234567"
        ));

        log.info("Demo documents were initialized");
    }
}
