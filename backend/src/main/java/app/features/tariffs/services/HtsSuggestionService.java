package app.features.tariffs.services;

import app.features.tariffs.dto.HtsSuggestionRequest;
import app.features.tariffs.dto.HtsSuggestionResponse;
import app.features.tariffs.dto.HtsSuggestionResponse.HtsSuggestion;
import app.features.tariffs.entities.HtsCode;
import app.features.tariffs.entities.HsCode;
import app.features.tariffs.repositories.HtsCodeRepository;
import app.features.tariffs.repositories.HsCodeRepository;
import app.features.tariffs.repositories.CountryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true, timeout = 5) // 5 second timeout to prevent expensive queries
public class HtsSuggestionService {

    private final HtsCodeRepository htsCodeRepository;
    private final HsCodeRepository hsCodeRepository;
    private final CountryRepository countryRepository;

    // Performance limits for cost optimization
    private static final int MAX_KEYWORDS = 5; // Limit database queries
    private static final int MAX_INPUT_LENGTH = 50; // characters (reduced for performance)
    private static final int FUZZY_SEARCH_LIMIT = 100; // Reduce from 1000
    
    // Common stop words to exclude from keyword matching
    private static final Set<String> STOP_WORDS = Set.of(
        "the", "and", "or", "for", "of", "in", "on", "at", "to", "a", "an",
        "with", "without", "by", "from", "not", "high", "quality", "good",
        "premium", "best", "top", "excellent", "superior", "fine", "great"
    );

    public HtsSuggestionService(HtsCodeRepository htsCodeRepository,
                               HsCodeRepository hsCodeRepository,
                               CountryRepository countryRepository) {
        this.htsCodeRepository = htsCodeRepository;
        this.hsCodeRepository = hsCodeRepository;
        this.countryRepository = countryRepository;
    }

    public HtsSuggestionResponse suggestHtsCodes(HtsSuggestionRequest request) {
        // Defensive null checks
        if (request.getProductName() == null || request.getDestinationCountry() == null) {
            return new HtsSuggestionResponse(new ArrayList<>());
        }
        
        // Extract and clean keywords
        List<String> keywords = extractKeywords(request.getProductName(), request.getProductDescription());

        // Find country ID for destination country
        String countryIso3 = request.getDestinationCountry().toUpperCase();

        // Get suggestions using multiple strategies
        Map<String, HtsSuggestion> suggestionMap = new HashMap<>();

        // Strategy 1: Exact keyword matches in HTS codes
        findExactKeywordMatches(keywords, countryIso3, suggestionMap);

        // Strategy 2: Fuzzy matches in HTS codes
        findFuzzyMatches(keywords, countryIso3, suggestionMap);

        // Strategy 3: Generic HS code matches (fallback)
        findGenericHsMatches(keywords, suggestionMap, countryIso3);

        // Sort by score and limit results
        List<HtsSuggestion> sortedSuggestions = suggestionMap.values().stream()
            .sorted((a, b) -> Integer.compare(b.getMatchScore(), a.getMatchScore()))
            .limit(request.getLimit())
            .collect(Collectors.toList());

        return new HtsSuggestionResponse(sortedSuggestions);
    }

    private List<String> extractKeywords(String productName, String productDescription) {
        Set<String> keywords = new HashSet<>();

        // Combine product name and description with length limit
        String combined = (productName + " " + (productDescription != null ? productDescription : ""));
        if (combined.length() > MAX_INPUT_LENGTH) {
            combined = combined.substring(0, MAX_INPUT_LENGTH);
        }
        
        combined = combined.toLowerCase().replaceAll("[^a-zA-Z\\s]", " "); // Remove special characters

        // Split into words and filter
        String[] words = combined.split("\\s+");
        for (String word : words) {
            word = word.trim();
            if (word.length() > 2 && !STOP_WORDS.contains(word)) {
                keywords.add(word);
                // Limit to maximum keywords for performance
                if (keywords.size() >= MAX_KEYWORDS) {
                    System.out.println("🔍 Keyword limit reached: " + MAX_KEYWORDS + " keywords extracted from input: " + productName);
                    break;
                }
            }
        }
        
        List<String> result = new ArrayList<>(keywords);
        System.out.println("🔍 Keywords extracted (" + result.size() + "/" + MAX_KEYWORDS + "): " + result);
        return result;
    }

