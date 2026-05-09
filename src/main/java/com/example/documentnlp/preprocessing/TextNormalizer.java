package com.example.documentnlp.preprocessing;

import java.text.Normalizer;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class TextNormalizer {

    public String normalizeWhitespace(String text) {
        return safe(text).replaceAll("\\s+", " ").trim();
    }

    public String lowercase(String text) {
        return normalizeWhitespace(text).toLowerCase(Locale.ROOT);
    }

    public String removePunctuation(String text) {
        return lowercase(text)
                .replaceAll("[^\\p{L}\\p{N}\\s@._-]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    public String fullNormalize(String text) {
        String value = Normalizer.normalize(safe(text), Normalizer.Form.NFKC);
        value = value.replace('\u00A0', ' ');
        value = value.replace('’', '\'').replace('`', '\'');
        value = value.replace('–', '-').replace('—', '-');
        value = value.toLowerCase(Locale.ROOT);
        value = value.replaceAll("[^\\p{L}\\p{N}\\s@._-]", " ");
        return value.replaceAll("\\s+", " ").trim();
    }

    private String safe(String text) {
        return text == null ? "" : text;
    }
}
