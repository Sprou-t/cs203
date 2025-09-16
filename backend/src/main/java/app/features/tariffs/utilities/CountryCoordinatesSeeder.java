package app.features.tariffs.utilities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import app.features.tariffs.services.GeocodingService;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Utility class to pre-cache country coordinates for freight calculation
 * This is now using the Google Maps API via GeocodingService
 */
@Configuration
public class CountryCoordinatesSeeder {
    
    private static final Logger logger = LoggerFactory.getLogger(CountryCoordinatesSeeder.class);
    
    /**
     * This Bean will run at application startup to pre-cache common country coordinates
     * Only runs in development and production profiles
     */
    @Bean
    @Profile({"dev", "prod"})
    public CommandLineRunner seedCountryCoordinates(GeocodingService geocodingService) {
        return args -> {
            logger.info("Pre-caching common country coordinates...");
            
            // List of common country ISO3 codes to pre-cache
            String[] commonCountries = {
                "USA", "CAN", "MEX", "CHN", "JPN", "KOR", "GBR", "DEU", 
                "FRA", "ITA", "ESP", "AUS", "NZL", "BRA", "ARG", "IND", 
                "RUS", "ZAF", "SGP", "MYS"
            };
            
            int cachedCount = 0;
            
            // Pre-cache common countries
            for (String iso3 : commonCountries) {
                try {
                    Optional<double[]> coordinates = geocodingService.getCountryCoordinates(iso3);
                    if (coordinates.isPresent()) {
                        cachedCount++;
                    }
                } catch (Exception e) {
                    logger.warn("Failed to pre-cache coordinates for country {}: {}", iso3, e.getMessage());
                }
            }
            
            logger.info("Pre-cached coordinates for {} countries", cachedCount);
        };
    }
}