    private void findExactKeywordMatches(List<String> keywords, String countryIso3, Map<String, HtsSuggestion> suggestionMap) {
        // Find HTS codes where brief_description contains our keywords
        for (String keyword : keywords) {
            List<HtsCode> matches = htsCodeRepository.findByBriefDescriptionContainingIgnoreCaseAndCountryCode(keyword, countryIso3);

            for (HtsCode hts : matches) {
                String key = hts.getHtsCode();
                int score = calculateExactMatchScore(hts.getBriefDescription(), keywords);
                String reason = "Keyword match: '" + keyword + "'";

                // Only add if this is a better score
                if (!suggestionMap.containsKey(key) || suggestionMap.get(key).getMatchScore() < score) {
                    suggestionMap.put(key, new HtsSuggestion(
                        hts.getHtsCode(),
                        hts.getBriefDescription(),
                        score,
                        reason,
                        countryIso3
                    ));
                }
            }
        }
    }

    private void findFuzzyMatches(List<String> keywords, String countryIso3, Map<String, HtsSuggestion> suggestionMap) {
        // Get limited HTS codes for the country and calculate similarity (performance optimization)
        List<HtsCode> allHtsCodes = htsCodeRepository.findByCountryCodeWithLimit(countryIso3, FUZZY_SEARCH_LIMIT);
        
        // Log the actual number retrieved for manual testing
        System.out.println("🔍 FUZZY SEARCH: Retrieved " + allHtsCodes.size() + " HTS codes (limit: " + FUZZY_SEARCH_LIMIT + ") for country: " + countryIso3);

        for (HtsCode hts : allHtsCodes) {
            String key = hts.getHtsCode();
            if (!suggestionMap.containsKey(key)) { // Don't override exact matches
                double similarity = calculateTextSimilarity(hts.getBriefDescription(), keywords);
                if (similarity > 0.3) { // Minimum similarity threshold
                    int score = (int) (similarity * 70); // Scale to 0-70 points
                    String reason = "Similar product (similarity: " + String.format("%.2f", similarity) + ")";

                    suggestionMap.put(key, new HtsSuggestion(
                        hts.getHtsCode(),
                        hts.getBriefDescription(),
                        score,
                        reason,
                        countryIso3
                    ));
                }
            }
        }
    }

    private void findGenericHsMatches(List<String> keywords, Map<String, HtsSuggestion> suggestionMap, String countryIso3) {
        // Search generic HS codes as fallback
        for (String keyword : keywords) {
            List<HsCode> genericMatches = hsCodeRepository.findByDescriptionContainingIgnoreCase(keyword);

            for (HsCode hs : genericMatches) {
                // Try to find corresponding HTS code
                String hsCodePrefix = hs.getHsCode().substring(0, Math.min(6, hs.getHsCode().length()));
                List<HtsCode> correspondingHts = htsCodeRepository.findByHtsCodeStartingWithAndCountryCode(hsCodePrefix, countryIso3);

                for (HtsCode hts : correspondingHts) {
                    String key = hts.getHtsCode();
                    if (!suggestionMap.containsKey(key)) {
                        int score = 30; // Lower score for generic matches
                        String reason = "Generic category match: '" + keyword + "'";

                        suggestionMap.put(key, new HtsSuggestion(
                            hts.getHtsCode(),
                            hts.getBriefDescription(),
                            score,
                            reason,
                            countryIso3
                        ));
                    }
                }
            }
        }
    }

    private int calculateExactMatchScore(String description, List<String> keywords) {
        int score = 0;
        String lowerDesc = description.toLowerCase();

        for (String keyword : keywords) {
            if (lowerDesc.contains(keyword.toLowerCase())) {
                score += 50; // 50 points per matching keyword
            }
        }

        // Bonus for exact phrase matches
        String keywordPhrase = String.join(" ", keywords);
        if (lowerDesc.contains(keywordPhrase.toLowerCase())) {
            score += 50; // Bonus for phrase match
        }

        return score;
    }

    private double calculateTextSimilarity(String description, List<String> keywords) {
        if (description == null || keywords.isEmpty()) {
            return 0.0;
        }

        String lowerDesc = description.toLowerCase();
        String[] descWords = lowerDesc.split("\\s+");
        Set<String> descWordSet = Arrays.stream(descWords).collect(Collectors.toSet());

        // Calculate Jaccard similarity
        Set<String> keywordSet = keywords.stream().map(String::toLowerCase).collect(Collectors.toSet());

        Set<String> intersection = new HashSet<>(descWordSet);
        intersection.retainAll(keywordSet);

        Set<String> union = new HashSet<>(descWordSet);
        union.addAll(keywordSet);

        if (union.isEmpty()) {
            return 0.0;
        }

        return (double) intersection.size() / union.size();
    }
}