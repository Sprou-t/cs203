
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

    @Test
    void testGetCoordinateByCountryIso3_NullIso3() {
        Optional<CoordinateDTO> result = coordinateService.getCoordinateByCountryIso3(null);

        assertFalse(result.isPresent());
        verify(coordinateRepository, never()).findByCountry_Iso3(anyString());
    }

    @Test
    void testGetCoordinateByCountryIso3_EmptyIso3() {
        Optional<CoordinateDTO> result = coordinateService.getCoordinateByCountryIso3("");

        assertFalse(result.isPresent());
    }

    @Test
    void testGetCoordinateByCountryId_NotFound() {
        Long countryId = 999L;
        when(coordinateRepository.findByCountryId(countryId)).thenReturn(Optional.empty());

        Optional<CoordinateDTO> result = coordinateService.getCoordinateByCountryId(countryId);

        assertFalse(result.isPresent());
    }

    @Test
    void testGetCoordinateByCountryId_NullId() {
        Optional<CoordinateDTO> result = coordinateService.getCoordinateByCountryId(null);

        assertFalse(result.isPresent());
    }

    @Test
    void testSaveCoordinates_ExtremeLatitude() {
        String iso3 = "ATA";
        Country country = new Country();
        country.setIso3(iso3);
        country.setCountry("Antarctica");

        when(countryRepository.findByIso3(iso3)).thenReturn(Optional.of(country));
        when(coordinateRepository.findByCountry_Iso3(iso3)).thenReturn(Optional.empty());

        boolean result = coordinateService.saveCoordinates(iso3, -90.0, 0.0);

        assertTrue(result);
        verify(coordinateRepository, times(1)).save(any(Coordinate.class));
    }

    @Test
    void testSaveCoordinates_ExtremeLongitude() {
        String iso3 = "FJI";
        Country country = new Country();
        country.setIso3(iso3);
        country.setCountry("Fiji");

        when(countryRepository.findByIso3(iso3)).thenReturn(Optional.of(country));
        when(coordinateRepository.findByCountry_Iso3(iso3)).thenReturn(Optional.empty());

        boolean result = coordinateService.saveCoordinates(iso3, -17.7134, 178.065);

        assertTrue(result);
        verify(coordinateRepository, times(1)).save(any(Coordinate.class));
    }

    @Test
    void testSaveCoordinates_ZeroCoordinates() {
        String iso3 = "GHA";
        Country country = new Country();
        country.setIso3(iso3);
        country.setCountry("Ghana");

        when(countryRepository.findByIso3(iso3)).thenReturn(Optional.of(country));
        when(coordinateRepository.findByCountry_Iso3(iso3)).thenReturn(Optional.empty());

        boolean result = coordinateService.saveCoordinates(iso3, 0.0, 0.0);

        assertTrue(result);
        verify(coordinateRepository, times(1)).save(any(Coordinate.class));
    }

    @Test
    void testGetCoordinateByCountryIso3_MultipleCallsSameCountry() {
        String iso3 = "GBR";
        Country country = new Country();
        country.setIso3(iso3);
        Coordinate coordinate = new Coordinate(country, 55.3781, -3.4360);

        when(coordinateRepository.findByCountry_Iso3(iso3)).thenReturn(Optional.of(coordinate));

        Optional<CoordinateDTO> result1 = coordinateService.getCoordinateByCountryIso3(iso3);
        Optional<CoordinateDTO> result2 = coordinateService.getCoordinateByCountryIso3(iso3);

        assertTrue(result1.isPresent());
        assertTrue(result2.isPresent());
        assertEquals(result1.get().getLatitude(), result2.get().getLatitude(), 0.0001);
        verify(coordinateRepository, times(2)).findByCountry_Iso3(iso3);
        verify(geocodingService, never()).fetchCoordinates(anyString());
    }

    @Test
    void testGetCoordinateByCountryIso3_CaseInsensitiveIso3() {
        String iso3Upper = "USA";
        String iso3Lower = "usa";
        Country country = new Country();
        country.setIso3("USA");
        Coordinate coordinate = new Coordinate(country, 37.0902, -95.7129);

        when(coordinateRepository.findByCountry_Iso3(iso3Upper)).thenReturn(Optional.of(coordinate));
        when(coordinateRepository.findByCountry_Iso3(iso3Lower)).thenReturn(Optional.of(coordinate));

        Optional<CoordinateDTO> resultUpper = coordinateService.getCoordinateByCountryIso3(iso3Upper);
        Optional<CoordinateDTO> resultLower = coordinateService.getCoordinateByCountryIso3(iso3Lower);

        assertTrue(resultUpper.isPresent());
        assertTrue(resultLower.isPresent());
    }

    @Test
    void testSaveCoordinates_UpdateWithSameValues() {
        String iso3 = "JPN";
        Country country = new Country();
        country.setIso3(iso3);
        Coordinate existingCoordinate = new Coordinate(country, 36.2048, 138.2529);

        when(countryRepository.findByIso3(iso3)).thenReturn(Optional.of(country));
        when(coordinateRepository.findByCountry_Iso3(iso3)).thenReturn(Optional.of(existingCoordinate));

        boolean result = coordinateService.saveCoordinates(iso3, 36.2048, 138.2529);

        assertTrue(result);
        verify(coordinateRepository, times(1)).save(existingCoordinate);
    }

    @Test
    void testGetCoordinateFromDatabaseOnly_MultipleCountries() {
        String iso3USA = "USA";
        String iso3CHN = "CHN";

        Country countryUSA = new Country();
        countryUSA.setIso3(iso3USA);
        Coordinate coordinateUSA = new Coordinate(countryUSA, 37.0902, -95.7129);

        Country countryCHN = new Country();
        countryCHN.setIso3(iso3CHN);
        Coordinate coordinateCHN = new Coordinate(countryCHN, 35.8617, 104.1954);

        when(coordinateRepository.findByCountry_Iso3(iso3USA)).thenReturn(Optional.of(coordinateUSA));
        when(coordinateRepository.findByCountry_Iso3(iso3CHN)).thenReturn(Optional.of(coordinateCHN));

        Optional<CoordinateDTO> resultUSA = coordinateService.getCoordinateFromDatabaseOnly(iso3USA);
        Optional<CoordinateDTO> resultCHN = coordinateService.getCoordinateFromDatabaseOnly(iso3CHN);

        assertTrue(resultUSA.isPresent());
        assertTrue(resultCHN.isPresent());
        assertEquals(37.0902, resultUSA.get().getLatitude(), 0.0001);
        assertEquals(35.8617, resultCHN.get().getLatitude(), 0.0001);
    }

    @Test
    void testCountCoordinates_Zero() {
        when(coordinateRepository.count()).thenReturn(0L);

        long count = coordinateService.countCoordinates();

        assertEquals(0L, count);
    }

    @Test
    void testCountCoordinates_LargeNumber() {
        when(coordinateRepository.count()).thenReturn(195L);

        long count = coordinateService.countCoordinates();

        assertEquals(195L, count);
    }

    @Test
    void testDeleteCoordinatesByCountryIso3_VerifyDeletion() {
        String iso3 = "DEU";
        Country country = new Country();
        country.setIso3(iso3);
        Coordinate coordinate = new Coordinate(country, 51.1657, 10.4515);

        when(coordinateRepository.findByCountry_Iso3(iso3)).thenReturn(Optional.of(coordinate));

        boolean result = coordinateService.deleteCoordinatesByCountryIso3(iso3);

        assertTrue(result);
        verify(coordinateRepository, times(1)).delete(coordinate);
    }

    @Test
    void testGetCoordinateByCountryIso3_GeocodingServiceReturnsEmpty() {
        String iso3 = "XXX";
        when(coordinateRepository.findByCountry_Iso3(iso3)).thenReturn(Optional.empty());
        when(geocodingService.fetchCoordinates(iso3)).thenReturn(Optional.empty());

        Optional<CoordinateDTO> result = coordinateService.getCoordinateByCountryIso3(iso3);

        assertFalse(result.isPresent());
    }

    @Test
    void testSaveCoordinates_PrecisionHandling() {
        String iso3 = "SGP";
        Country country = new Country();
        country.setIso3(iso3);

        when(countryRepository.findByIso3(iso3)).thenReturn(Optional.of(country));
        when(coordinateRepository.findByCountry_Iso3(iso3)).thenReturn(Optional.empty());

        boolean result = coordinateService.saveCoordinates(iso3, 1.352083, 103.819836);

        assertTrue(result);
        verify(coordinateRepository, times(1)).save(any(Coordinate.class));
    }
}