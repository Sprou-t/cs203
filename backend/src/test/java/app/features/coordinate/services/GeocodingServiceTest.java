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

    @Test
    void testFetchCoordinates_ApiReturnsEmptyResults() {
        String iso3 = "GBR";
        Country country = new Country();
        country.setIso3(iso3);
        country.setCountry("United Kingdom");

        String mockResponse = """
                {
                    "status": "OK",
                    "results": []
                }
                """;

        when(countryRepository.findByIso3(iso3)).thenReturn(Optional.of(country));
        when(restTemplate.getForObject(anyString(), eq(String.class))).thenReturn(mockResponse);

        Optional<double[]> result = geocodingService.fetchCoordinates(iso3);

        assertTrue(result.isPresent());
    }

    @Test
    void testFetchCoordinates_ApiThrowsException() {
        String iso3 = "DEU";
        Country country = new Country();
        country.setIso3(iso3);
        country.setCountry("Germany");

        when(countryRepository.findByIso3(iso3)).thenReturn(Optional.of(country));
        when(restTemplate.getForObject(anyString(), eq(String.class)))
                .thenThrow(new RuntimeException("API Error"));

        Optional<double[]> result = geocodingService.fetchCoordinates(iso3);

        assertTrue(result.isPresent());
    }

    @Test
    void testFetchCoordinates_InvalidJsonResponse() {
        String iso3 = "FRA";
        Country country = new Country();
        country.setIso3(iso3);
        country.setCountry("France");

        String mockResponse = "Invalid JSON";

        when(countryRepository.findByIso3(iso3)).thenReturn(Optional.of(country));
        when(restTemplate.getForObject(anyString(), eq(String.class))).thenReturn(mockResponse);

        Optional<double[]> result = geocodingService.fetchCoordinates(iso3);

        assertTrue(result.isPresent());
    }

    @Test
    void testGetDefaultCoordinates_China() {
        String iso3 = "CHN";

        Optional<double[]> result = geocodingService.getDefaultCoordinates(iso3);

        assertTrue(result.isPresent());
        assertEquals(35.86166, result.get()[0], 0.0001);
        assertEquals(104.195397, result.get()[1], 0.0001);
    }

    @Test
    void testGetDefaultCoordinates_Singapore() {
        String iso3 = "SGP";

        Optional<double[]> result = geocodingService.getDefaultCoordinates(iso3);

        assertTrue(result.isPresent());
        assertEquals(1.352083, result.get()[0], 0.0001);
        assertEquals(103.819836, result.get()[1], 0.0001);
    }

    @Test
    void testGetDefaultCoordinates_Germany() {
        String iso3 = "DEU";

        Optional<double[]> result = geocodingService.getDefaultCoordinates(iso3);

        assertTrue(result.isPresent());
        assertEquals(51.165691, result.get()[0], 0.0001);
        assertEquals(10.451526, result.get()[1], 0.0001);
    }

    @Test
    void testGetDefaultCoordinates_Japan() {
        String iso3 = "JPN";

        Optional<double[]> result = geocodingService.getDefaultCoordinates(iso3);

        assertTrue(result.isPresent());
        assertEquals(36.204824, result.get()[0], 0.0001);
        assertEquals(138.252924, result.get()[1], 0.0001);
    }

    @Test
    void testGetDefaultCoordinates_UnitedKingdom() {
        String iso3 = "GBR";

        Optional<double[]> result = geocodingService.getDefaultCoordinates(iso3);

        assertTrue(result.isPresent());
        assertEquals(55.378051, result.get()[0], 0.0001);
        assertEquals(-3.435973, result.get()[1], 0.0001);
    }

    @Test
    void testGetDefaultCoordinates_CaseInsensitive() {
        String iso3Lower = "usa";

        Optional<double[]> result = geocodingService.getDefaultCoordinates(iso3Lower);

        assertFalse(result.isPresent());
    }

    @Test
    void testGetDefaultCoordinates_NullIso3() {
        Optional<double[]> result = geocodingService.getDefaultCoordinates(null);

        assertFalse(result.isPresent());
    }

    @Test
    void testGetDefaultCoordinates_EmptyIso3() {
        Optional<double[]> result = geocodingService.getDefaultCoordinates("");

        assertFalse(result.isPresent());
    }

    @Test
    void testGetAllDefaultCoordinates_ContainsMultipleCountries() {
        Map<String, double[]> result = geocodingService.getAllDefaultCoordinates();

        assertTrue(result.size() >= 5);
        assertTrue(result.containsKey("USA"));
        assertTrue(result.containsKey("CHN"));
        assertTrue(result.containsKey("GBR"));
        assertTrue(result.containsKey("DEU"));
        assertTrue(result.containsKey("JPN"));
        assertTrue(result.containsKey("SGP"));
    }

    @Test
    void testGetAllDefaultCoordinates_CoordinatesAreValid() {
        Map<String, double[]> result = geocodingService.getAllDefaultCoordinates();

        for (Map.Entry<String, double[]> entry : result.entrySet()) {
            double[] coords = entry.getValue();
            assertTrue(coords[0] >= -90 && coords[0] <= 90, "Latitude should be between -90 and 90");
            assertTrue(coords[1] >= -180 && coords[1] <= 180, "Longitude should be between -180 and 180");
        }
    }

    @Test
    void testFetchCoordinates_SuccessWithValidCoordinates() {
        String iso3 = "AUS";
        Country country = new Country();
        country.setIso3(iso3);
        country.setCountry("Australia");

        String mockResponse = """
                {
                    "status": "OK",
                    "results": [
                        {
                            "geometry": {
                                "location": {
                                    "lat": -25.274398,
                                    "lng": 133.775136
                                }
                            }
                        }
                    ]
                }
                """;

        when(countryRepository.findByIso3(iso3)).thenReturn(Optional.of(country));
        when(restTemplate.getForObject(anyString(), eq(String.class))).thenReturn(mockResponse);

        Optional<double[]> result = geocodingService.fetchCoordinates(iso3);

        assertTrue(result.isPresent());
        assertEquals(-25.274398, result.get()[0], 0.0001);
        assertEquals(133.775136, result.get()[1], 0.0001);
    }

    @Test
    void testFetchCoordinates_RequestDeniedStatus() {
        String iso3 = "CAN";
        Country country = new Country();
        country.setIso3(iso3);
        country.setCountry("Canada");

        String mockResponse = """
                {
                    "status": "REQUEST_DENIED",
                    "results": []
                }
                """;

        when(countryRepository.findByIso3(iso3)).thenReturn(Optional.of(country));
        when(restTemplate.getForObject(anyString(), eq(String.class))).thenReturn(mockResponse);

        Optional<double[]> result = geocodingService.fetchCoordinates(iso3);

        assertTrue(result.isPresent());
    }

    @Test
    void testFetchCoordinates_OverQueryLimitStatus() {
        String iso3 = "IND";
        Country country = new Country();
        country.setIso3(iso3);
        country.setCountry("India");

        String mockResponse = """
                {
                    "status": "OVER_QUERY_LIMIT",
                    "results": []
                }
                """;

        when(countryRepository.findByIso3(iso3)).thenReturn(Optional.of(country));
        when(restTemplate.getForObject(anyString(), eq(String.class))).thenReturn(mockResponse);

        Optional<double[]> result = geocodingService.fetchCoordinates(iso3);

        assertTrue(result.isPresent());
    }
}