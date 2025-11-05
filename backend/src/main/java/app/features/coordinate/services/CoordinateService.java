package app.features.coordinate.services;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.features.coordinate.Coordinate;
import app.features.coordinate.CoordinateDTO;
import app.features.coordinate.CoordinateRepository;
import app.features.tariffs.entities.Country;
import app.features.tariffs.repositories.CountryRepository;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main service for managing country coordinates.
 * This is the primary entry point for all coordinate-related operations.
 * Uses GeocodingService as a complementary provider for fetching coordinates
 * from external APIs.
 */
@Service
public class CoordinateService {
    private static final Logger logger = LoggerFactory.getLogger(CoordinateService.class);
    private static final AtomicBoolean seedingCompleted = new AtomicBoolean(false);

    private final CoordinateRepository coordinateRepository;
    private final CountryRepository countryRepository;
    private final GeocodingService geocodingService;

    @Value("${seed.coordinates.enabled:false}")
    private boolean seedCoordinatesEnabled;

    public CoordinateService(
            CoordinateRepository coordinateRepository,
            CountryRepository countryRepository,
            GeocodingService geocodingService) {
        this.coordinateRepository = coordinateRepository;
        this.countryRepository = countryRepository;
        this.geocodingService = geocodingService;
    }

    @PostConstruct
    public void init() {
        // Only seed coordinates if explicitly enabled
        if (seedCoordinatesEnabled) {
            logger.info("Coordinate seeding is enabled. Starting seeding process...");
            new Thread(this::seedDefaultCoordinates).start();
        } else {
            logger.info("Coordinate seeding is disabled. Skipping seeding process.");
        }
    }

