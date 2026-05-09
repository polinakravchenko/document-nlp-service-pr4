package com.example.documentnlp.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "nlp.demo-data.enabled=false")
class DocumentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createAndProcess_shouldReturnProcessedDocument() throws Exception {
        String body = """
                {
                  "fileName": "passport_test.txt",
                  "text": "Клієнт Іван Петренко завантажив паспорт для KYC перевірки 12.04.2026."
                }
                """;

        mockMvc.perform(post("/api/documents/process")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.documentType").value("PASSPORT"))
                .andExpect(jsonPath("$.status").value("PROCESSED"))
                .andExpect(jsonPath("$.extractedEntities", hasSize(4)));
    }

    @Test
    void createAndProcess_shouldValidateRequest() throws Exception {
        String body = """
                {
                  "fileName": "",
                  "text": ""
                }
                """;

        mockMvc.perform(post("/api/documents/process")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.fileName").exists())
                .andExpect(jsonPath("$.fieldErrors.text").exists());
    }

    @Test
    void findMissingDocument_shouldReturnNotFound() throws Exception {
        mockMvc.perform(get("/api/documents/999999"))
                .andExpect(status().isNotFound());
    }
}
