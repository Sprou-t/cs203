package app.features.tariffs.services;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.bedrockruntime.BedrockRuntimeClient;
import software.amazon.awssdk.services.bedrockruntime.model.InvokeModelRequest;
import software.amazon.awssdk.services.bedrockruntime.model.InvokeModelResponse;

import java.util.List;

/**
 * Service for generating text embeddings using AWS Bedrock Cohere model.
 * Uses Cohere Embed Multilingual V4 which generates 1024-dimensional vectors.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmbeddingService {

    private final BedrockRuntimeClient bedrockClient;
    private final Gson gson = new Gson();

    @Value("${aws.bedrock.embeddingModelId:arn:aws:bedrock:ap-southeast-1:108782083795:inference-profile/global.cohere.embed-v4:0}")
    private String modelId;

    private static final int EMBEDDING_DIMENSION = 1024;
    private static final String INPUT_TYPE = "search_document";
    private static final int MAX_INPUT_TOKENS = 512;

    public double[] generateEmbedding(String text) {
        return generateEmbedding(text, INPUT_TYPE);
    }

    public double[] generateEmbedding(String text, String inputType) {
        if (text == null || text.trim().isEmpty()) {
            log.warn("Attempted to generate embedding for empty text");
            return new double[EMBEDDING_DIMENSION];
        }

        try {
            JsonObject requestBody = new JsonObject();
            JsonArray textsArray = new JsonArray();
            textsArray.add(text.trim());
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

            // Cohere response format: {"embeddings": {"float": [[...]]}}
            JsonObject embeddingsObject = responseJson.getAsJsonObject("embeddings");
            JsonArray floatArray = embeddingsObject.getAsJsonArray("float");
            JsonArray embeddingArray = floatArray.get(0).getAsJsonArray();

            double[] embedding = new double[embeddingArray.size()];
            for (int i = 0; i < embeddingArray.size(); i++) {
                embedding[i] = embeddingArray.get(i).getAsDouble();
            }

            log.debug("Generated Cohere embedding of dimension {} for text: {}",
                    embedding.length, text.substring(0, Math.min(50, text.length())));

            return embedding;
        } catch (Exception e) {
            log.error("Failed to generate Cohere embedding for text: {}", text, e);
            throw new RuntimeException("Embedding generation failed: " + e.getMessage(), e);
        }
    }

    public List<double[]> generateEmbeddingsBatch(List<String> texts, String inputType) {
        log.info("Generating Cohere embeddings for {} texts", texts.size());

        if (texts.isEmpty()) {
            return List.of();
        }

        try {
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

            // Cohere response format: {"embeddings": {"float": [[...], [...], ...]}}
            JsonObject embeddingsObject = responseJson.getAsJsonObject("embeddings");
            JsonArray floatArray = embeddingsObject.getAsJsonArray("float");

            List<double[]> embeddings = new java.util.ArrayList<>();
            for (int i = 0; i < floatArray.size(); i++) {
                JsonArray embeddingArray = floatArray.get(i).getAsJsonArray();
                double[] embedding = new double[embeddingArray.size()];
                for (int j = 0; j < embeddingArray.size(); j++) {
                    embedding[j] = embeddingArray.get(j).getAsDouble();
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

    public List<double[]> generateEmbeddingsBatch(List<String> texts) {
        return generateEmbeddingsBatch(texts, INPUT_TYPE);
    }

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

    public int getEmbeddingDimension() {
        return EMBEDDING_DIMENSION;
    }

    public String getModelId() {
        return modelId;
    }
}
