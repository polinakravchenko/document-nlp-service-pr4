package com.example.documentnlp.opennlp;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "nlp.opennlp")
public class OpenNlpProperties {

    private boolean enabled = true;
    private final Doccat doccat = new Doccat();
    private final Parser parser = new Parser();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Doccat getDoccat() {
        return doccat;
    }

    public Parser getParser() {
        return parser;
    }

    public static class Doccat {
        private boolean autoTrainOnStartup = true;
        private String language = "uk";
        private String trainingCorpus = "classpath:training/document-categories.train";
        private String evaluationCorpus = "classpath:training/document-categories-eval.train";
        private String modelFile = "data/models/document-doccat.bin";

        public boolean isAutoTrainOnStartup() {
            return autoTrainOnStartup;
        }

        public void setAutoTrainOnStartup(boolean autoTrainOnStartup) {
            this.autoTrainOnStartup = autoTrainOnStartup;
        }

        public String getLanguage() {
            return language;
        }

        public void setLanguage(String language) {
            this.language = language;
        }

        public String getTrainingCorpus() {
            return trainingCorpus;
        }

        public void setTrainingCorpus(String trainingCorpus) {
            this.trainingCorpus = trainingCorpus;
        }

        public String getEvaluationCorpus() {
            return evaluationCorpus;
        }

        public void setEvaluationCorpus(String evaluationCorpus) {
            this.evaluationCorpus = evaluationCorpus;
        }

        public String getModelFile() {
            return modelFile;
        }

        public void setModelFile(String modelFile) {
            this.modelFile = modelFile;
        }
    }

    public static class Parser {
        private String parserModel = "classpath:models/en-parser-chunking.bin";

        public String getParserModel() {
            return parserModel;
        }

        public void setParserModel(String parserModel) {
            this.parserModel = parserModel;
        }
    }
}
