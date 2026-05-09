# Document NLP Service

Spring Boot REST API for practical works on NLP processing in a Java-based corporate system.

The project implements:

- REST API for document processing;
- JPA entities and One-to-Many relation between `DocumentEntity` and `ExtractedEntity`;
- H2 database by default and PostgreSQL profile;
- `JpaRepository`, JPQL queries, `JOIN FETCH` and `@EntityGraph`;
- demonstration of the N+1 problem and its optimized solution;
- Apache OpenNLP integration for practical work №3;
- OpenNLP tokenization and text parsing endpoint;
- custom corpus for document classification training;
- DocCat model training, saving and reuse.

## Tech stack

- Java 17
- Spring Boot 3.5.14
- Spring Web
- Spring Data JPA / Hibernate
- H2 / PostgreSQL
- Apache OpenNLP
- Maven

## Run with H2

```bash
mvn spring-boot:run
```

Open API base URL:

```text
http://localhost:8080
```

H2 console:

```text
http://localhost:8080/h2-console
```

JDBC URL:

```text
jdbc:h2:mem:document_nlp_db
```

## Run with PostgreSQL

```bash
cd docker
docker compose up -d
cd ..
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

## Practical work №2 endpoints

### Create and process document

```http
POST /api/documents/process
Content-Type: application/json
```

```json
{
  "fileName": "passport_ivan_petrenko.txt",
  "text": "Клієнт Іван Петренко завантажив паспорт для проходження KYC перевірки 12.04.2026. Email ivan.petrenko@example.com"
}
```

### Get document by id

```http
GET /api/documents/{id}
```

### Get document summaries

```http
GET /api/documents
```

### Search by document type

```http
GET /api/documents/type/PASSPORT
```

### Search by file name

```http
GET /api/documents/search?fileName=passport
```

### Demonstrate N+1 problem

```http
GET /api/documents/n-plus-one-demo
```

This endpoint intentionally calls `repository.findAll()` and then maps lazy `extractedEntities`, which causes additional SQL queries.

### Optimized fetch

```http
GET /api/documents/optimized
```

This endpoint uses `@EntityGraph(attributePaths = "extractedEntities")`.

## Practical work №3: Apache OpenNLP integration

### Added dependency

`pom.xml` contains:

```xml
<dependency>
    <groupId>org.apache.opennlp</groupId>
    <artifactId>opennlp-tools</artifactId>
    <version>${opennlp.version}</version>
</dependency>
```

### Custom training corpus

The custom corpus is stored in:

```text
src/main/resources/training/document-categories.train
```

The format follows OpenNLP Document Categorizer training format:

```text
CATEGORY text of the training sample
```

Example:

```text
PASSPORT Клієнт Іван Петренко завантажив паспорт для проходження KYC перевірки .
INVOICE Invoice for 1200 UAH was issued and sent to customer .
CONTRACT Client signed contract with The Fintech Lab for compliance process .
```

### Model location

At startup the application trains the model automatically if it is absent.

Model file:

```text
data/models/document-doccat.bin
```

Configuration:

```yaml
nlp:
  opennlp:
    enabled: true
    doccat:
      auto-train-on-startup: true
      language: uk
      training-corpus: classpath:training/document-categories.train
      evaluation-corpus: classpath:training/document-categories-eval.train
      model-file: data/models/document-doccat.bin
