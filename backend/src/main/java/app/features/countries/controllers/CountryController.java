package app.features.countries.controllers;

import app.features.countries.dto.CountryDTO;
import app.features.tariffs.repositories.CountryRepository;
import app.utilities.constants.ApiConstants;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping(ApiConstants.BASE_PATH + "/countries")
@CrossOrigin(origins = "http://localhost:3000") // Allow frontend calls
@Tag(name = "Country Data", description = "Access country information and geographic data")
public class CountryController {

    private final CountryRepository countryRepository;

    public CountryController(CountryRepository countryRepository) {
        this.countryRepository = countryRepository;
    }

    @GetMapping
    @Operation(summary = "Get all countries", description = "Retrieve a list of all countries without coordinate data for better performance")
    @ApiResponse(responseCode = "200", description = "List of countries retrieved successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = CountryDTO.class)))
    public List<CountryDTO> getAllCountries() {
        // Use the new method that explicitly avoids loading coordinates
        return countryRepository.findAllByOrderByIso3AscWithoutCoordinates().stream()
                .map(CountryDTO::fromEntityWithoutCoordinates)
                .collect(Collectors.toList());
    } 

    @GetMapping("/{iso3}")
    @Operation(summary = "Get country by ISO3 code", description = "Retrieve a specific country by its ISO3 code without coordinate data")
    @ApiResponse(responseCode = "200", description = "Country found and returned successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = CountryDTO.class)))
    @ApiResponse(responseCode = "404", description = "Country not found")
    public CountryDTO getCountryByIso3(@Parameter(description = "ISO3 country code") @PathVariable String iso3) {
        // Use the new method that explicitly avoids loading coordinates
        return countryRepository.findByIso3WithoutCoordinates(iso3)
                .map(CountryDTO::fromEntityWithoutCoordinates)
                .orElse(null);
    }

    @GetMapping("/{iso3}/with-coordinates")
    @Operation(summary = "Get country with coordinates", description = "Retrieve a specific country by its ISO3 code including coordinate data")
    @ApiResponse(responseCode = "200", description = "Country with coordinates found and returned successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = CountryDTO.class)))
    @ApiResponse(responseCode = "404", description = "Country not found")
    public CountryDTO getCountryByIso3WithCoordinates(
            @Parameter(description = "ISO3 country code") @PathVariable String iso3) {
        return countryRepository.findByIso3(iso3)
                .map(CountryDTO::fromEntity)
                .orElse(null); 
    }

    @GetMapping("/{iso3}")
    @Operation(summary = "Get country by ISO3 code", description = "Retrieve a specific country by its ISO3 code without coordinate data")
    @ApiResponse(responseCode = "200", description = "Country found and returned successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = CountryDTO.class)))
    @ApiResponse(responseCode = "404", description = "Country not found")
    public CountryDTO getCountryByIso3(@Parameter(description = "ISO3 country code") @PathVariable String iso3) {
        // Use the new method that explicitly avoids loading coordinates
        return countryRepository.findByIso3WithoutCoordinates(iso3)
                .map(CountryDTO::fromEntityWithoutCoordinates)
                .orElse(null);
    }

    @GetMapping("/{iso3}/with-coordinates")
    @Operation(summary = "Get country with coordinates", description = "Retrieve a specific country by its ISO3 code including coordinate data")
    @ApiResponse(responseCode = "200", description = "Country with coordinates found and returned successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = CountryDTO.class)))
    @ApiResponse(responseCode = "404", description = "Country not found")
    public CountryDTO getCountryByIso3WithCoordinates(
            @Parameter(description = "ISO3 country code") @PathVariable String iso3) {
        return countryRepository.findByIso3(iso3)
                .map(CountryDTO::fromEntity)
                .orElse(null);
    }

}