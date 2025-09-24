package app.features.coordinate.services;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.features.coordinate.Coordinate;
import app.features.coordinate.CoordinateDTO;
import app.features.coordinate.CoordinateRepository;
import app.features.tariffs.entities.Country;
import app.features.tariffs.repositories.CountryRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class CoordinateService {
    private static final Logger logger = LoggerFactory.getLogger(CoordinateService.class);
    
    private final CoordinateRepository coordinateRepository;
    private final CountryRepository countryRepository;

    public CoordinateService(
            CoordinateRepository coordinateRepository,
            CountryRepository countryRepository) {
        this.coordinateRepository = coordinateRepository;
        this.countryRepository = countryRepository;
    }

    public Optional<CoordinateDTO> getCoordinateByCountryIso3(String iso3) {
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
     * @param iso3 The ISO3 code of the country
     * @param latitude The latitude coordinate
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
            Optional<Coordinate> existingCoord = coordinateRepository.findByCountry(country);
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
