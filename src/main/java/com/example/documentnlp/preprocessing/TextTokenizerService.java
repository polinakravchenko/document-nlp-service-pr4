package com.example.documentnlp.preprocessing;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import opennlp.tools.tokenize.SimpleTokenizer;
import opennlp.tools.tokenize.WhitespaceTokenizer;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class TextTokenizerService {

    private static final Pattern WORD_PATTERN = Pattern.compile("[\\p{L}\\p{N}@._-]+");

    public List<String> simpleTokenizer(String text) {
        if (!StringUtils.hasText(text)) {
            return List.of();
        }
        return Arrays.asList(SimpleTokenizer.INSTANCE.tokenize(text));
    }

    public List<String> whitespaceTokenizer(String text) {
        if (!StringUtils.hasText(text)) {
            return List.of();
        }
        return Arrays.asList(WhitespaceTokenizer.INSTANCE.tokenize(text));
    }

    public List<String> regexWordTokenizer(String text) {
        if (!StringUtils.hasText(text)) {
            return List.of();
        }
        return WORD_PATTERN.matcher(text)
                .results()
                .map(match -> match.group().trim())
                .filter(StringUtils::hasText)
                .toList();
    }
}
