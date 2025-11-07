package app.features.tariffs.utilities;

import app.features.tariffs.entities.HtsCode;
import app.features.tariffs.repositories.HtsCodeRepository;
import app.features.tariffs.services.EmbeddingService;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * One-time utility to generate embeddings for all HTS codes.
 *
 * Enable by setting: embeddings.generate=true in application.yml
 *
 * This will:
 * 1. Fetch all HTS codes without embeddings
 * 2. Generate embeddings using AWS Bedrock
 * 3. Update the database with the vectors
 *
 * Cost estimate: ~$0.10 per 1000 descriptions (using Titan Text Embeddings)
 * For 12,941 codes: approximately $1.30
 */
@Component
@ConditionalOnProperty(name = "embeddings.generate", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class EmbeddingGenerator implements CommandLineRunner {

    private final HtsCodeRepository htsCodeRepository;
    private final EmbeddingService embeddingService;
    private final EntityManager entityManager;

    private static final int BATCH_SIZE = 10; // Reduced batch size for AWS Bedrock Cohere API // Process in batches to
                                              // avoid memory issues
    private static final int LOG_INTERVAL = 50; // Log progress every N codes

    @Override
    @Transactional
    public void run(String... args) {
        log.info("========================================");
        log.info("Starting HTS Code Embedding Generation");
        log.info("========================================");

        try {
            generateAllEmbeddings();
            log.info("✓ Embedding generation completed successfully");
        } catch (Exception e) {
            log.error("✗ Embedding generation failed", e);
            throw new RuntimeException("Failed to generate embeddings", e);
        }
    }

    public void generateAllEmbeddings() {
        // Count total codes needing embeddings
        long totalCodes = htsCodeRepository.count();
        log.info("Found {} total HTS codes in database", totalCodes);

        // Process in pages to avoid loading all into memory
        AtomicInteger processedCount = new AtomicInteger(0);
        AtomicInteger updatedCount = new AtomicInteger(0);
        AtomicInteger errorCount = new AtomicInteger(0);

        int pageNumber = 0;
        boolean hasMore = true;

        while (hasMore) {
            // Fetch batch
            List<HtsCode> batch = fetchBatch(pageNumber, BATCH_SIZE);

            if (batch.isEmpty()) {
                hasMore = false;
                continue;
            }

            log.info("Processing batch {} ({} codes)...", pageNumber + 1, batch.size());

            try {
                // Collect all descriptions and valid HTS codes for batch processing
                List<String> descriptions = new java.util.ArrayList<>();
                List<HtsCode> validCodes = new java.util.ArrayList<>();

                for (HtsCode htsCode : batch) {
                    String description = htsCode.getBriefDescription();
                    if (description != null && !description.trim().isEmpty()) {
                        descriptions.add(description);
                        validCodes.add(htsCode);
                    } else {
                        log.warn("Skipping HTS code {} - no description", htsCode.getHtsCode());
                        processedCount.incrementAndGet();
                    }
                }

                if (!descriptions.isEmpty()) {
                    List<double[]> embeddings;

                    try {
                        // Try batch API call first
                        embeddings = embeddingService.generateEmbeddingsBatch(descriptions);
                    } catch (Exception batchError) {
                        // If batch fails, fall back to individual calls
                        log.warn("Batch embedding failed, falling back to individual calls: {}",
                                batchError.getMessage());
                        embeddings = new java.util.ArrayList<>();

                        for (String description : descriptions) {
                            try {
                                double[] embedding = embeddingService.generateEmbedding(description);
                                embeddings.add(embedding);
                                Thread.sleep(100); // Small delay between individual calls
                            } catch (Exception e) {
                                log.error("Failed to generate embedding for individual text", e);
                                embeddings.add(new double[embeddingService.getEmbeddingDimension()]); // Add empty
                                                                                                      // embedding
                            }
                        }
                    }

                    // Update database for each code
                    for (int i = 0; i < validCodes.size(); i++) {
                        HtsCode htsCode = validCodes.get(i);
                        double[] embedding = embeddings.get(i);

                        String vectorString = doubleArrayToVectorString(embedding);

                        entityManager.createNativeQuery(
                                "UPDATE hts_codes SET description_embedding = CAST(:vector AS vector) WHERE hts_code_id = :id")
                                .setParameter("vector", vectorString)
                                .setParameter("id", htsCode.getId())
                                .executeUpdate();

                        updatedCount.incrementAndGet();
                    }
                }

                // Update progress
                processedCount.addAndGet(batch.size());
                log.info("Progress: {}/{} codes processed ({} updated, {} errors)",
                        processedCount.get(), totalCodes, updatedCount.get(), errorCount.get());

                // Small delay between batches to respect rate limits
                Thread.sleep(200);

            } catch (Exception e) {
                log.error("Failed to process batch {}", pageNumber + 1, e);
                errorCount.addAndGet(batch.size());
                processedCount.addAndGet(batch.size());
            }

            pageNumber++;

            // Flush to database after each batch
            entityManager.flush();
            entityManager.clear(); // Clear persistence context to free memory
        }

        log.info("========================================");
        log.info("Embedding Generation Summary:");
        log.info("  Total processed: {}", processedCount.get());
        log.info("  Successfully updated: {}", updatedCount.get());
        log.info("  Errors: {}", errorCount.get());
        log.info("========================================");
    }

    private List<HtsCode> fetchBatch(int pageNumber, int pageSize) {
        return entityManager.createQuery(
                "SELECT h FROM HtsCode h ORDER BY h.id", HtsCode.class)
                .setFirstResult(pageNumber * pageSize)
                .setMaxResults(pageSize)
                .getResultList();
    }

    private String doubleArrayToVectorString(double[] array) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < array.length; i++) {
            if (i > 0)
                sb.append(",");
            sb.append(array[i]);
        }
        sb.append("]");
        return sb.toString();
    }
}
