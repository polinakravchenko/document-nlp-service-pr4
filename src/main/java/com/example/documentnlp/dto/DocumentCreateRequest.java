package com.example.documentnlp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DocumentCreateRequest(
        @NotBlank(message = "fileName must not be blank")
        @Size(max = 255, message = "fileName must be up to 255 characters")
        String fileName,

        @NotBlank(message = "text must not be blank")
        @Size(max = 20_000, message = "text must be up to 20000 characters")
        String text
) {
}
