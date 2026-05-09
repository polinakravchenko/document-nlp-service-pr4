package com.example.documentnlp.dto.opennlp;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OpenNlpAnalyzeRequest(
        @NotBlank(message = "text must not be blank")
        @Size(max = 20_000, message = "text must be up to 20000 characters")
        String text
) {
}
