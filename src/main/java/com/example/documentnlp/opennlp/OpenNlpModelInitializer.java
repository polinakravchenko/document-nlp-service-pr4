package com.example.documentnlp.opennlp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class OpenNlpModelInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(OpenNlpModelInitializer.class);

    private final OpenNlpProperties properties;
    private final OpenNlpDocumentCategoryService documentCategoryService;

    public OpenNlpModelInitializer(OpenNlpProperties properties,
                                   OpenNlpDocumentCategoryService documentCategoryService) {
        this.properties = properties;
        this.documentCategoryService = documentCategoryService;
    }

    @Override
    public void run(String... args) {
        if (!properties.isEnabled() || !properties.getDoccat().isAutoTrainOnStartup()) {
            return;
        }

        if (documentCategoryService.modelExists()) {
            log.info("OpenNLP DocCat model already exists at {}", documentCategoryService.status().modelPath());
            return;
        }

        documentCategoryService.trainAndSaveModel();
    }
}
