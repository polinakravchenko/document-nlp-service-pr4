package com.example.documentnlp.opennlp;

import com.example.documentnlp.dto.opennlp.OpenNlpClassificationResponse;
import com.example.documentnlp.dto.opennlp.OpenNlpEvaluationResponse;
import com.example.documentnlp.dto.opennlp.OpenNlpEvaluationSampleResponse;
import com.example.documentnlp.dto.opennlp.OpenNlpModelStatusResponse;
import com.example.documentnlp.dto.opennlp.OpenNlpTrainingResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import opennlp.tools.doccat.DoccatFactory;
import opennlp.tools.doccat.DoccatModel;
import opennlp.tools.doccat.DocumentCategorizerME;
import opennlp.tools.doccat.DocumentSample;
import opennlp.tools.doccat.DocumentSampleStream;
import opennlp.tools.tokenize.SimpleTokenizer;
import opennlp.tools.util.InputStreamFactory;
import opennlp.tools.util.ObjectStream;
import opennlp.tools.util.PlainTextByLineStream;
import opennlp.tools.util.TrainingParameters;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

@Service
public class OpenNlpDocumentCategoryService {

    private static final Logger log = LoggerFactory.getLogger(OpenNlpDocumentCategoryService.class);

    private final OpenNlpProperties properties;
    private final ResourceLoader resourceLoader;
    private volatile DoccatModel cachedModel;

    public OpenNlpDocumentCategoryService(OpenNlpProperties properties, ResourceLoader resourceLoader) {
        this.properties = properties;
        this.resourceLoader = resourceLoader;
    }

    public boolean modelExists() {
        return Files.exists(modelPath());
    }

    public OpenNlpModelStatusResponse status() {
        return new OpenNlpModelStatusResponse(
                modelExists(),
                modelPath().toAbsolutePath().toString(),
                properties.getDoccat().getTrainingCorpus(),
                properties.getDoccat().getEvaluationCorpus(),
                properties.getDoccat().isAutoTrainOnStartup(),
                properties.getDoccat().getLanguage()
        );
    }

    public synchronized OpenNlpTrainingResponse trainAndSaveModel() {
        Resource trainingCorpus = resourceLoader.getResource(properties.getDoccat().getTrainingCorpus());
        Path targetModel = modelPath();

        try {
            Files.createDirectories(targetModel.getParent());

            InputStreamFactory inputStreamFactory = trainingCorpus::getInputStream;
            try (ObjectStream<String> lineStream = new PlainTextByLineStream(inputStreamFactory, StandardCharsets.UTF_8);
                 ObjectStream<DocumentSample> sampleStream = new DocumentSampleStream(lineStream);
                 OutputStream modelOut = Files.newOutputStream(targetModel)) {

                TrainingParameters trainingParameters = TrainingParameters.defaultParams();
                trainingParameters.put(TrainingParameters.ITERATIONS_PARAM, "100");
                trainingParameters.put(TrainingParameters.CUTOFF_PARAM, "1");

                DoccatModel model = DocumentCategorizerME.train(
                        properties.getDoccat().getLanguage(),
                        sampleStream,
                        trainingParameters,
                        new DoccatFactory()
                );

                model.serialize(modelOut);
                cachedModel = model;
            }

            log.info("OpenNLP DocCat model was trained and saved to {}", targetModel.toAbsolutePath());
            return new OpenNlpTrainingResponse(
                    "TRAINED",
                    targetModel.toAbsolutePath().toString(),
                    properties.getDoccat().getTrainingCorpus(),
                    properties.getDoccat().getLanguage(),
                    LocalDateTime.now()
            );
        } catch (IOException e) {
            throw new IllegalStateException("Failed to train OpenNLP document categorizer model", e);
        }
    }

    public OpenNlpClassificationResponse classify(String text) {
        String[] tokens = SimpleTokenizer.INSTANCE.tokenize(text == null ? "" : text);
        return classifyTokens(Arrays.asList(tokens), text);
    }

