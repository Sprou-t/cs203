package app.features.coordinate.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import app.features.coordinate.Coordinate;
import app.features.coordinate.CoordinateRepository;
import app.features.tariffs.entities.Country;
import app.features.tariffs.repositories.CountryRepository;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Service for geocoding operations using Google Maps API
 * Stores and retrieves coordinates using the Coordinate entity
 */
@Service
public class GeocodingService {

    private static final Logger logger = LoggerFactory.getLogger(GeocodingService.class);
    private static final AtomicBoolean seedingCompleted = new AtomicBoolean(false);

    @Value("${GOOGLE_MAPS_API_KEY}")
    private String apiKey;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final CountryRepository countryRepository;
    private final CoordinateRepository coordinateRepository;

    // Base URL for Google Maps Geocoding API
    private static final String GEOCODING_API_URL = "https://maps.googleapis.com/maps/api/geocode/json";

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
    }

    public GeocodingService(RestTemplate restTemplate, ObjectMapper objectMapper,
            CountryRepository countryRepository, CoordinateRepository coordinateRepository) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.countryRepository = countryRepository;
        this.coordinateRepository = coordinateRepository;
    }

    @Value("${seed.coordinates.enabled}")
    private boolean seedCoordinatesEnabled;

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
    @Transactional
    public void seedDefaultCoordinates() {
        // Use AtomicBoolean to ensure this runs only once, even in clustered
        // environments
        if (seedingCompleted.compareAndSet(false, true)) {
            logger.info("Starting to seed default coordinates for countries...");

            try {
                // Get count of existing coordinates
                long existingCount = coordinateRepository.count();
                logger.info("Current coordinates count: {}", existingCount);

                int seededCount = 0;
                int skippedCount = 0;

                // Directly iterate through the DEFAULT_COORDINATES map
                for (Map.Entry<String, double[]> entry : DEFAULT_COORDINATES.entrySet()) {
                    String iso3 = entry.getKey();
                    double[] coords = entry.getValue();

                    // Find the country by ISO3 code
                    Optional<Country> countryOpt = countryRepository.findByIso3(iso3);
                    if (countryOpt.isEmpty()) {
                        logger.warn("Country with ISO3 code {} not found in database, skipping", iso3);
                        continue;
                    }

                    Country country = countryOpt.get();

                    // Check if coordinates already exist for this country
                    Optional<Coordinate> existingCoord = coordinateRepository.findByCountry(country);
                    if (existingCoord.isPresent()) {
                        skippedCount++;
                        continue; // Skip if already exists
                    }

                    // Create and save new coordinate
                    Coordinate coordinate = new Coordinate(country, coords[0], coords[1]);
                    coordinateRepository.save(coordinate);
                    seededCount++;

                    // Log progress in batches to avoid excessive logging
                    if (seededCount % 10 == 0) {
                        logger.info("Seeded coordinates for {} countries so far", seededCount);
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
     * Get coordinates for a country by its ISO3 code directly
     * Optimized version that doesn't require loading the full Country entity
     * 
     * @param iso3 The ISO3 code of the country
     * @return Optional array with [latitude, longitude] if found
     */
    public Optional<double[]> getCountryCoordinatesByIso3(String iso3) {
        // Check database first
        Optional<Coordinate> storedCoordinate = coordinateRepository.findByCountry_Iso3(iso3);
        if (storedCoordinate.isPresent()) {
            Coordinate coordinate = storedCoordinate.get();
            double[] coordinates = new double[] { coordinate.getLatitude(), coordinate.getLongitude() };
            logger.debug("Found coordinates for {} in database: [{}, {}]", iso3, coordinates[0], coordinates[1]);
            return Optional.of(coordinates);
        }

        // If not found in database, need to get the country details first
        Optional<Country> countryOptional = countryRepository.findByIso3(iso3);
        if (countryOptional.isEmpty()) {
            logger.warn("Country with ISO3 code {} not found", iso3);
            return Optional.empty();
        }

        Country country = countryOptional.get();

        // Now try to get or create coordinates
        return getOrCreateCoordinates(country);
    }

    /**
     * Get or create coordinates for a country
     * Private helper method to avoid code duplication
     */
    private Optional<double[]> getOrCreateCoordinates(Country country) {
        // Skip API calls if no API key is provided
        if (apiKey == null || apiKey.isEmpty()) {
            logger.warn("Google Maps API key is not set. Skipping API call for country: {}", country.getIso3());
            return saveAndReturnDefaultCoordinates(country);
        }

        try {
            String countryName = country.getName();
            // Encode country name to handle spaces and special characters
            String encodedCountryName = countryName.replace(" ", "+");

            // Build the request URL with the country code and API key
            String url = GEOCODING_API_URL + "?address=" + encodedCountryName + "&key=" + apiKey;
            logger.info("Making Geocoding request for country {} : {}", countryName, url.replace(apiKey, "[REDACTED]"));

            // Make the API call
            String response = restTemplate.getForObject(url, String.class);

            // Extract coordinates from the response
            Optional<double[]> extractedCoordinates = extractCoordinatesFromResponse(response);

            if (extractedCoordinates.isPresent()) {
                double[] coordinates = extractedCoordinates.get();

                // Store in database
                saveCoordinatesToDatabase(country, coordinates[0], coordinates[1]);

                logger.info("Successfully geocoded country {}: [{}, {}]", countryName, coordinates[0], coordinates[1]);

                return extractedCoordinates;
            } else {
                logger.warn("Failed to geocode country with ISO3 code: {}. Could not extract coordinates.",
                        country.getIso3());
            }
        } catch (Exception e) {
            logger.error("Error geocoding country with ISO3 code: {}", country.getIso3(), e);
        }

        // Fallback to default coordinates based on country
        return saveAndReturnDefaultCoordinates(country);
    }

    /**
     * Get coordinates for a country entity
     * Uses database to minimize API calls
     * 
     * @param country The country entity
     * @return Optional array with [latitude, longitude] if found
     */
    public Optional<double[]> getCountryCoordinates(Country country) {
        // Check database first
        Optional<Coordinate> storedCoordinate = coordinateRepository.findByCountry(country);
        if (storedCoordinate.isPresent()) {
            Coordinate coordinate = storedCoordinate.get();
            double[] coordinates = new double[] { coordinate.getLatitude(), coordinate.getLongitude() };
            logger.debug("Found coordinates for {} in database: [{}, {}]", country.getIso3(), coordinates[0],
                    coordinates[1]);
            return Optional.of(coordinates);
        }

        return getOrCreateCoordinates(country);
    }

    /**
     * Saves coordinates to database and returns them
     * 
     * @param country   The country entity
     * @param latitude  The latitude coordinate
     * @param longitude The longitude coordinate
     */
    private void saveCoordinatesToDatabase(Country country, double latitude, double longitude) {
        try {
            Coordinate coordinate = new Coordinate(country, latitude, longitude);
            coordinateRepository.save(coordinate);
            logger.info("Saved coordinates for {} to database: [{}, {}]", country.getName(), latitude, longitude);
        } catch (Exception e) {
            logger.error("Failed to save coordinates for {} to database", country.getName(), e);
        }
    }

    /**
     * Saves default coordinates to database and returns them
     * Used as a fallback when the API fails
     * 
     * @param country The country entity
     * @return Optional array with [latitude, longitude] if default coordinates
     *         exist
     */
    private Optional<double[]> saveAndReturnDefaultCoordinates(Country country) {
        double[] defaultCoords = DEFAULT_COORDINATES.get(country.getIso3());
        if (defaultCoords != null) {
            saveCoordinatesToDatabase(country, defaultCoords[0], defaultCoords[1]);
            return Optional.of(defaultCoords);
        }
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

                if (!location.isMissingNode()) {
                    double lat = location.path("lat").asDouble();
                    double lng = location.path("lng").asDouble();

                    logger.debug("Extracted coordinates: [{}, {}]", lat, lng);
                    return Optional.of(new double[] { lat, lng });
                } else {
                    logger.warn("Location information missing in geocoding response");
                }
            } else {
                logger.warn("Failed to geocode. Status: {}", status);
            }
        } catch (Exception e) {
            logger.error("Error parsing geocoding response: {}", e.getMessage(), e);
        }

        return Optional.empty();
    }
}