```

### Check model status

```http
GET /api/opennlp/models/doccat/status
```

Example response:

```json
{
  "modelExists": true,
  "modelPath": ".../data/models/document-doccat.bin",
  "trainingCorpus": "classpath:training/document-categories.train",
  "evaluationCorpus": "classpath:training/document-categories-eval.train",
  "autoTrainOnStartup": true,
  "language": "uk"
}
```

### Train model manually

```http
POST /api/opennlp/models/doccat/train
```

Example response:

```json
{
  "status": "TRAINED",
  "modelPath": ".../data/models/document-doccat.bin",
  "trainingCorpus": "classpath:training/document-categories.train",
  "language": "uk",
  "trainedAt": "2026-05-03T18:30:00"
}
```

### Tokenize text

```http
POST /api/opennlp/tokenize
Content-Type: application/json
```

```json
{
  "text": "Клієнт Іван Петренко завантажив паспорт для KYC перевірки."
}
```

### Classify text by trained OpenNLP model

```http
POST /api/opennlp/classify
Content-Type: application/json
```

```json
{
  "text": "Клієнт завантажив паспорт для KYC перевірки."
}
```

Example response:

```json
{
  "category": "PASSPORT",
  "confidence": 0.91,
  "allResults": "PASSPORT[0.91] CONTRACT[0.02] INVOICE[0.02] ...",
  "modelAvailable": true,
  "modelPath": ".../data/models/document-doccat.bin"
}
```

### Analyze text: tokenization, parsing and classification

```http
POST /api/opennlp/analyze
Content-Type: application/json
```

```json
{
  "text": "Клієнт Іван Петренко завантажив паспорт для KYC перевірки. Email ivan.petrenko@example.com"
}
```

The response contains:

- original text;
- detected sentences;
- OpenNLP tokenizer result;
- parsed sentence structures;
- OpenNLP document classification result.

If no full OpenNLP parser model is placed in `classpath:models/en-parser-chunking.bin`, the service returns a lightweight token parse tree. This keeps the application runnable without manually downloading a large parser model, while still keeping the full OpenNLP parser integration point in the code.

## How OpenNLP is used in document processing

`DocumentService` depends on `DocumentNlpService`. In practical work №2, processing was rule-based. In practical work №3, `OpenNlpDocumentNlpService` is marked as `@Primary` and uses the trained OpenNLP DocCat model for document type classification. Entity extraction remains rule-based in this educational version.

Processing flow:

```text
POST /api/documents/process
        ↓
DocumentService
        ↓
OpenNlpDocumentNlpService
        ↓
OpenNLP DocCat model classification
        ↓
Rule-based entity extraction
        ↓
Save DocumentEntity + ExtractedEntity records through JPA
```

## Notes about parser model

The project has a working lightweight parser fallback. For a real full syntactic parser, add an OpenNLP-compatible parser model into:

```text
src/main/resources/models/en-parser-chunking.bin
```

Then the `/api/opennlp/analyze` endpoint will use `ParserModel`, `ParserFactory` and `ParserTool` instead of fallback token parse.

## Practical work №4: preprocessing, stemming and classification evaluation

Practical work №4 extends the OpenNLP integration with a separate preprocessing layer. The goal is to show how raw text changes step by step before it is sent to the `DocumentCategorizer` model.

Implemented preprocessing stages:

1. Original text preservation.
2. Whitespace normalization.
3. Lowercase normalization.
4. Unicode and punctuation normalization.
5. Tokenization.
6. Stemming.
7. Classification through OpenNLP `DocumentCategorizer`.

### Run preprocessing pipeline

```http
POST /api/preprocessing/pipeline
Content-Type: application/json
```

```json
{
  "text": "Клієнт Іван Петренко   завантажив ПАСПОРТ для KYC перевірки!!! Email ivan.petrenko@example.com"
}
```

The response contains all transformation steps, token lists, stemmed tokens and classification result.

### Compare preprocessing methods

```http
POST /api/preprocessing/compare
Content-Type: application/json
```

```json
{
  "text": "Invoice for 1200 UAH was issued. Клієнт завантажив рахунок-фактуру."
}
```

The response compares:

- OpenNLP `SimpleTokenizer`;
- OpenNLP `WhitespaceTokenizer`;
- regex-based word tokenizer;
- tokens without stemming;
- Porter stemming;
- auto stemming for mixed English/Ukrainian examples.

### Visualize text changes

```http
POST /api/preprocessing/visualize
Content-Type: application/json
```

```json
{
  "text": "Client uploaded PASSPORT document for KYC verification."
}
```

The response returns nodes and edges of the preprocessing flow. This is convenient for screenshots in the report because it clearly shows how character count and token count change after each stage.

### Evaluate DocumentCategorizer accuracy

```http
POST /api/opennlp/models/doccat/evaluate
```

Evaluation corpus:

```text
src/main/resources/training/document-categories-eval.train
```

Example response fields:

```json
{
  "totalSamples": 18,
  "correctPredictions": 16,
  "wrongPredictions": 2,
  "accuracy": 0.8888888889,
  "confusionMatrix": {
    "PASSPORT": {
      "PASSPORT": 3
    }
  }
}
```

The value of `accuracy` depends on the current training corpus and model state. For a production system, the evaluation corpus must be separated from the training corpus and contain more examples.
