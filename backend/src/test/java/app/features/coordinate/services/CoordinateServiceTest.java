
package app.features.coordinate.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.mockito.Mockito.never;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import app.features.coordinate.Coordinate;
import app.features.coordinate.CoordinateDTO;
import app.features.coordinate.CoordinateRepository;
import app.features.tariffs.entities.Country;
import app.features.tariffs.repositories.CountryRepository;

@ExtendWith(MockitoExtension.class)
public class CoordinateServiceTest {

    @Mock
    private CoordinateRepository coordinateRepository;

    @Mock
    private CountryRepository countryRepository;

    @Mock
    private GeocodingService geocodingService;

    private CoordinateService coordinateService;

    @BeforeEach
    void setUp() {
        coordinateService = new CoordinateService(coordinateRepository, countryRepository, geocodingService);
    }

    @Test
    void testCountCoordinates() {
        // Arrange
        when(coordinateRepository.count()).thenReturn(5L);

        // Act
        long count = coordinateService.countCoordinates();

        // Assert
        assertEquals(5L, count);
    }

    @Test
    void testGetCoordinateByCountryIso3_Found() {
        // Arrange
        String iso3 = "USA";
        Country country = new Country();
        country.setIso3(iso3);
        country.setCountry("United States");

        Coordinate coordinate = new Coordinate(country, 37.0902, -95.7129);

        when(coordinateRepository.findByCountry_Iso3(iso3)).thenReturn(Optional.of(coordinate));

        // Act
        Optional<CoordinateDTO> result = coordinateService.getCoordinateByCountryIso3(iso3);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(37.0902, result.get().getLatitude(), 0.0001);
        assertEquals(-95.7129, result.get().getLongitude(), 0.0001);
        // Should not call geocoding service when coordinate is found in DB
        verify(geocodingService, never()).fetchCoordinates(anyString());
    }

    @Test
    void testGetCoordinateByCountryIso3_NotFound_FetchesFromGeocodingService() {
        // Arrange
        String iso3 = "XYZ";
        Country country = new Country();
        country.setIso3(iso3);

        double[] fetchedCoords = { 12.5, 45.3 };

        when(coordinateRepository.findByCountry_Iso3(iso3))
                .thenReturn(Optional.empty()) // First check - not found
                .thenReturn(Optional.of(new Coordinate(country, 12.5, 45.3))); // After save
        when(geocodingService.fetchCoordinates(iso3)).thenReturn(Optional.of(fetchedCoords));
        when(countryRepository.findByIso3(iso3)).thenReturn(Optional.of(country));

        // Act
        Optional<CoordinateDTO> result = coordinateService.getCoordinateByCountryIso3(iso3);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(12.5, result.get().getLatitude(), 0.0001);
        assertEquals(45.3, result.get().getLongitude(), 0.0001);
        verify(geocodingService, times(1)).fetchCoordinates(iso3);
        verify(coordinateRepository, times(1)).save(any(Coordinate.class));
    }

    @Test
    void testGetCoordinateByCountryIso3_NotFound_GeocodingFails() {
        // Arrange
        String iso3 = "XYZ";
        when(coordinateRepository.findByCountry_Iso3(iso3)).thenReturn(Optional.empty());
        when(geocodingService.fetchCoordinates(iso3)).thenReturn(Optional.empty());

        // Act
        Optional<CoordinateDTO> result = coordinateService.getCoordinateByCountryIso3(iso3);

        // Assert
        assertFalse(result.isPresent());
        verify(geocodingService, times(1)).fetchCoordinates(iso3);
    }

    @Test
    void testGetCoordinateFromDatabaseOnly_Found() {
        // Arrange
        String iso3 = "USA";
        Country country = new Country();
        country.setIso3(iso3);
        Coordinate coordinate = new Coordinate(country, 37.0902, -95.7129);

        when(coordinateRepository.findByCountry_Iso3(iso3)).thenReturn(Optional.of(coordinate));

        // Act
        Optional<CoordinateDTO> result = coordinateService.getCoordinateFromDatabaseOnly(iso3);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(37.0902, result.get().getLatitude(), 0.0001);
        verify(geocodingService, never()).fetchCoordinates(anyString());
    }

