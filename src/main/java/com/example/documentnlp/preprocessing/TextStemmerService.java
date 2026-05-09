package com.example.documentnlp.preprocessing;

import java.util.List;
import java.util.Locale;
import opennlp.tools.stemmer.PorterStemmer;
import org.springframework.stereotype.Component;

@Component
public class TextStemmerService {

    private final PorterStemmer porterStemmer = new PorterStemmer();

    public List<String> stemAuto(List<String> tokens) {
        return tokens.stream()
                .map(this::stemAuto)
                .toList();
    }

    public List<String> stemPorterOnly(List<String> tokens) {
        return tokens.stream()
                .map(this::stemPorter)
                .toList();
    }

    public String stemAuto(String token) {
        if (token == null || token.isBlank()) {
            return token;
        }
        if (isLatin(token)) {
            return stemPorter(token);
        }
        if (containsCyrillic(token)) {
            return stemUkrainianLight(token);
        }
        return token;
    }

    private String stemPorter(String token) {
        return porterStemmer.stem(token.toLowerCase(Locale.ROOT)).toString();
    }

    /**
     * Lightweight educational stemmer for Ukrainian examples. It is intentionally conservative:
     * it removes only common endings and is not a replacement for a production morphological analyzer.
     */
    private String stemUkrainianLight(String token) {
        String value = token.toLowerCase(Locale.ROOT);
        if (value.length() <= 4) {
            return value;
        }

        String[] endings = {
                "ами", "ями", "ого", "ему", "ому", "ими", "ими", "ями", "ові", "еві",
                "ість", "ання", "ення", "увач", "ених", "ного", "ною", "ою", "ею",
                "ий", "ій", "а", "я", "и", "і", "у", "ю", "е", "о"
        };

        for (String ending : endings) {
            if (value.endsWith(ending) && value.length() - ending.length() >= 3) {
                return value.substring(0, value.length() - ending.length());
            }
        }
        return value;
    }

    private boolean isLatin(String token) {
        return token.chars().anyMatch(ch -> (ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z'))
                && token.chars().noneMatch(this::isCyrillic);
    }

    private boolean containsCyrillic(String token) {
        return token.chars().anyMatch(this::isCyrillic);
    }

    private boolean isCyrillic(int ch) {
        Character.UnicodeBlock block = Character.UnicodeBlock.of(ch);
        return block != null && block.toString().startsWith("CYRILLIC");
    }
}
