package app.features.coordinate.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import app.features.coordinate.CoordinateDTO;
import app.features.tariffs.entities.Country;
import app.features.tariffs.repositories.CountryRepository;
import app.utilities.constants.ApiConstants;
import jakarta.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Service for geocoding operations using Google Maps API
 * Handles external API interactions for obtaining coordinates
 */
@Service
public class GeocodingService {

    private static final Logger logger = LoggerFactory.getLogger(GeocodingService.class);
    private static final AtomicBoolean seedingCompleted = new AtomicBoolean(false);

    @Value("${GOOGLE_MAPS_API_KEY}")
    private String apiKey;

    @Value("${seed.coordinates.enabled}")
    private boolean seedCoordinatesEnabled;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final CountryRepository countryRepository;
    private final CoordinateService coordinateService;

    // Default coordinates map
    private static final Map<String, double[]> DEFAULT_COORDINATES = new HashMap<>();

    static {
        // Format: {latitude, longitude}
        DEFAULT_COORDINATES.put("USA", new double[] { 37.0902, -95.7129 });
        DEFAULT_COORDINATES.put("CAN", new double[] { 56.1304, -106.3468 });
        DEFAULT_COORDINATES.put("MEX", new double[] { 23.6345, -102.5528 });
        DEFAULT_COORDINATES.put("CHN", new double[] { 35.8617, 104.1954 });
        DEFAULT_COORDINATES.put("JPN", new double[] { 36.2048, 138.2529 });
        DEFAULT_COORDINATES.put("KOR", new double[] { 35.9078, 127.7669 });
        DEFAULT_COORDINATES.put("GBR", new double[] { 55.3781, -3.4360 });
        DEFAULT_COORDINATES.put("DEU", new double[] { 51.1657, 10.4515 });
        DEFAULT_COORDINATES.put("FRA", new double[] { 46.2276, 2.2137 });
        DEFAULT_COORDINATES.put("ITA", new double[] { 41.8719, 12.5674 });
        DEFAULT_COORDINATES.put("ESP", new double[] { 40.4637, -3.7492 });
        DEFAULT_COORDINATES.put("AUS", new double[] { -25.2744, 133.7751 });
        DEFAULT_COORDINATES.put("NZL", new double[] { -40.9006, 174.8860 });
        DEFAULT_COORDINATES.put("BRA", new double[] { -14.2350, -51.9253 });
        DEFAULT_COORDINATES.put("ARG", new double[] { -38.4161, -63.6167 });
        DEFAULT_COORDINATES.put("IND", new double[] { 20.5937, 78.9629 });
        DEFAULT_COORDINATES.put("RUS", new double[] { 61.5240, 105.3188 });
        DEFAULT_COORDINATES.put("ZAF", new double[] { -30.5595, 22.9375 });
        DEFAULT_COORDINATES.put("SGP", new double[] { 1.3521, 103.8198 });
        DEFAULT_COORDINATES.put("MYS", new double[] { 4.2105, 101.9758 });
        DEFAULT_COORDINATES.put("BHS", new double[] { 25.0343, -77.3963 });
    }

