package app.features.tariffs.services;

import app.features.tariffs.dto.HtsSuggestionRequest;
import app.features.tariffs.dto.HtsSuggestionResponse;
import app.features.tariffs.dto.HtsSuggestionResponse.HtsSuggestion;
import app.features.tariffs.entities.HtsCode;
import app.features.tariffs.repositories.HtsCodeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true, timeout = 5) // 5 second timeout to prevent expensive queries
public class HtsSuggestionService {

    private final HtsCodeRepository htsCodeRepository;

    public HtsSuggestionService(HtsCodeRepository htsCodeRepository) {
        this.htsCodeRepository = htsCodeRepository;
    }

    public HtsSuggestionResponse suggestHtsCodes(HtsSuggestionRequest request) {
        // Defensive null checks
        if (request.getProductName() == null || request.getDestinationCountry() == null) {
            return new HtsSuggestionResponse(new ArrayList<>());
        }

        String productName = request.getProductName().trim();
        String countryCode = request.getDestinationCountry().toUpperCase();
        int limit = request.getLimit() != null ? request.getLimit() : 10;

        // Smart search: try full-text search first, fallback to LIKE if no results
        List<HtsCode> matches = htsCodeRepository.findByBriefDescriptionContainingIgnoreCaseAndCountryCode(
            productName, countryCode
        );

        // If full-text search returns no results, try fallback LIKE search
        if (matches.isEmpty()) {
            matches = htsCodeRepository.findByBriefDescriptionLikeAndCountryCode(
                productName, countryCode
            );
        }

        // Convert to suggestions and limit results
        List<HtsSuggestion> suggestions = matches.stream()
            .limit(limit)
            .map(hts -> new HtsSuggestion(
                hts.getHtsCode(),
                hts.getBriefDescription(),
                100, // Simple scoring - all matches get same score
                "Product name match",
                countryCode
            ))
            .collect(Collectors.toList());

        return new HtsSuggestionResponse(suggestions);
    }

}