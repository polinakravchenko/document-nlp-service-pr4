package com.example.documentnlp.preprocessing;

import com.example.documentnlp.dto.opennlp.OpenNlpClassificationResponse;
import com.example.documentnlp.dto.preprocessing.PreprocessingComparisonResponse;
import com.example.documentnlp.dto.preprocessing.PreprocessingPipelineResponse;
import com.example.documentnlp.dto.preprocessing.PreprocessingStepResponse;
import com.example.documentnlp.dto.preprocessing.TextVisualizationEdge;
import com.example.documentnlp.dto.preprocessing.TextVisualizationNode;
import com.example.documentnlp.dto.preprocessing.TextVisualizationResponse;
import com.example.documentnlp.dto.preprocessing.TokenizerComparisonItem;
import com.example.documentnlp.opennlp.OpenNlpDocumentCategoryService;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class TextPreprocessingService {

    private final TextNormalizer normalizer;
    private final TextTokenizerService tokenizerService;
    private final TextStemmerService stemmerService;
    private final OpenNlpDocumentCategoryService documentCategoryService;

    public TextPreprocessingService(TextNormalizer normalizer,
                                    TextTokenizerService tokenizerService,
                                    TextStemmerService stemmerService,
                                    OpenNlpDocumentCategoryService documentCategoryService) {
        this.normalizer = normalizer;
        this.tokenizerService = tokenizerService;
        this.stemmerService = stemmerService;
        this.documentCategoryService = documentCategoryService;
    }

    public PreprocessingPipelineResponse runPipeline(String text) {
        String original = text == null ? "" : text;
        String whitespaceNormalized = normalizer.normalizeWhitespace(original);
        String lowercased = normalizer.lowercase(original);
        String normalized = normalizer.fullNormalize(original);

        List<String> originalTokens = tokenizerService.simpleTokenizer(original);
        List<String> normalizedTokens = tokenizerService.regexWordTokenizer(normalized);
        List<String> stemmedTokens = stemmerService.stemAuto(normalizedTokens);
        OpenNlpClassificationResponse classification = documentCategoryService.classifyTokens(stemmedTokens, normalized);

        List<PreprocessingStepResponse> steps = new ArrayList<>();
        steps.add(toStep(1, "ORIGINAL", "Початковий текст без змін.", original, originalTokens));
        steps.add(toStep(2, "WHITESPACE_NORMALIZATION", "Заміна повторних пробілів і переносів одним пробілом.", whitespaceNormalized,
                tokenizerService.simpleTokenizer(whitespaceNormalized)));
        steps.add(toStep(3, "LOWERCASE", "Переведення тексту до нижнього регістру.", lowercased,
                tokenizerService.simpleTokenizer(lowercased)));
        steps.add(toStep(4, "FULL_NORMALIZATION", "Нормалізація Unicode, нижній регістр, очищення пунктуації та службових символів.", normalized,
                normalizedTokens));
        steps.add(toStep(5, "STEMMING", "Зведення токенів до умовної основи: PorterStemmer для латиниці та lightweight-стемінг для кирилиці.",
                String.join(" ", stemmedTokens), stemmedTokens));

        return new PreprocessingPipelineResponse(
                original,
                normalized,
                originalTokens,
                normalizedTokens,
                stemmedTokens,
                steps,
                classification
        );
    }

    public PreprocessingComparisonResponse compareMethods(String text) {
        String original = text == null ? "" : text;
        String normalized = normalizer.fullNormalize(original);

        List<TokenizerComparisonItem> tokenizers = List.of(
                toComparison("OpenNLP SimpleTokenizer", "Розділяє текст на токени з урахуванням пунктуації.", tokenizerService.simpleTokenizer(original)),
                toComparison("OpenNLP WhitespaceTokenizer", "Розділяє текст лише за пробільними символами.", tokenizerService.whitespaceTokenizer(original)),
                toComparison("Regex word tokenizer", "Виділяє лише слова, числа, email-подібні та технічні токени.", tokenizerService.regexWordTokenizer(normalized))
        );

        List<String> normalizedTokens = tokenizerService.regexWordTokenizer(normalized);
        List<TokenizerComparisonItem> stemming = List.of(
                toComparison("Without stemming", "Нормалізовані токени без стемінгу.", normalizedTokens),
                toComparison("PorterStemmer only", "Англомовний PorterStemmer; кириличні токени майже не змінюються.", stemmerService.stemPorterOnly(normalizedTokens)),
                toComparison("Auto stemmer", "PorterStemmer для латиниці та lightweight-стемінг для українських прикладів.", stemmerService.stemAuto(normalizedTokens))
        );

        return new PreprocessingComparisonResponse(original, tokenizers, stemming);
    }

    public TextVisualizationResponse visualize(String text) {
        PreprocessingPipelineResponse pipeline = runPipeline(text);
        List<TextVisualizationNode> nodes = pipeline.steps().stream()
                .map(step -> new TextVisualizationNode(
                        step.order(),
                        step.stage(),
                        preview(step.text()),
                        step.characterCount(),
                        step.tokenCount()
                ))
                .toList();

        List<TextVisualizationEdge> edges = new ArrayList<>();
        for (int i = 0; i < pipeline.steps().size() - 1; i++) {
            PreprocessingStepResponse current = pipeline.steps().get(i);
            PreprocessingStepResponse next = pipeline.steps().get(i + 1);
            edges.add(new TextVisualizationEdge(
                    current.stage(),
                    next.stage(),
                    current.stage() + " -> " + next.stage(),
                    next.characterCount() - current.characterCount(),
                    next.tokenCount() - current.tokenCount()
            ));
        }

        String flow = String.join(" -> ", pipeline.steps().stream()
                .map(PreprocessingStepResponse::stage)
                .toList());

        return new TextVisualizationResponse(pipeline.originalText(), flow, nodes, edges);
    }

    private PreprocessingStepResponse toStep(int order, String stage, String description, String text, List<String> tokens) {
        return new PreprocessingStepResponse(
                order,
                stage,
                description,
                text,
                tokens,
                text == null ? 0 : text.length(),
                tokens.size(),
                uniqueCount(tokens)
        );
    }

    private TokenizerComparisonItem toComparison(String method, String description, List<String> tokens) {
        return new TokenizerComparisonItem(method, description, tokens, tokens.size(), uniqueCount(tokens));
    }

    private int uniqueCount(List<String> tokens) {
        Set<String> unique = new LinkedHashSet<>(tokens);
        return unique.size();
    }

    private String preview(String text) {
        if (text == null) {
            return "";
        }
        return text.length() <= 160 ? text : text.substring(0, 157) + "...";
    }
}
