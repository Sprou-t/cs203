package app.features.coordinate.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;

import app.features.coordinate.CoordinateDTO;
import app.features.tariffs.entities.Country;
import app.features.tariffs.repositories.CountryRepository;

@ExtendWith(MockitoExtension.class)
public class GeocodingServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private CountryRepository countryRepository;

    @Mock
    private CoordinateService coordinateService;

    private ObjectMapper objectMapper;
    private GeocodingService geocodingService;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        geocodingService = new GeocodingService(restTemplate, objectMapper, countryRepository, coordinateService);
        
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
        CoordinateDTO coordinateDTO = new CoordinateDTO();
        coordinateDTO.setLatitude(37.0902);
        coordinateDTO.setLongitude(-95.7129);


        when(coordinateService.getCoordinateByCountryIso3(iso3)).thenReturn(Optional.of(coordinateDTO));

        // Act
        Optional<CoordinateDTO> result = geocodingService.getCountryCoordinatesByIso3(iso3);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(37.0902, result.get().getLatitude(), 0.0001);
        assertEquals(-95.7129, result.get().getLongitude(), 0.0001);
    }

    @Test
    void testGetCountryCoordinatesByIso3_NotExistingInDatabase_UseDefaultCoordinates() {
        // Arrange
        String iso3 = "USA";
        Country country = new Country();
        country.setIso3(iso3);
        country.setCountry("United States");
        
        CoordinateDTO coordinateDTO = new CoordinateDTO();
        coordinateDTO.setLatitude(37.0902);
        coordinateDTO.setLongitude(-95.7129);

        // First call returns empty (not in DB), second call returns the newly saved coordinates
        when(coordinateService.getCoordinateByCountryIso3(iso3))
            .thenReturn(Optional.empty())
            .thenReturn(Optional.of(coordinateDTO));
            
        when(countryRepository.findByIso3(iso3)).thenReturn(Optional.of(country));
        when(coordinateService.saveCoordinates(anyString(), anyDouble(), anyDouble())).thenReturn(true);
        
        // Mock for RestTemplate to prevent the null response error
        when(restTemplate.getForObject(anyString(), eq(String.class)))
            .thenReturn("{\"status\":\"OK\",\"results\":[]}");

        // Act
        Optional<CoordinateDTO> result = geocodingService.getCountryCoordinatesByIso3(iso3);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(37.0902, result.get().getLatitude(), 0.0001);
        assertEquals(-95.7129, result.get().getLongitude(), 0.0001);
    }
}