    public OpenNlpClassificationResponse classifyTokens(List<String> tokens, String originalText) {
        if (!properties.isEnabled() || !modelExists()) {
            return new OpenNlpClassificationResponse(
                    "UNKNOWN",
                    0.0,
                    "OpenNLP document categorizer model is not available",
                    false,
                    modelPath().toAbsolutePath().toString()
            );
        }

        try {
            DoccatModel model = loadModel();
            DocumentCategorizerME categorizer = new DocumentCategorizerME(model);
            String[] preparedTokens = tokens == null ? new String[0] : tokens.toArray(String[]::new);
            double[] outcomes = categorizer.categorize(preparedTokens);
            String category = categorizer.getBestCategory(outcomes);

            return new OpenNlpClassificationResponse(
                    category,
                    max(outcomes),
                    categorizer.getAllResults(outcomes),
                    true,
                    modelPath().toAbsolutePath().toString()
            );
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load OpenNLP document categorizer model", e);
        }
    }

    public OpenNlpEvaluationResponse evaluateModel() {
        if (!modelExists()) {
            trainAndSaveModel();
        }

        Resource evaluationCorpus = resourceLoader.getResource(properties.getDoccat().getEvaluationCorpus());
        List<OpenNlpEvaluationSampleResponse> evaluatedSamples = new ArrayList<>();
        Map<String, Map<String, Integer>> confusionMatrix = new LinkedHashMap<>();
        int total = 0;
        int correct = 0;

        try {
            DocumentCategorizerME categorizer = new DocumentCategorizerME(loadModel());
            InputStreamFactory inputStreamFactory = evaluationCorpus::getInputStream;

            try (ObjectStream<String> lineStream = new PlainTextByLineStream(inputStreamFactory, StandardCharsets.UTF_8);
                 ObjectStream<DocumentSample> sampleStream = new DocumentSampleStream(lineStream)) {

                DocumentSample sample;
                while ((sample = sampleStream.read()) != null) {
                    total++;
                    String expectedCategory = sample.getCategory();
                    String[] sampleTokens = sample.getText();
                    double[] outcomes = categorizer.categorize(sampleTokens);
                    String predictedCategory = categorizer.getBestCategory(outcomes);
                    double confidence = max(outcomes);
                    boolean isCorrect = expectedCategory.equals(predictedCategory);
                    if (isCorrect) {
                        correct++;
                    }

                    confusionMatrix
                            .computeIfAbsent(expectedCategory, ignored -> new LinkedHashMap<>())
                            .merge(predictedCategory, 1, Integer::sum);

                    evaluatedSamples.add(new OpenNlpEvaluationSampleResponse(
                            expectedCategory,
                            predictedCategory,
                            confidence,
                            isCorrect,
                            String.join(" ", sampleTokens)
                    ));
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to evaluate OpenNLP document categorizer model", e);
        }

        int wrong = total - correct;
        double accuracy = total == 0 ? 0.0 : (double) correct / total;

        return new OpenNlpEvaluationResponse(
                total,
                correct,
                wrong,
                accuracy,
                properties.getDoccat().getEvaluationCorpus(),
                modelPath().toAbsolutePath().toString(),
                confusionMatrix,
                evaluatedSamples,
                LocalDateTime.now()
        );
    }

    private DoccatModel loadModel() throws IOException {
        DoccatModel model = cachedModel;
        if (model != null) {
            return model;
        }

        synchronized (this) {
            if (cachedModel == null) {
                try (InputStream modelIn = Files.newInputStream(modelPath())) {
                    cachedModel = new DoccatModel(modelIn);
                }
            }
            return cachedModel;
        }
    }

    private double max(double[] values) {
        double result = 0.0;
        for (double value : values) {
            result = Math.max(result, value);
        }
        return result;
    }

    private Path modelPath() {
        return Path.of(properties.getDoccat().getModelFile());
    }
}
