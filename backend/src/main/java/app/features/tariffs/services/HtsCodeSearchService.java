package app.features.tariffs.services;

import app.features.tariffs.dto.HtsCodeSearchResult;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service for searching HTS codes using vector similarity and full-text search.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class HtsCodeSearchService {

    private static final String DEFAULT_COUNTRY_CODE = "USA";

    private final EmbeddingService embeddingService;
    private final EntityManager entityManager;

    /**
     * Search for HTS codes matching a product description using vector similarity.
     * 
     * @param productDescription The user's product description
     * @param countryCode        Optional country code to filter by (e.g., "USA")
     * @param limit              Maximum number of results to return
     * @return List of matching HTS codes with similarity scores
     */
    public List<HtsCodeSearchResult> searchByDescription(
            String productDescription,
            String countryCode,
            int limit) {

        log.info("Searching HTS codes for: '{}' (country: {}, limit: {})", 
                productDescription, countryCode, limit);

        // Generate embedding for the search query
        // Use "search_query" input type for Cohere (vs "search_document" for indexing)
        double[] queryEmbedding = embeddingService.generateEmbedding(productDescription, "search_query");

        // Convert to PostgreSQL vector format string
        String vectorString = doubleArrayToVectorString(queryEmbedding);

        // Build native query for vector similarity search
        List<Object[]> results = executeVectorSearch(vectorString, limit, countryCode);

        if (results.isEmpty()) {
            if (countryCode != null && !DEFAULT_COUNTRY_CODE.equalsIgnoreCase(countryCode)) {
                log.info("No HTS matches for country {}, falling back to {}", countryCode, DEFAULT_COUNTRY_CODE);
                results = executeVectorSearch(vectorString, limit, DEFAULT_COUNTRY_CODE);
            }

            if (results.isEmpty()) {
                log.info("No HTS matches after applying country filters, falling back to global search");
                results = executeVectorSearch(vectorString, limit, null);
            }
        }

        List<HtsCodeSearchResult> searchResults = new ArrayList<>();
        for (Object[] row : results) {
            HtsCodeSearchResult result = HtsCodeSearchResult.builder()
                    .htsCodeId(((Number) row[0]).longValue())
                    .htsCode((String) row[1])
                    .briefDescription((String) row[2])
                    .countryCode((String) row[3])
                    .quantity1Code((String) row[4])
                    .quantity2Code((String) row[5])
                    .similarityScore(((Number) row[6]).doubleValue())
                    .build();

            searchResults.add(result);
        }

        log.info("Found {} matching HTS codes", searchResults.size());

        return searchResults;
    }

    @SuppressWarnings("unchecked")
    private List<Object[]> executeVectorSearch(String vectorString, int limit, String countryCode) {
        String sql = """
                SELECT
                    hts_code_id,
                    hts_code,
                    brief_description,
                    country_code,
                    quantity_1_code,
                    quantity_2_code,
                    (1 - (description_embedding <=> CAST(:queryVector AS vector))) AS similarity_score
                FROM hts_codes
                WHERE description_embedding IS NOT NULL
                """ + (countryCode != null ? "AND country_code = :countryCode " : "") + """
                ORDER BY description_embedding <=> CAST(:queryVector AS vector) ASC
                LIMIT :limit
                """;

        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("queryVector", vectorString);
        query.setParameter("limit", limit);

        if (countryCode != null) {
            query.setParameter("countryCode", countryCode);
        }

        return query.getResultList();
    }

    /**
     * Hybrid search combining vector similarity and keyword matching.
     * Returns results from vector search, but boosts scores if keywords match.
     * 
     * @param productDescription The user's product description
     * @param countryCode        Optional country code to filter by
     * @param limit              Maximum number of results
     * @return List of matching HTS codes with boosted scores
     */
    public List<HtsCodeSearchResult> hybridSearch(
            String productDescription,
            String countryCode,
            int limit) {

        // Get vector search results
        List<HtsCodeSearchResult> vectorResults = searchByDescription(
                productDescription, countryCode, limit * 2);

        // Extract keywords from query for boosting
        String[] keywords = productDescription.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", "")
                .split("\\s+");

        // Boost scores for keyword matches
        for (HtsCodeSearchResult result : vectorResults) {
            String description = result.getBriefDescription().toLowerCase();
            int matchCount = 0;

            for (String keyword : keywords) {
                if (keyword.length() > 2 && description.contains(keyword)) {
                    matchCount++;
                }
            }

            // Boost score by up to 20% based on keyword matches
            double boost = 1.0 + (0.2 * matchCount / keywords.length);
            result.setSimilarityScore(Math.min(1.0, result.getSimilarityScore() * boost));
        }

        // Re-sort by boosted scores and limit
        return vectorResults.stream()
                .sorted((a, b) -> Double.compare(b.getSimilarityScore(), a.getSimilarityScore()))
                .limit(limit)
                .toList();
    }

    /**
     * Fallback to full-text search if vector search is unavailable.
     * Uses PostgreSQL's built-in text search.
     */
    public List<HtsCodeSearchResult> fullTextSearch(
            String productDescription,
            String countryCode,
            int limit) {

        String sql = """
                SELECT
                    hts_code_id,
                    hts_code,
                    brief_description,
                    country_code,
                    quantity_1_code,
                    quantity_2_code,
                    ts_rank(to_tsvector('english', brief_description),
                            plainto_tsquery('english', :query)) AS rank
                FROM hts_codes
                WHERE to_tsvector('english', brief_description) @@ plainto_tsquery('english', :query)
                """ + (countryCode != null ? "AND country_code = :countryCode " : "") + """
                ORDER BY rank DESC
                LIMIT :limit
                """;

        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("query", productDescription);
        query.setParameter("limit", limit);

        if (countryCode != null) {
            query.setParameter("countryCode", countryCode);
        }

        @SuppressWarnings("unchecked")
        List<Object[]> results = query.getResultList();

        List<HtsCodeSearchResult> searchResults = new ArrayList<>();
        for (Object[] row : results) {
            HtsCodeSearchResult result = HtsCodeSearchResult.builder()
                    .htsCodeId(((Number) row[0]).longValue())
                    .htsCode((String) row[1])
                    .briefDescription((String) row[2])
                    .countryCode((String) row[3])
                    .quantity1Code((String) row[4])
                    .quantity2Code((String) row[5])
                    .similarityScore(((Number) row[6]).doubleValue())
                    .build();

            searchResults.add(result);
        }

        return searchResults;
    }

    /**
     * Convert double array to PostgreSQL vector string format: "[1.0,2.0,3.0]"
     */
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
