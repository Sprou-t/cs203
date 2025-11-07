package app.features.newsroom.services;

import app.features.newsroom.dto.NewsImpactDTO;
import app.features.newsroom.entities.NewsArticle;
import app.features.newsroom.repositories.NewsArticleRepository;
import app.features.newsroom.utilities.HtsCodeMatcher;
import app.features.newsroom.utilities.ImpactDirection;
import app.features.tariffs.entities.Country;
import app.features.tariffs.repositories.CountryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for analyzing news impact on calculator results.
 * Matches HTS codes from news articles with user's product codes
 * and calculates predicted cost changes.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NewsImpactService {

    private final NewsArticleRepository newsArticleRepository;
    private final CountryRepository countryRepository;

    /**
     * Get impact predictions for a given calculation.
     * Finds news articles that match the HTS code and countries,
     * then calculates predicted cost changes.
     *
     * @param userHtsCode HTS code from user's product (normalized, no dots)
     * @param importIso3 Import country ISO3 code (e.g., "USA", "CHN")
     * @param exportIso3 Export country ISO3 code
     * @param currentTotalDuty Current total duty amount
     * @return List of news impact predictions
     */
    public List<NewsImpactDTO> getImpactPredictions(
            String userHtsCode,
            String importIso3,
            String exportIso3,
            BigDecimal currentTotalDuty
    ) {
        log.debug("Getting impact predictions for HTS: {}, import: {}, export: {}, duty: {}",
                userHtsCode, importIso3, exportIso3, currentTotalDuty);

        // Convert ISO3 codes to country IDs
        Long importCountryId = countryRepository.findByIso3(importIso3)
                .map(Country::getId)
                .orElse(null);
        Long exportCountryId = countryRepository.findByIso3(exportIso3)
                .map(Country::getId)
                .orElse(null);

        if (importCountryId == null && exportCountryId == null) {
            log.warn("Neither import nor export country found for ISO3 codes: {} and {}", importIso3, exportIso3);
            return List.of();
        }

        // Fetch all news articles for these countries
        List<NewsArticle> newsArticles = newsArticleRepository
                .findAllByCountriesForImpactAnalysis(importCountryId, exportCountryId);

        log.debug("Found {} news articles for countries", newsArticles.size());

        // Filter by HTS code match and convert to DTOs
        List<NewsImpactDTO> impacts = newsArticles.stream()
                .filter(article -> {
                    // Parse HTS codes from JSON array
                    List<String> newsCodes = HtsCodeMatcher.parseHtsCodes(article.getHtsCodes());
                    // Check if any news code matches the user's product code
                    return HtsCodeMatcher.hasAnyMatch(newsCodes, userHtsCode);
                })
                .map(article -> convertToDTO(article, userHtsCode, currentTotalDuty))
                .collect(Collectors.toList());

        log.info("Found {} relevant news impacts for HTS code {}", impacts.size(), userHtsCode);

        return impacts;
    }

    /**
     * Convert NewsArticle entity to NewsImpactDTO with calculated predictions.
     *
     * @param article News article entity
     * @param userHtsCode User's product HTS code
     * @param currentTotalDuty Current total duty amount
     * @return NewsImpactDTO with predictions
     */
    private NewsImpactDTO convertToDTO(
            NewsArticle article,
            String userHtsCode,
            BigDecimal currentTotalDuty
    ) {
        // Find which HTS codes from news matched the user's code
        List<String> newsCodes = HtsCodeMatcher.parseHtsCodes(article.getHtsCodes());
        List<String> matchedCodes = HtsCodeMatcher.findMatches(newsCodes, userHtsCode);

        // Calculate predicted cost change
        BigDecimal predictedChange = calculatePredictedChange(
                article.getAffectedPercentage(),
                article.getAffectedDirection(),
                currentTotalDuty
        );

        BigDecimal predictedNewCost = currentTotalDuty.add(predictedChange);

        return NewsImpactDTO.builder()
                .newsId(article.getNewsId())
                .headline(article.getHeadline())
                .summary(article.getSummary())
                .userImpact(article.getUserImpact())
                .affectedPercentage(article.getAffectedPercentage())
                .affectedDirection(article.getAffectedDirection())
                .urgencyLevel(article.getUrgencyLevel())
                .effectiveDate(article.getEffectiveDate())
                .matchedHtsCodes(matchedCodes)
                .predictedCostChange(predictedChange)
                .predictedNewCost(predictedNewCost)
                .importCountryId(article.getImportCountry() != null ? article.getImportCountry().getId() : null)
                .importCountryName(article.getImportCountry() != null ? article.getImportCountry().getCountry() : null)
                .importCountryIso3(article.getImportCountry() != null ? article.getImportCountry().getIso3() : null)
                .exportCountryId(article.getExportCountry() != null ? article.getExportCountry().getId() : null)
                .exportCountryName(article.getExportCountry() != null ? article.getExportCountry().getCountry() : null)
                .exportCountryIso3(article.getExportCountry() != null ? article.getExportCountry().getIso3() : null)
                .createdAt(article.getCreatedAt())
                .build();
    }

    /**
     * Calculate predicted cost change based on affected percentage and direction.
     *
     * Examples:
     * - affectedPercentage=25, direction=NEGATIVE, duty=1000 -> +250 (tariff increase)
     * - affectedPercentage=10, direction=POSITIVE, duty=1000 -> -100 (tariff decrease)
     *
     * Note: NEGATIVE direction = tariff increase (costs go UP)
     *       POSITIVE direction = tariff decrease (costs go DOWN)
     *
     * @param affectedPercentage Percentage change (0-100)
     * @param direction Direction of change (POSITIVE or NEGATIVE)
     * @param currentDuty Current duty amount
     * @return Predicted change amount (positive or negative)
     */
    private BigDecimal calculatePredictedChange(
            Integer affectedPercentage,
            ImpactDirection direction,
            BigDecimal currentDuty
    ) {
        if (affectedPercentage == null || direction == null || currentDuty == null) {
            return BigDecimal.ZERO;
        }

        // Convert percentage to decimal (25% -> 0.25)
        BigDecimal percentageDecimal = BigDecimal.valueOf(affectedPercentage)
                .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);

        // Calculate change amount
        BigDecimal change = currentDuty.multiply(percentageDecimal);

        // Apply direction (POSITIVE means cost decrease, so negate)
        // NEGATIVE direction = tariff increase = positive change to duty
        // POSITIVE direction = tariff decrease = negative change to duty
        if (direction == ImpactDirection.POSITIVE) {
            change = change.negate();
        }

        return change;
    }
}
