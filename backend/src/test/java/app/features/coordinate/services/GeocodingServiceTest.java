package app.features.coordinate.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;

import app.features.coordinate.Coordinate;
import app.features.coordinate.CoordinateRepository;
import app.features.tariffs.entities.Country;
import app.features.tariffs.repositories.CountryRepository;

@ExtendWith(MockitoExtension.class)
public class GeocodingServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private CountryRepository countryRepository;

    @Mock
    private CoordinateRepository coordinateRepository;

    private ObjectMapper objectMapper;
    private GeocodingService geocodingService;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        geocodingService = new GeocodingService(restTemplate, objectMapper, countryRepository, coordinateRepository);
        
        // Set the API key and seeding flag via reflection
        try {
            java.lang.reflect.Field apiKeyField = GeocodingService.class.getDeclaredField("apiKey");
            apiKeyField.setAccessible(true);
            apiKeyField.set(geocodingService, "test-api-key");
            
            java.lang.reflect.Field seedEnabledField = GeocodingService.class.getDeclaredField("seedCoordinatesEnabled");
            seedEnabledField.setAccessible(true);
            seedEnabledField.set(geocodingService, false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    void testGetCountryCoordinatesByIso3_ExistingInDatabase() {
        // Arrange
        String iso3 = "USA";
        Country country = new Country();
        country.setIso3(iso3);
        country.setName("United States");

        Coordinate coordinate = new Coordinate(country, 37.0902, -95.7129);

        when(coordinateRepository.findByCountry_Iso3(iso3)).thenReturn(Optional.of(coordinate));

        // Act
        Optional<double[]> result = geocodingService.getCountryCoordinatesByIso3(iso3);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(37.0902, result.get()[0], 0.0001);
        assertEquals(-95.7129, result.get()[1], 0.0001);
    }

    @Test
    void testGetCountryCoordinatesByIso3_NotExistingInDatabase_UseDefaultCoordinates() {
        // Arrange
        String iso3 = "USA";
        Country country = new Country();
        country.setIso3(iso3);
        country.setName("United States");

        when(coordinateRepository.findByCountry_Iso3(iso3)).thenReturn(Optional.empty());
        when(countryRepository.findByIso3(iso3)).thenReturn(Optional.of(country));
        when(coordinateRepository.save(any(Coordinate.class))).thenReturn(new Coordinate());

        // Act
        Optional<double[]> result = geocodingService.getCountryCoordinatesByIso3(iso3);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(37.0902, result.get()[0], 0.0001);
        assertEquals(-95.7129, result.get()[1], 0.0001);
    }
}