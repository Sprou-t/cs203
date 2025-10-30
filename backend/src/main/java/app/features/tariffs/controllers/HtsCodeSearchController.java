package app.features.tariffs.controllers;

import app.features.tariffs.dto.HtsCodeSearchRequest;
import app.features.tariffs.dto.HtsCodeSearchResult;
import app.features.tariffs.services.HtsCodeSearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for AI-powered HTS code classification.
 */
@RestController
@RequestMapping("/api/v1/hts/search")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "HTS Code Search", description = "AI-powered HTS code classification using semantic search")
public class HtsCodeSearchController {

    private final HtsCodeSearchService searchService;

    @PostMapping
    @Operation(summary = "Search for HTS codes by product description", description = "Uses AI-powered semantic search to find the most relevant HTS codes "
            +
            "for a given product description. Returns results ranked by similarity score.", responses = {
                    @ApiResponse(responseCode = "200", description = "Successfully found matching HTS codes", content = @Content(schema = @Schema(implementation = HtsCodeSearchResult.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
                    @ApiResponse(responseCode = "500", description = "Internal server error (e.g., AWS Bedrock unavailable)")
            })
    public ResponseEntity<List<HtsCodeSearchResult>> searchHtsCodes(
            @Valid @RequestBody HtsCodeSearchRequest request) {

        log.info("HTS code search request: method={}, description='{}', country={}, limit={}",
                request.getSearchMethod(),
                request.getProductDescription(),
                request.getCountryCode(),
                request.getLimit());

        List<HtsCodeSearchResult> results = switch (request.getSearchMethod()) {
            case VECTOR -> searchService.searchByDescription(
                    request.getProductDescription(),
                    request.getCountryCode(),
                    request.getLimit());
            case HYBRID -> searchService.hybridSearch(
                    request.getProductDescription(),
                    request.getCountryCode(),
                    request.getLimit());
            case FULLTEXT -> searchService.fullTextSearch(
                    request.getProductDescription(),
                    request.getCountryCode(),
                    request.getLimit());
        };

        log.info("Returning {} HTS code results", results.size());

        return ResponseEntity.ok(results);
    }

    @GetMapping("/simple")
    @Operation(summary = "Simple HTS code search (GET request)", description = "Simplified endpoint for quick searches using query parameters. "
            +
            "Uses hybrid search method by default.")
    public ResponseEntity<List<HtsCodeSearchResult>> simpleSearch(
            @RequestParam String query,
            @RequestParam(required = false) String country,
            @RequestParam(defaultValue = "10") Integer limit) {

        HtsCodeSearchRequest request = HtsCodeSearchRequest.builder()
                .productDescription(query)
                .countryCode(country)
                .limit(Math.min(limit, 50)) // Cap at 50
                .searchMethod(HtsCodeSearchRequest.SearchMethod.HYBRID)
                .build();

        List<HtsCodeSearchResult> results = searchService.hybridSearch(
                request.getProductDescription(),
                request.getCountryCode(),
                request.getLimit());

        return ResponseEntity.ok(results);
    }
}
