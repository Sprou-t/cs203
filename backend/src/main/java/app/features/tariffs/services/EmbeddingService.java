package app.features.tariffs.services;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.bedrockruntime.BedrockRuntimeClient;
import software.amazon.awssdk.services.bedrockruntime.model.InvokeModelRequest;
import software.amazon.awssdk.services.bedrockruntime.model.InvokeModelResponse;

import java.util.List;

/**
 * Service for generating text embeddings using AWS Bedrock Cohere model.
 * Uses Cohere Embed Multilingual V4 which generates 1024-dimensional vectors.
 * 
 * Cohere Embed V4 advantages:
 * - Latest state-of-the-art multimodal embedding model
 * - Optimized for semantic search and retrieval
 * - Available in AWS Singapore region (ap-southeast-1)
 * - Supports 108+ languages (multilingual by default)
 * - Can process text, images, and complex documents
 * - Input type optimization for indexing vs searching
 * 
 * Model specs:
 * - Dimensions: 1024
 * - Max input tokens: 512
 * - Languages: 108+ (including English, Chinese, Malay, etc.)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmbeddingService {

    private final BedrockRuntimeClient bedrockClient;
    private final Gson gson = new Gson();

    @Value("${aws.bedrock.embeddingModelId:arn:aws:bedrock:ap-southeast-1:108782083795:inference-profile/global.cohere.embed-v4:0}")
    private String modelId;

    // Cohere Embed Multilingual V4 model (available in Singapore region)
    // Using 1024 dimensions (Cohere's standard)
    private static final int EMBEDDING_DIMENSION = 1536;
    private static final String INPUT_TYPE = "search_document"; // For indexing documents
    private static final int MAX_INPUT_TOKENS = 512; // Cohere V3/V4 max token limit

    /**
     * Generate embedding vector for a single text input.
     * 
     * @param text The text to embed
     * @return Array of doubles representing the embedding vector
     */
    public double[] generateEmbedding(String text) {
        return generateEmbedding(text, INPUT_TYPE);
    }

    /**
     * Generate embedding vector with specified input type.
     * 
     * @param text      The text to embed
     * @param inputType Either "search_document" (for indexing) or "search_query"
     *                  (for searching)
     * @return Array of doubles representing the embedding vector
     */
    public double[] generateEmbedding(String text, String inputType) {
        if (text == null || text.trim().isEmpty()) {
            log.warn("Attempted to generate embedding for empty text");
            return new double[EMBEDDING_DIMENSION];
        }

        try {
            // Prepare request payload for Cohere Embed
            // Cohere expects an array of texts and returns an array of embeddings
            JsonObject requestBody = new JsonObject();
            JsonArray textsArray = new JsonArray();
            textsArray.add(text.trim());
            requestBody.add("texts", textsArray);
            requestBody.addProperty("input_type", inputType);
            requestBody.addProperty("truncate", "END"); // Truncate long texts at the end

            String requestJson = gson.toJson(requestBody);

            InvokeModelRequest request = InvokeModelRequest.builder()
                    .modelId(modelId)
                    .contentType("application/json")
                    .accept("application/json")
                    .body(SdkBytes.fromUtf8String(requestJson))
                    .build();

            InvokeModelResponse response = bedrockClient.invokeModel(request);
            String responseBody = response.body().asUtf8String();

            // Parse response to extract embedding
            // Cohere returns: { "embeddings": [[...]], "id": "...", "response_type":
            // "embeddings_floats" }
            JsonObject responseJson = gson.fromJson(responseBody, JsonObject.class);
            JsonArray embeddingsArray = extractEmbeddingsArray(responseJson);
            JsonArray embeddingArray = extractEmbeddingValues(embeddingsArray.get(0));

            double[] embedding = new double[embeddingArray.size()];
            for (int i = 0; i < embeddingArray.size(); i++) {
                embedding[i] = embeddingArray.get(i).getAsDouble();
            }

            if (embedding.length != EMBEDDING_DIMENSION) {
                throw new IllegalStateException("Unexpected embedding dimension " + embedding.length
                        + " (expected " + EMBEDDING_DIMENSION + ")");
            }

            log.debug("Generated Cohere embedding of dimension {} for text: {}",
                    embedding.length, text.substring(0, Math.min(50, text.length())));

            return embedding;

        } catch (Exception e) {
            log.error("Failed to generate Cohere embedding for text: {}", text, e);
            throw new RuntimeException("Embedding generation failed: " + e.getMessage(), e);
        }
    }

    /**
     * Generate embeddings for multiple texts in batch.
     * Cohere supports batch processing natively - more efficient than sequential.
     * 
     * @param texts     List of texts to embed
     * @param inputType Either "search_document" or "search_query"
     * @return List of embedding vectors
     */
    public List<double[]> generateEmbeddingsBatch(List<String> texts, String inputType) {
        log.info("Generating Cohere embeddings for {} texts", texts.size());

        if (texts.isEmpty()) {
            return List.of();
        }

        try {
            // Cohere supports batch embedding - send all texts at once
            JsonObject requestBody = new JsonObject();
            JsonArray textsArray = new JsonArray();
            texts.forEach(text -> textsArray.add(text.trim()));
            requestBody.add("texts", textsArray);
            requestBody.addProperty("input_type", inputType);
            requestBody.addProperty("truncate", "END");

            String requestJson = gson.toJson(requestBody);

            InvokeModelRequest request = InvokeModelRequest.builder()
                    .modelId(modelId)
                    .contentType("application/json")
                    .accept("application/json")
                    .body(SdkBytes.fromUtf8String(requestJson))
                    .build();

            InvokeModelResponse response = bedrockClient.invokeModel(request);
            String responseBody = response.body().asUtf8String();

            JsonObject responseJson = gson.fromJson(responseBody, JsonObject.class);
            JsonArray embeddingsArray = extractEmbeddingsArray(responseJson);

            List<double[]> embeddings = new java.util.ArrayList<>();
            for (int i = 0; i < embeddingsArray.size(); i++) {
                JsonArray embeddingArray = extractEmbeddingValues(embeddingsArray.get(i));
                double[] embedding = new double[embeddingArray.size()];
                for (int j = 0; j < embeddingArray.size(); j++) {
                    embedding[j] = embeddingArray.get(j).getAsDouble();
                }
                if (embedding.length != EMBEDDING_DIMENSION) {
                    throw new IllegalStateException("Unexpected embedding dimension " + embedding.length
                            + " (expected " + EMBEDDING_DIMENSION + ") for index " + i);
                }
                embeddings.add(embedding);
            }

            log.info("Successfully generated {} embeddings", embeddings.size());
            return embeddings;

        } catch (Exception e) {
            log.error("Failed to generate batch embeddings", e);
            throw new RuntimeException("Batch embedding generation failed: " + e.getMessage(), e);
        }
    }

    /**
     * Generate embeddings for multiple texts (defaults to search_document type).
     */
    public List<double[]> generateEmbeddingsBatch(List<String> texts) {
        return generateEmbeddingsBatch(texts, INPUT_TYPE);
    }

    /**
     * Convert double array to PostgreSQL vector format string.
     * Format: "[0.1, 0.2, 0.3, ...]"
     * 
     * @param embedding Double array of embedding values
     * @return String representation for PostgreSQL vector type
     */
    public String embeddingToPgVector(double[] embedding) {
        if (embedding == null || embedding.length == 0) {
            return null;
        }

        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < embedding.length; i++) {
            if (i > 0)
                sb.append(",");
            sb.append(embedding[i]);
        }
        sb.append("]");

        return sb.toString();
    }

    /**
     * Get the embedding dimension for the current model.
     * 
     * @return Dimension size (1024 for Cohere Embed V3)
     */
    public int getEmbeddingDimension() {
        return EMBEDDING_DIMENSION;
    }

    /**
     * Get the model ID being used.
     * 
     * @return AWS Bedrock model identifier
     */
    public String getModelId() {
        return modelId;
    }

    private JsonArray extractEmbeddingsArray(JsonObject responseJson) {
        String[] keys = { "embeddings", "results", "data" };
        for (String key : keys) {
            JsonElement element = responseJson.get(key);
            if (element != null && !element.isJsonNull()) {
                if (element.isJsonArray()) {
                    return element.getAsJsonArray();
                }
                if (element.isJsonObject()) {
                    JsonObject object = element.getAsJsonObject();
                    JsonElement floats = object.get("float");
                    if (floats != null && floats.isJsonArray()) {
                        return floats.getAsJsonArray();
                    }
                    JsonElement embedding = object.get("embedding");
                    if (embedding != null && embedding.isJsonArray()) {
                        return embedding.getAsJsonArray();
                    }
                }
            }
        }
        throw new IllegalStateException("No embeddings array found in response: " + responseJson);
    }

    private JsonArray extractEmbeddingValues(JsonElement embeddingElement) {
        if (embeddingElement == null || embeddingElement.isJsonNull()) {
            throw new IllegalStateException("Embedding element is null");
        }

        if (embeddingElement.isJsonArray()) {
            return embeddingElement.getAsJsonArray();
        }

        if (embeddingElement.isJsonObject()) {
            JsonObject object = embeddingElement.getAsJsonObject();
            String[] candidateKeys = { "embedding", "values", "vector", "data", "embedding_values", "float" };
            for (String key : candidateKeys) {
                if (object.has(key)) {
                    JsonElement candidate = object.get(key);
                    if (candidate.isJsonArray()) {
                        return candidate.getAsJsonArray();
                    }
                    if (candidate.isJsonObject()) {
                        JsonObject nested = candidate.getAsJsonObject();
                        for (String nestedKey : new String[] { "values", "data", "float" }) {
                            if (nested.has(nestedKey) && nested.get(nestedKey).isJsonArray()) {
                                return nested.getAsJsonArray(nestedKey);
                            }
                        }
                    }
                }
            }
        }

        throw new IllegalStateException("Unable to extract embedding vector from element: " + embeddingElement);
    }
}