    @Test
    void testGetCoordinateFromDatabaseOnly_NotFound() {
        // Arrange
        String iso3 = "XYZ";
        when(coordinateRepository.findByCountry_Iso3(iso3)).thenReturn(Optional.empty());

        // Act
        Optional<CoordinateDTO> result = coordinateService.getCoordinateFromDatabaseOnly(iso3);

        // Assert
        assertFalse(result.isPresent());
        verify(geocodingService, never()).fetchCoordinates(anyString());
    }

    @Test
    void testGetCoordinateByCountryId_Found() {
        // Arrange
        Long countryId = 1L;
        Country country = new Country();
        country.setId(countryId);
        country.setCountry("United States");

        Coordinate coordinate = new Coordinate(country, 37.0902, -95.7129);

        when(coordinateRepository.findByCountryId(countryId)).thenReturn(Optional.of(coordinate));

        // Act
        Optional<CoordinateDTO> result = coordinateService.getCoordinateByCountryId(countryId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(37.0902, result.get().getLatitude(), 0.0001);
        assertEquals(-95.7129, result.get().getLongitude(), 0.0001);
    }

    @Test
    void testSaveCoordinates_CountryNotFound() {
        // Arrange
        String iso3 = "XYZ";
        when(countryRepository.findByIso3(iso3)).thenReturn(Optional.empty());

        // Act
        boolean result = coordinateService.saveCoordinates(iso3, 1.0, 1.0);

        // Assert
        assertFalse(result);
    }

    @Test
    void testSaveCoordinates_NewCoordinate() {
        // Arrange
        String iso3 = "USA";
        Country country = new Country();
        country.setIso3(iso3);
        country.setCountry("United States");

        when(countryRepository.findByIso3(iso3)).thenReturn(Optional.of(country));
        when(coordinateRepository.findByCountry_Iso3(iso3)).thenReturn(Optional.empty());

        // Act
        boolean result = coordinateService.saveCoordinates(iso3, 37.0902, -95.7129);

        // Assert
        assertTrue(result);
        verify(coordinateRepository, times(1)).save(any(Coordinate.class));
    }

    @Test
    void testSaveCoordinates_UpdateExisting() {
        // Arrange
        String iso3 = "USA";
        Country country = new Country();
        country.setIso3(iso3);
        country.setCountry("United States");

        Coordinate existingCoordinate = new Coordinate(country, 37.0, -95.0);

        when(countryRepository.findByIso3(iso3)).thenReturn(Optional.of(country));
        when(coordinateRepository.findByCountry_Iso3(iso3)).thenReturn(Optional.of(existingCoordinate));

        // Act
        boolean result = coordinateService.saveCoordinates(iso3, 38.0, -96.0);

        // Assert
        assertTrue(result);
        assertEquals(38.0, existingCoordinate.getLatitude(), 0.0001);
        assertEquals(-96.0, existingCoordinate.getLongitude(), 0.0001);
        verify(coordinateRepository, times(1)).save(existingCoordinate);
    }

    @Test
    void testDeleteCoordinatesByCountryIso3_Found() {
        // Arrange
        String iso3 = "USA";
        Country country = new Country();
        country.setIso3(iso3);

        Coordinate coordinate = new Coordinate(country, 37.0, -95.0);

        when(coordinateRepository.findByCountry_Iso3(iso3)).thenReturn(Optional.of(coordinate));

        // Act
        boolean result = coordinateService.deleteCoordinatesByCountryIso3(iso3);

        // Assert
        assertTrue(result);
        verify(coordinateRepository, times(1)).delete(coordinate);
    }

    @Test
    void testDeleteCoordinatesByCountryIso3_NotFound() {
        // Arrange
        String iso3 = "XYZ";
        when(coordinateRepository.findByCountry_Iso3(iso3)).thenReturn(Optional.empty());

        // Act
        boolean result = coordinateService.deleteCoordinatesByCountryIso3(iso3);

        // Assert
        assertFalse(result);
    }
}