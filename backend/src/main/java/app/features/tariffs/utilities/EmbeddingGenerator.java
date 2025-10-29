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
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * One-time utility to generate embeddings for all HTS codes.
 * 
 * Enable by setting: embeddings.generate=true in application.yml
 * 
 * This will:
 * 1. Fetch all HTS codes without embeddings
 * 2. Generate embeddings using AWS Bedrock Cohere Embed V4 (batch processing)
 * 3. Update the database with the vectors
 * 
 * Performance: ~100 codes per API call (batched), completes in 2-5 minutes for 12,941 codes
 * Cost estimate: ~$0.10 per 1000 descriptions (using Cohere Embed V4)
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
    private final PlatformTransactionManager transactionManager;

    private static final int BATCH_SIZE = 100; // Process in batches to avoid memory issues
    private static final int LOG_INTERVAL = 50; // Log progress every N codes

    @Override
    public void run(String... args) {
        log.info("========================================");
        log.info("Starting HTS Code Embedding Generation");
        log.info("========================================");

        try {
            if (!hasAwsCredentialsConfigured()) {
                throw new IllegalStateException("""
                        AWS credentials are required to generate embeddings. \
Set AWS_ACCESS_KEY_ID and AWS_SECRET_ACCESS_KEY in your environment or .env file, \
or disable embedding generation by removing the GENERATE_EMBEDDINGS flag.""");
            }

            TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
            transactionTemplate.execute(status -> {
                generateAllEmbeddings();
                return null;
            });

            log.info("✓ Embedding generation completed successfully");
        } catch (Exception e) {
            log.error("✗ Embedding generation failed", e);
            throw new RuntimeException("Failed to generate embeddings", e);
        }
    }

    private void generateAllEmbeddings() {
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
                // Prepare batch data
                List<HtsCode> validCodes = new java.util.ArrayList<>();
                List<String> descriptions = new java.util.ArrayList<>();

                for (HtsCode htsCode : batch) {
                    String description = htsCode.getBriefDescription();
                    if (description == null || description.trim().isEmpty()) {
                        log.warn("Skipping HTS code {} - no description", htsCode.getHtsCode());
                        processedCount.incrementAndGet();
                        continue;
                    }
                    validCodes.add(htsCode);
                    descriptions.add(description);
                }

                // Generate embeddings in batch (much faster - single API call)
                List<double[]> embeddings = embeddingService.generateEmbeddingsBatch(descriptions);

                if (embeddings.size() != validCodes.size()) {
                    throw new IllegalStateException("Mismatch between codes and embeddings count");
                }

                // Update database for each code
                for (int i = 0; i < validCodes.size(); i++) {
                    try {
                        HtsCode htsCode = validCodes.get(i);
                        double[] embedding = embeddings.get(i);

                        String vectorString = doubleArrayToVectorString(embedding);

                        entityManager.createNativeQuery(
                                "UPDATE hts_codes SET description_embedding = CAST(:vector AS vector) WHERE hts_code_id = :id")
                                .setParameter("vector", vectorString)
                                .setParameter("id", htsCode.getId())
                                .executeUpdate();

                        updatedCount.incrementAndGet();

                        // Log progress
                        int current = processedCount.incrementAndGet();
                        if (current % LOG_INTERVAL == 0) {
                            log.info("Progress: {}/{} codes processed ({} updated, {} errors)",
                                    current, totalCodes, updatedCount.get(), errorCount.get());
                        }

                    } catch (Exception e) {
                        log.error("Failed to update embedding for HTS code: {}",
                                validCodes.get(i).getHtsCode(), e);
                        errorCount.incrementAndGet();
                        processedCount.incrementAndGet();
                    }
                }

            } catch (Exception e) {
                log.error("Failed to process batch {}", pageNumber + 1, e);
                // Mark all codes in batch as errors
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

    private boolean hasAwsCredentialsConfigured() {
        return hasValue("AWS_ACCESS_KEY_ID", "aws.accessKeyId")
                && hasValue("AWS_SECRET_ACCESS_KEY", "aws.secretAccessKey");
    }

    private boolean hasValue(String envKey, String propertyKey) {
        String envValue = System.getenv(envKey);
        if (envValue != null && !envValue.isBlank()) {
            return true;
        }

        String propertyValue = System.getProperty(propertyKey);
        return propertyValue != null && !propertyValue.isBlank();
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