    /**
     * Seeds default coordinates from the GeocodingService's default map.
     * This happens only once per application startup.
     */
    private void seedDefaultCoordinates() {
        // Use AtomicBoolean to ensure this runs only once
        if (seedingCompleted.compareAndSet(false, true)) {
            logger.info("Starting to seed default coordinates for countries...");

            try {
                // Get count of existing coordinates
                long existingCount = coordinateRepository.count();
                logger.info("Current coordinates count: {}", existingCount);

                int seededCount = 0;
                int skippedCount = 0;

                // Get all default coordinates from GeocodingService
                Map<String, double[]> defaultCoordinates = geocodingService.getAllDefaultCoordinates();

                for (Map.Entry<String, double[]> entry : defaultCoordinates.entrySet()) {
                    String iso3 = entry.getKey();
                    double[] coords = entry.getValue();

                    // Check if coordinates already exist (database only)
                    Optional<CoordinateDTO> existingCoord = getCoordinateFromDatabaseOnly(iso3);

                    if (existingCoord.isEmpty()) {
                        // Save new coordinates
                        boolean saved = saveCoordinates(iso3, coords[0], coords[1]);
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
            }
        } else {
            logger.debug("Coordinate seeding already completed, skipping");
        }
    }

    /**
     * Get coordinate for a country by its ISO3 code.
     * If coordinates are not found in the database, attempts to fetch them
     * from Google Maps API and save them.
     * 
     * @param iso3 The ISO3 code of the country
     * @return Optional CoordinateDTO if found or successfully fetched
     */
    public Optional<CoordinateDTO> getCoordinateByCountryIso3(String iso3) {
        // First try to get from database
        Optional<CoordinateDTO> existingCoord = coordinateRepository.findByCountry_Iso3(iso3)
                .map(CoordinateDTO::fromEntity);

        if (existingCoord.isPresent()) {
            return existingCoord;
        }

        // If not found, try to fetch from geocoding service and save
        logger.info("Coordinates not found for {}, attempting to fetch from geocoding service...", iso3);
        Optional<double[]> geocodedCoords = geocodingService.fetchCoordinates(iso3);

        if (geocodedCoords.isPresent()) {
            double[] coords = geocodedCoords.get();
            boolean saved = saveCoordinates(iso3, coords[0], coords[1]);

            if (saved) {
                logger.info("Successfully fetched and saved coordinates for {}", iso3);
                // Fetch the newly saved coordinates
                return coordinateRepository.findByCountry_Iso3(iso3)
                        .map(CoordinateDTO::fromEntity);
            }
        }

        logger.warn("Could not fetch or save coordinates for {}", iso3);
        return Optional.empty();
    }

    /**
     * Get coordinate from database only, without attempting to geocode.
     * Used internally to avoid triggering geocoding in certain scenarios.
     * 
     * @param iso3 The ISO3 code of the country
     * @return Optional CoordinateDTO if found in database
     */
    public Optional<CoordinateDTO> getCoordinateFromDatabaseOnly(String iso3) {
        return coordinateRepository.findByCountry_Iso3(iso3)
                .map(CoordinateDTO::fromEntity);
    }

    public long countCoordinates() {
        return coordinateRepository.count();
    }

    /**
     * Get coordinate for a country by its ID
     * 
     * @param countryId The ID of the country
     * @return Optional CoordinateDTO if found
     */
    public Optional<CoordinateDTO> getCoordinateByCountryId(Long countryId) {
        return coordinateRepository.findByCountryId(countryId)
                .map(CoordinateDTO::fromEntity);
    }

    /**
     * Save coordinates for a country by its ISO3 code
     * 
     * @param iso3      The ISO3 code of the country
     * @param latitude  The latitude coordinate
     * @param longitude The longitude coordinate
     * @return true if saved successfully, false otherwise
     */
    @Transactional
    public boolean saveCoordinates(String iso3, double latitude, double longitude) {
        try {
            // Find the country first
            Optional<Country> countryOpt = countryRepository.findByIso3(iso3);
            if (countryOpt.isEmpty()) {
                logger.warn("Cannot save coordinates: Country with ISO3 code {} not found", iso3);
                return false;
            }

            Country country = countryOpt.get();

            // Check if coordinates already exist for this country
            // Use findByCountry_Iso3 to avoid lazy loading issues
            Optional<Coordinate> existingCoord = coordinateRepository.findByCountry_Iso3(iso3);
            if (existingCoord.isPresent()) {
                // Update existing coordinates
                Coordinate coordinate = existingCoord.get();
                coordinate.setLatitude(latitude);
                coordinate.setLongitude(longitude);
                coordinateRepository.save(coordinate);
                logger.info("Updated coordinates for {} to [{}, {}]", iso3, latitude, longitude);
            } else {
                // Create new coordinates
                Coordinate coordinate = new Coordinate(country, latitude, longitude);
                coordinateRepository.save(coordinate);
                logger.info("Saved new coordinates for {} to [{}, {}]", iso3, latitude, longitude);
            }

            return true;
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            // Handle unique constraint violation - coordinates might already exist
            logger.warn(
                    "Coordinate already exists for {} (caught duplicate key exception), attempting to update instead",
                    iso3);
            try {
                Optional<Coordinate> existingCoord = coordinateRepository.findByCountry_Iso3(iso3);
                if (existingCoord.isPresent()) {
                    Coordinate coordinate = existingCoord.get();
                    coordinate.setLatitude(latitude);
                    coordinate.setLongitude(longitude);
                    coordinateRepository.save(coordinate);
                    logger.info("Successfully updated coordinates for {} after duplicate key error", iso3);
                    return true;
                }
            } catch (Exception retryException) {
                logger.error("Failed to update coordinates for {} after duplicate key error", iso3, retryException);
            }
            return false;
        } catch (Exception e) {
            logger.error("Error saving coordinates for {}", iso3, e);
            return false;
        }
    }

    /**
     * Delete coordinates for a country by its ISO3 code
     * 
     * @param iso3 The ISO3 code of the country
     * @return true if deleted successfully, false if not found or error occurred
     */
    @Transactional
    public boolean deleteCoordinatesByCountryIso3(String iso3) {
        try {
            Optional<Coordinate> coordinateOpt = coordinateRepository.findByCountry_Iso3(iso3);
            if (coordinateOpt.isPresent()) {
                coordinateRepository.delete(coordinateOpt.get());
                logger.info("Deleted coordinates for {}", iso3);
                return true;
            } else {
                logger.warn("No coordinates found for {} to delete", iso3);
                return false;
            }
        } catch (Exception e) {
            logger.error("Error deleting coordinates for {}", iso3, e);
            return false;
        }
    }
}