    public GeocodingService(
            RestTemplate restTemplate, 
            ObjectMapper objectMapper,
            CountryRepository countryRepository, 
            CoordinateService coordinateService) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.countryRepository = countryRepository;
        this.coordinateService = coordinateService;
    }

    @PostConstruct
    public void init() {
        if (apiKey == null || apiKey.isEmpty()) {
            logger.error("Google Maps API key is not set. Please set the GOOGLE_MAPS_API_KEY environment variable.");
        } else {
            logger.info("Google Maps API key successfully loaded.");
        }

        // Only seed coordinates if explicitly enabled
        if (seedCoordinatesEnabled) {
            logger.info("Coordinate seeding is enabled. Starting seeding process...");
            new Thread(this::seedDefaultCoordinates).start();
        } else {
            logger.info("Coordinate seeding is disabled. Skipping seeding process.");
        }
    }

    /**
     * Seeds default coordinates directly from the DEFAULT_COORDINATES map
     * This happens only once per application startup
     */
    public void seedDefaultCoordinates() {
        // Use AtomicBoolean to ensure this runs only once, even in clustered environments
        if (seedingCompleted.compareAndSet(false, true)) {
            logger.info("Starting to seed default coordinates for countries...");

            try {
                // Get count of existing coordinates
                long existingCount = coordinateService.countCoordinates();
                logger.info("Current coordinates count: {}", existingCount);

                int seededCount = 0;
                int skippedCount = 0;

                // Directly iterate through the DEFAULT_COORDINATES map
                for (Map.Entry<String, double[]> entry : DEFAULT_COORDINATES.entrySet()) {
                    String iso3 = entry.getKey();
                    double[] coords = entry.getValue();
                    
                    // Check if coordinates already exist
                    Optional<CoordinateDTO> existingCoord = coordinateService.getCoordinateByCountryIso3(iso3);
                    
                    if (existingCoord.isEmpty()) {
                        // Save new coordinates using CoordinateService
                        boolean saved = coordinateService.saveCoordinates(iso3, coords[0], coords[1]);
                        if (saved) {
                            seededCount++;
                            logger.debug("Added default coordinates for {}: [{}, {}]", iso3, coords[0], coords[1]);
                        } else {
                            logger.warn("Failed to add default coordinates for {}", iso3);
                        }
                    } else {
                        skippedCount++;
                        logger.debug("Skipped adding coordinates for {} (already exists)", iso3);
                    }
                }

                logger.info(
                        "Completed coordinate seeding. Added {} default coordinates. {} countries already had coordinates.",
                        seededCount, skippedCount);

            } catch (Exception e) {
                logger.error("Error during coordinate seeding", e);
                // Don't reset the flag since we might have partially completed
            }
        } else {
            logger.debug("Coordinate seeding already completed, skipping");
        }
    }

    /**
     * Get coordinates for a country by its ISO3 code
     * Returns a DTO for API responses
     * 
     * @param iso3 The ISO3 code of the country
     * @return Optional CoordinateDTO if coordinates can be found or created
     */
    public Optional<CoordinateDTO> getCountryCoordinatesByIso3(String iso3) {
        // First check if coordinates already exist in the database
        Optional<CoordinateDTO> existingCoord = coordinateService.getCoordinateByCountryIso3(iso3);
        if (existingCoord.isPresent()) {
            return existingCoord;
        }

        // If not in database, try to geocode and create them
        Optional<double[]> newCoordinates = geocodeCountryByIso3(iso3);
        if (newCoordinates.isPresent()) {
            double[] coords = newCoordinates.get();
            // Save the coordinates to database
            boolean saved = coordinateService.saveCoordinates(iso3, coords[0], coords[1]);
            if (saved) {
                // Return the newly created coordinates as DTO
                return coordinateService.getCoordinateByCountryIso3(iso3);
            }
        }
        
        return Optional.empty();
    }

    /**
     * Fetch coordinates if already cached in the database or defined in the
     * default map, without attempting to persist anything.
     */
    public Optional<CoordinateDTO> getCachedCoordinateByIso3(String iso3) {
        Optional<CoordinateDTO> existing = coordinateService.getCoordinateByCountryIso3(iso3);
        if (existing.isPresent()) {
            return existing;
        }

        double[] defaults = DEFAULT_COORDINATES.get(iso3 != null ? iso3.toUpperCase() : null);
        if (defaults != null) {
            return Optional.of(CoordinateDTO.fromValues(defaults[0], defaults[1]));
        }

        return Optional.empty();
    }

    /**
     * Geocode a country by its ISO3 code using Google Maps API
     * 
     * @param iso3 The ISO3 code of the country
     * @return Optional array with [latitude, longitude] if successful
     */
    private Optional<double[]> geocodeCountryByIso3(String iso3) {
        // Get country details first
        Optional<Country> countryOptional = countryRepository.findByIso3(iso3);
        if (countryOptional.isEmpty()) {
            logger.warn("Country with ISO3 code {} not found", iso3);
            return Optional.empty();
        }

        Country country = countryOptional.get();
        
        // Skip API calls if no API key is provided
        if (apiKey == null || apiKey.isEmpty()) {
            logger.warn("Google Maps API key is not set. Using default coordinates for: {}", iso3);
            return getDefaultCoordinates(iso3);
        }

        try {
            String countryName = country.getCountry();
            // Encode country name to handle spaces and special characters
            String encodedCountryName = countryName.replace(" ", "+");

            // Build the request URL with the country code and API key
            String url = ApiConstants.GEOCODING_API_URL + "?address=" + encodedCountryName + "&key=" + apiKey;
            logger.info("Making Geocoding request for country {} : {}", countryName, url.replace(apiKey, "[REDACTED]"));

            // Make the API call
            String response = restTemplate.getForObject(url, String.class);

            // Extract coordinates from the response
            Optional<double[]> extractedCoordinates = extractCoordinatesFromResponse(response);

            if (extractedCoordinates.isPresent()) {
                logger.info("Successfully geocoded country {}: [{}, {}]", 
                    countryName, 
                    extractedCoordinates.get()[0],
                    extractedCoordinates.get()[1]);
                return extractedCoordinates;
            } else {
                logger.warn("Failed to geocode country with ISO3 code: {}. Could not extract coordinates.", iso3);
            }
        } catch (Exception e) {
            logger.error("Error geocoding country with ISO3 code: {}", iso3, e);
        }

        // Fallback to default coordinates
        return getDefaultCoordinates(iso3);
    }

    /**
     * Get default coordinates for a country
     * 
     * @param iso3 The ISO3 code of the country
     * @return Optional array with [latitude, longitude] if default coordinates exist
     */
    private Optional<double[]> getDefaultCoordinates(String iso3) {
        double[] defaultCoords = DEFAULT_COORDINATES.get(iso3);
        if (defaultCoords != null) {
            logger.info("Using default coordinates for {}: [{}, {}]", iso3, defaultCoords[0], defaultCoords[1]);
            return Optional.of(defaultCoords);
        }
        logger.warn("No default coordinates found for country: {}", iso3);
        return Optional.empty();
    }

    /**
     * Extract coordinates from Google Maps Geocoding API response
     * 
     * @param response The JSON response from Google Maps API
     * @return Optional array with [latitude, longitude] if found
     */
    private Optional<double[]> extractCoordinatesFromResponse(String response) {
        try {
            JsonNode root = objectMapper.readTree(response);
            String status = root.path("status").asText();

            if ("OK".equals(status) && root.path("results").isArray() && root.path("results").size() > 0) {
                JsonNode location = root.path("results").path(0).path("geometry").path("location");
                double lat = location.path("lat").asDouble();
                double lng = location.path("lng").asDouble();

                if (lat != 0 || lng != 0) {  // Basic validation
                    return Optional.of(new double[] { lat, lng });
                }
            } else {
                logger.warn("Invalid response from geocoding API: {}", status);
            }
        } catch (Exception e) {
            logger.error("Error parsing geocoding response: {}", e.getMessage(), e);
        }

        return Optional.empty();
    }
}
