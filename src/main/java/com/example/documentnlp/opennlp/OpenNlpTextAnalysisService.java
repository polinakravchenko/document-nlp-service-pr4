package com.example.documentnlp.opennlp;

import com.example.documentnlp.dto.opennlp.OpenNlpAnalyzeResponse;
import com.example.documentnlp.dto.opennlp.OpenNlpClassificationResponse;
import com.example.documentnlp.dto.opennlp.ParsedSentenceResponse;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import opennlp.tools.cmdline.parser.ParserTool;
import opennlp.tools.parser.Parse;
import opennlp.tools.parser.Parser;
import opennlp.tools.parser.ParserFactory;
import opennlp.tools.parser.ParserModel;
import opennlp.tools.tokenize.SimpleTokenizer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class OpenNlpTextAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(OpenNlpTextAnalysisService.class);

    private final OpenNlpProperties properties;
    private final OpenNlpDocumentCategoryService documentCategoryService;
    private final ResourceLoader resourceLoader;
    private volatile Parser cachedParser;
    private volatile boolean parserModelChecked;

    public OpenNlpTextAnalysisService(OpenNlpProperties properties,
                                      OpenNlpDocumentCategoryService documentCategoryService,
                                      ResourceLoader resourceLoader) {
        this.properties = properties;
        this.documentCategoryService = documentCategoryService;
        this.resourceLoader = resourceLoader;
    }

    public OpenNlpAnalyzeResponse analyze(String text) {
        List<String> sentences = detectSentences(text);
        List<String> tokens = Arrays.asList(SimpleTokenizer.INSTANCE.tokenize(text));
        List<ParsedSentenceResponse> parsedSentences = sentences.stream()
                .map(this::parseSentence)
                .toList();
        OpenNlpClassificationResponse classification = documentCategoryService.classify(text);

        return new OpenNlpAnalyzeResponse(text, sentences, tokens, parsedSentences, classification);
    }

    public List<String> tokenize(String text) {
        return Arrays.asList(SimpleTokenizer.INSTANCE.tokenize(text));
    }

    private ParsedSentenceResponse parseSentence(String sentence) {
        Parser parser = loadParserIfAvailable();
        List<String> sentenceTokens = Arrays.asList(SimpleTokenizer.INSTANCE.tokenize(sentence));

        if (parser == null) {
            return new ParsedSentenceResponse(
                    sentence,
                    sentenceTokens,
                    "LIGHTWEIGHT_TOKEN_PARSE",
                    buildLightweightParseTree(sentenceTokens)
            );
        }

        Parse[] parses = ParserTool.parseLine(sentence, parser, 1);
        String parseTree = parses.length == 0 ? buildLightweightParseTree(sentenceTokens) : parses[0].toString();
        return new ParsedSentenceResponse(sentence, sentenceTokens, "OPENNLP_PARSER_MODEL", parseTree);
    }

    private Parser loadParserIfAvailable() {
        if (parserModelChecked && cachedParser == null) {
            return null;
        }
        if (cachedParser != null) {
            return cachedParser;
        }

        synchronized (this) {
            if (cachedParser != null) {
                return cachedParser;
            }
            if (parserModelChecked) {
                return null;
            }

            Resource parserModelResource = resourceLoader.getResource(properties.getParser().getParserModel());
            if (!parserModelResource.exists()) {
                parserModelChecked = true;
                log.info("OpenNLP parser model was not found at {}. Lightweight token parse will be used.",
                        properties.getParser().getParserModel());
                return null;
            }

            try (InputStream modelIn = parserModelResource.getInputStream()) {
                ParserModel parserModel = new ParserModel(modelIn);
                cachedParser = ParserFactory.create(parserModel);
                parserModelChecked = true;
                return cachedParser;
            } catch (IOException e) {
                parserModelChecked = true;
                throw new IllegalStateException("Failed to load OpenNLP parser model", e);
            }
        }
    }

    private List<String> detectSentences(String text) {
        String normalized = text == null ? "" : text.trim();
        if (!StringUtils.hasText(normalized)) {
            return List.of();
        }

        String[] chunks = normalized.split("(?<=[.!?])\\s+");
        List<String> sentences = new ArrayList<>();
        for (String chunk : chunks) {
            if (StringUtils.hasText(chunk)) {
                sentences.add(chunk.trim());
            }
        }
        return sentences;
    }

    private String buildLightweightParseTree(List<String> tokens) {
        StringBuilder builder = new StringBuilder("(ROOT (S");
        for (String token : tokens) {
            builder.append(" (TOKEN ").append(escapeParseToken(token)).append(')');
        }
        builder.append("))");
        return builder.toString();
    }

    private String escapeParseToken(String token) {
        return token.replace("(", "-LRB-").replace(")", "-RRB-");
    }
}
