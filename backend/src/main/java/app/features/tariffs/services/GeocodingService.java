package app.features.tariffs.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import app.features.tariffs.entities.Country;
import app.features.tariffs.repositories.CountryRepository;
import jakarta.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service for geocoding operations using Google Maps API
 */
@Service
public class GeocodingService {
    
    private static final Logger logger = LoggerFactory.getLogger(GeocodingService.class);
    
    @Value("${GOOGLE_MAPS_API_KEY}")
    private String apiKey;
    
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final CountryRepository countryRepository;
    
    // In-memory cache for coordinates to minimize API calls
    private final Map<String, double[]> coordinatesCache = new ConcurrentHashMap<>();
    
    // Base URL for Google Maps Geocoding API
    private static final String GEOCODING_API_URL = "https://maps.googleapis.com/maps/api/geocode/json";
    
    public GeocodingService(RestTemplate restTemplate, ObjectMapper objectMapper, CountryRepository countryRepository) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.countryRepository = countryRepository;
    }

    @PostConstruct
    public void init() {
        if (apiKey == null || apiKey.isEmpty()) {
            logger.error("Google Maps API key is not set. Please set the GOOGLE_MAPS_API_KEY environment variable.");
        } else {
            logger.info("Google Maps API key successfully loaded.");
        }
    }
    
    /**
     * Get coordinates for a country by its ISO3 code
     * Uses cache to minimize API calls
     * 
     * @param iso3 The ISO3 country code
     * @return Optional array with [latitude, longitude] if found
     */
    @Cacheable("countryCoordinates")
    public Optional<double[]> getCountryCoordinates(String iso3) {
        // Check cache first
        if (coordinatesCache.containsKey(iso3)) {
            return Optional.of(coordinatesCache.get(iso3));
        }

        // skip api calls if no api key is provided
        if (apiKey == null || apiKey.isEmpty()) {
            logger.warn("Google Maps API key is not set. Skipping API call for country: {}", iso3);
            return Optional.ofNullable(getDefaultCoordinates(iso3));
        }
        
        try {
            String countryName = getCountryName(iso3);
            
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
                
                // Store in cache
                coordinatesCache.put(iso3, coordinates);
                
                logger.info("Successfully geocoded country {}: [{}, {}]", countryName, coordinates[0], coordinates[1]);
                
                return extractedCoordinates;
            } else {
                logger.warn("Failed to geocode country with ISO3 code: {}. Could not extract coordinates.", iso3);
            }
        } catch (Exception e) {
            logger.error("Error geocoding country with ISO3 code: {}", iso3, e);
        }
        
        // Fallback to default coordinates based on country
        return Optional.ofNullable(getDefaultCoordinates(iso3));
    }
    
    /**
     * Provides default coordinates for common countries
     * Used as a fallback when the API fails
     */
    private double[] getDefaultCoordinates(String iso3) {
        Map<String, double[]> defaultCoordinates = new HashMap<>();
        
        // Format: {latitude, longitude}
        defaultCoordinates.put("USA", new double[]{37.0902, -95.7129});
        defaultCoordinates.put("CAN", new double[]{56.1304, -106.3468});
        defaultCoordinates.put("MEX", new double[]{23.6345, -102.5528});
        defaultCoordinates.put("CHN", new double[]{35.8617, 104.1954});
        defaultCoordinates.put("JPN", new double[]{36.2048, 138.2529});
        defaultCoordinates.put("KOR", new double[]{35.9078, 127.7669});
        defaultCoordinates.put("GBR", new double[]{55.3781, -3.4360});
        defaultCoordinates.put("DEU", new double[]{51.1657, 10.4515});
        defaultCoordinates.put("FRA", new double[]{46.2276, 2.2137});
        defaultCoordinates.put("ITA", new double[]{41.8719, 12.5674});
        defaultCoordinates.put("ESP", new double[]{40.4637, -3.7492});
        defaultCoordinates.put("AUS", new double[]{-25.2744, 133.7751});
        defaultCoordinates.put("NZL", new double[]{-40.9006, 174.8860});
        defaultCoordinates.put("BRA", new double[]{-14.2350, -51.9253});
        defaultCoordinates.put("ARG", new double[]{-38.4161, -63.6167});
        defaultCoordinates.put("IND", new double[]{20.5937, 78.9629});
        defaultCoordinates.put("RUS", new double[]{61.5240, 105.3188});
        defaultCoordinates.put("ZAF", new double[]{-30.5595, 22.9375});
        defaultCoordinates.put("SGP", new double[]{1.3521, 103.8198});
        defaultCoordinates.put("MYS", new double[]{4.2105, 101.9758});
        
        return defaultCoordinates.get(iso3);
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
                    return Optional.of(new double[]{lat, lng});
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
    
    /**
     * Get country name from ISO3 code, first from repository, then from fallback map
     * 
     * @param iso3 The ISO3 country code
     * @return Full country name
     */
    private String getCountryName(String iso3) {
        try {
            // First try to get name from database
            Optional<Country> country = countryRepository.findByIso3(iso3);
            if (country.isPresent()) {
                String name = country.get().getName();
                if (name != null && !name.isEmpty()) {
                    return name;
                }
            }
        } catch (Exception e) {
            logger.warn("Error retrieving country name from repository: {}", e.getMessage());
        }
        
        // Fallback to predefined map
        return getCountryNameFromISO3(iso3);
    }
    
    /**
     * Fallback map of ISO3 codes to country names
     * 
     * @param iso3 The ISO3 country code
     * @return Full country name or the ISO3 code if not found
     */
    private String getCountryNameFromISO3(String iso3) {
        Map<String, String> countryNames = new HashMap<>();
        
        countryNames.put("USA", "United States");
        countryNames.put("CAN", "Canada");
        countryNames.put("MEX", "Mexico");
        countryNames.put("CHN", "China");
        countryNames.put("JPN", "Japan");
        countryNames.put("KOR", "South Korea");
        countryNames.put("GBR", "United Kingdom");
        countryNames.put("DEU", "Germany");
        countryNames.put("FRA", "France");
        countryNames.put("ITA", "Italy");
        countryNames.put("ESP", "Spain");
        countryNames.put("AUS", "Australia");
        countryNames.put("NZL", "New Zealand");
        countryNames.put("BRA", "Brazil");
        countryNames.put("ARG", "Argentina");
        countryNames.put("IND", "India");
        countryNames.put("RUS", "Russia");
        countryNames.put("ZAF", "South Africa");
        countryNames.put("SGP", "Singapore");
        countryNames.put("MYS", "Malaysia");
        
        return countryNames.getOrDefault(iso3, iso3);
    }
}
