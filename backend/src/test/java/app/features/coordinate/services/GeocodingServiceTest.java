package app.features.coordinate.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;

import app.features.tariffs.entities.Country;
import app.features.tariffs.repositories.CountryRepository;

@ExtendWith(MockitoExtension.class)
public class GeocodingServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private CountryRepository countryRepository;

    private ObjectMapper objectMapper;
    private GeocodingService geocodingService;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        geocodingService = new GeocodingService(restTemplate, objectMapper, countryRepository);

        // Set the API key via reflection
        try {
            java.lang.reflect.Field apiKeyField = GeocodingService.class.getDeclaredField("apiKey");
            apiKeyField.setAccessible(true);
            apiKeyField.set(geocodingService, "test-api-key");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    void testFetchCoordinates_Success() {
        // Arrange
        String iso3 = "USA";
        Country country = new Country();
        country.setIso3(iso3);
        country.setCountry("United States");

        String mockResponse = """
                {
                    "status": "OK",
                    "results": [
                        {
                            "geometry": {
                                "location": {
                                    "lat": 37.09024,
                                    "lng": -95.712891
                                }
                            }
                        }
                    ]
                }
                """;

        when(countryRepository.findByIso3(iso3)).thenReturn(Optional.of(country));
        when(restTemplate.getForObject(anyString(), eq(String.class))).thenReturn(mockResponse);

        // Act
        Optional<double[]> result = geocodingService.fetchCoordinates(iso3);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(37.09024, result.get()[0], 0.0001);
        assertEquals(-95.712891, result.get()[1], 0.0001);
    }

    @Test
    void testFetchCoordinates_CountryNotFound() {
        // Arrange
        String iso3 = "XYZ";
        when(countryRepository.findByIso3(iso3)).thenReturn(Optional.empty());

        // Act
        Optional<double[]> result = geocodingService.fetchCoordinates(iso3);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    void testFetchCoordinates_ApiError() {
        // Arrange
        String iso3 = "USA";
        Country country = new Country();
        country.setIso3(iso3);
        country.setCountry("United States");

        String mockResponse = """
                {
                    "status": "ZERO_RESULTS",
                    "results": []
                }
                """;

        when(countryRepository.findByIso3(iso3)).thenReturn(Optional.of(country));
        when(restTemplate.getForObject(anyString(), eq(String.class))).thenReturn(mockResponse);

        // Act
        Optional<double[]> result = geocodingService.fetchCoordinates(iso3);

        // Assert - Should fall back to default coordinates for USA
        assertTrue(result.isPresent());
        assertEquals(37.09024, result.get()[0], 0.0001);
        assertEquals(-95.712891, result.get()[1], 0.0001);
    }

    @Test
    void testGetDefaultCoordinates_Found() {
        // Arrange
        String iso3 = "USA";

        // Act
        Optional<double[]> result = geocodingService.getDefaultCoordinates(iso3);

        // Assert
        assertTrue(result.isPresent());
        // USA default coordinates
        assertEquals(37.09024, result.get()[0], 0.0001);
        assertEquals(-95.712891, result.get()[1], 0.0001);
    }

    @Test
    void testGetDefaultCoordinates_NotFound() {
        // Arrange
        String iso3 = "XYZ";

        // Act
        Optional<double[]> result = geocodingService.getDefaultCoordinates(iso3);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    void testGetAllDefaultCoordinates() {
        // Act
        Map<String, double[]> result = geocodingService.getAllDefaultCoordinates();

        // Assert
        assertFalse(result.isEmpty());
        assertTrue(result.containsKey("USA"));
        assertTrue(result.containsKey("CHN"));
        assertTrue(result.containsKey("SGP"));

        // Check USA coordinates
        double[] usaCoords = result.get("USA");
        assertEquals(37.09024, usaCoords[0], 0.0001);
        assertEquals(-95.712891, usaCoords[1], 0.0001);
    }
}