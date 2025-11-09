package app.features.freight.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import app.features.coordinate.services.CoordinateService;
import app.features.freight.dto.FreightCalculationRequest;
import app.features.freight.dto.FreightCalculationResponse;
import app.features.freight.services.strategies.*;

import app.features.tariffs.entities.Country;
import app.features.tariffs.repositories.CountryRepository;

public class FreightCalculationServiceTest {

    private CountryRepository countryRepository;
    private CoordinateService coordinateService;
    private FreightCalculationService service;

    private Country importCountry;
    private Country exportCountry;
    private double[] importCoordinates;
    private double[] exportCoordinates;

    @BeforeEach
    void setUp() {
        // Mock dependencies
        countryRepository = Mockito.mock(CountryRepository.class);
        coordinateService = Mockito.mock(CoordinateService.class);

        // Create strategies
        TransportRateStrategy seaStrategy = new SeaRateStrategy();
        TransportRateStrategy airStrategy = new AirRateStrategy();
        TransportRateStrategy landStrategy = new LandRateStrategy();
        TransportRateStrategy railStrategy = new RailRateStrategy();

        SurchargeStrategy fuelSurcharge = new FuelSurchargeStrategy();
        SurchargeStrategy specialHandlingSurcharge = new SpecialHandlingSurchargeStrategy();

        // Create service with mocks and strategies
        service = new FreightCalculationService(
                countryRepository,
                coordinateService,
                Arrays.asList(seaStrategy, airStrategy, landStrategy, railStrategy),
                Arrays.asList(fuelSurcharge, specialHandlingSurcharge));

        // Set up test data
        importCountry = Country.builder()
                .id(1L)
                .iso3("USA")
                .country("United States")
                .build();

        exportCountry = Country.builder()
                .id(2L)
                .iso3("CHN")
                .country("China")
                .build();

        // Mock coordinates (New York to Beijing, ~11,000 km)
        importCoordinates = new double[] { 40.7128, -74.0060 }; // New York
        exportCoordinates = new double[] { 39.9042, 116.4074 }; // Beijing

        // Set up mock responses for country existence checks
        when(countryRepository.existsByIso3(Mockito.eq("USA"))).thenReturn(true);
        when(countryRepository.existsByIso3(Mockito.eq("CHN"))).thenReturn(true);
        when(countryRepository.existsByIso3(Mockito.eq("CAN"))).thenReturn(true);
        when(countryRepository.existsByIso3(Mockito.eq("ABC"))).thenReturn(true);
        when(countryRepository.existsByIso3(Mockito.eq("XYZ"))).thenReturn(false);

        // Create CoordinateDTOs for mocking
        app.features.coordinate.CoordinateDTO usaDTO = new app.features.coordinate.CoordinateDTO();
        usaDTO.setLatitude(importCoordinates[0]);
        usaDTO.setLongitude(importCoordinates[1]);

        app.features.coordinate.CoordinateDTO chnDTO = new app.features.coordinate.CoordinateDTO();
        chnDTO.setLatitude(exportCoordinates[0]);
        chnDTO.setLongitude(exportCoordinates[1]);

        app.features.coordinate.CoordinateDTO canDTO = new app.features.coordinate.CoordinateDTO();
        canDTO.setLatitude(43.6532);
        canDTO.setLongitude(-79.3832);

        // Set up mock responses for getCoordinatesByIso3
        when(coordinateService.getCoordinateByCountryIso3(Mockito.eq("USA"))).thenReturn(Optional.of(usaDTO));
        when(coordinateService.getCoordinateByCountryIso3(Mockito.eq("CHN"))).thenReturn(Optional.of(chnDTO));
        when(coordinateService.getCoordinateByCountryIso3(Mockito.eq("CAN"))).thenReturn(Optional.of(canDTO));
        when(coordinateService.getCoordinateByCountryIso3(Mockito.eq("ABC"))).thenReturn(Optional.empty());
    }

    private FreightCalculationRequest createBaseRequest() {
        FreightCalculationRequest request = new FreightCalculationRequest();
        request.setImportIso3("USA");
        request.setExportIso3("CHN");
        request.setTransportMode("sea");
        request.setWeightKg(new BigDecimal("1000"));
        request.setVolumeCubicMeters(new BigDecimal("2"));
        return request;
    }

    @Test
    @DisplayName("Basic sea freight calculation")
    void testBasicSeaFreightCalculation() {
        FreightCalculationRequest request = createBaseRequest();
        FreightCalculationResponse response = service.calculateFreight(request);

        assertNotNull(response);
        assertEquals("sea", response.getTransportMode());
        assertEquals("USD", response.getCurrency());

        // Base values should be calculated correctly
        assertNotNull(response.getBaseRate());
        assertNotNull(response.getWeightSurcharge());
        assertNotNull(response.getSpecialHandlingSurcharge());
        assertNotNull(response.getFuelSurcharge());

        // Weight surcharge should be shown separately (not zero)
        assertThat(response.getWeightSurcharge()).isGreaterThan(BigDecimal.ZERO);

        // Total should be sum of components
        BigDecimal expectedTotal = response.getBaseRate()
                .add(response.getWeightSurcharge())
                .add(response.getSpecialHandlingSurcharge())
                .add(response.getFuelSurcharge())
                .setScale(2, RoundingMode.HALF_UP);
        assertEquals(expectedTotal, response.getFreightCost());

        // Country ISO3 codes should be set
        assertEquals("USA", response.getImportCountry());
        assertEquals("CHN", response.getExportCountry());
    }

    @Test
    @DisplayName("Air freight should be more expensive than sea")
    void testAirFreightMoreExpensiveThanSea() {
        FreightCalculationRequest seaRequest = createBaseRequest();
        seaRequest.setTransportMode("sea");
        FreightCalculationResponse seaResponse = service.calculateFreight(seaRequest);

        FreightCalculationRequest airRequest = createBaseRequest();
        airRequest.setTransportMode("air");
        FreightCalculationResponse airResponse = service.calculateFreight(airRequest);

        assertThat(airResponse.getFreightCost()).isGreaterThan(seaResponse.getFreightCost());
    }

    @Test
    @DisplayName("Air freight should be faster than sea")
    void testAirFreightFasterThanSea() {
        FreightCalculationRequest seaRequest = createBaseRequest();
        seaRequest.setTransportMode("sea");
        FreightCalculationResponse seaResponse = service.calculateFreight(seaRequest);

        FreightCalculationRequest airRequest = createBaseRequest();
        airRequest.setTransportMode("air");
        FreightCalculationResponse airResponse = service.calculateFreight(airRequest);

        assertThat(airResponse.getEstimatedTransitDays()).isLessThan(seaResponse.getEstimatedTransitDays());
    }

    @Test
    @DisplayName("Special handling requirements increase cost")
    void testSpecialHandlingRequirements() {
        FreightCalculationRequest basicRequest = createBaseRequest();
        FreightCalculationResponse basicResponse = service.calculateFreight(basicRequest);

        FreightCalculationRequest hazardousRequest = createBaseRequest();
        hazardousRequest.setIsHazardous(true);
        FreightCalculationResponse hazardousResponse = service.calculateFreight(hazardousRequest);

        assertThat(hazardousResponse.getFreightCost()).isGreaterThan(basicResponse.getFreightCost());
        assertThat(hazardousResponse.getSpecialHandlingSurcharge())
                .isGreaterThan(basicResponse.getSpecialHandlingSurcharge());

        FreightCalculationRequest allSpecialRequest = createBaseRequest();
        allSpecialRequest.setIsHazardous(true);
        allSpecialRequest.setIsRefrigerated(true);
        allSpecialRequest.setIsFragile(true);
        FreightCalculationResponse allSpecialResponse = service.calculateFreight(allSpecialRequest);

        assertThat(allSpecialResponse.getFreightCost()).isGreaterThan(hazardousResponse.getFreightCost());
    }

    @Test
    @DisplayName("Risk class affects freight calculation")
    void testRiskClassAffectsCalculation() {
        // Create a set of requests with different risk classes
        // Add some special handling requirements to ensure there's a base surcharge
        FreightCalculationRequest noRiskRequest = createBaseRequest();
        noRiskRequest.setIsHazardous(true); // Add base surcharge
        // Keep risk class as null (default)

        FreightCalculationRequest veryLowRiskRequest = createBaseRequest();
        veryLowRiskRequest.setIsHazardous(true); // Add base surcharge
        veryLowRiskRequest.setRiskClass("Very Low Risk");

        FreightCalculationRequest lowRiskRequest = createBaseRequest();
        lowRiskRequest.setIsHazardous(true); // Add base surcharge
        lowRiskRequest.setRiskClass("Low Risk");

        FreightCalculationRequest mediumRiskRequest = createBaseRequest();
        mediumRiskRequest.setIsHazardous(true); // Add base surcharge
        mediumRiskRequest.setRiskClass("Medium Risk");

        FreightCalculationRequest highRiskRequest = createBaseRequest();
        highRiskRequest.setIsHazardous(true); // Add base surcharge
        highRiskRequest.setRiskClass("High Risk");

        FreightCalculationRequest veryHighRiskRequest = createBaseRequest();
        veryHighRiskRequest.setIsHazardous(true); // Add base surcharge
        veryHighRiskRequest.setRiskClass("Very High Risk");

        // Calculate responses
        FreightCalculationResponse noRiskResponse = service.calculateFreight(noRiskRequest);
        FreightCalculationResponse veryLowRiskResponse = service.calculateFreight(veryLowRiskRequest);
        FreightCalculationResponse lowRiskResponse = service.calculateFreight(lowRiskRequest);
        FreightCalculationResponse mediumRiskResponse = service.calculateFreight(mediumRiskRequest);
        FreightCalculationResponse highRiskResponse = service.calculateFreight(highRiskRequest);
        FreightCalculationResponse veryHighRiskResponse = service.calculateFreight(veryHighRiskRequest);

        // Verify that higher risk levels result in higher special handling surcharges
        // Very low risk should have a lower surcharge than default/no risk level
        assertThat(veryLowRiskResponse.getSpecialHandlingSurcharge())
                .isLessThan(noRiskResponse.getSpecialHandlingSurcharge());

        // Low risk should have a lower surcharge than medium risk
        assertThat(lowRiskResponse.getSpecialHandlingSurcharge())
                .isLessThan(mediumRiskResponse.getSpecialHandlingSurcharge());

        // Medium risk should have a lower surcharge than high risk
        assertThat(mediumRiskResponse.getSpecialHandlingSurcharge())
                .isLessThan(highRiskResponse.getSpecialHandlingSurcharge());

        // High risk should have a lower surcharge than very high risk
        assertThat(highRiskResponse.getSpecialHandlingSurcharge())
                .isLessThan(veryHighRiskResponse.getSpecialHandlingSurcharge());

        // Total freight cost should also increase with risk level
        assertThat(veryLowRiskResponse.getFreightCost())
                .isLessThan(mediumRiskResponse.getFreightCost());

        assertThat(mediumRiskResponse.getFreightCost())
                .isLessThan(veryHighRiskResponse.getFreightCost());
    }

    @Test
    @DisplayName("Heavier cargo increases cost")
    void testWeightImpact() {
        FreightCalculationRequest lightRequest = createBaseRequest();
        lightRequest.setWeightKg(new BigDecimal("500"));
        FreightCalculationResponse lightResponse = service.calculateFreight(lightRequest);

        FreightCalculationRequest heavyRequest = createBaseRequest();
        heavyRequest.setWeightKg(new BigDecimal("2000"));
        FreightCalculationResponse heavyResponse = service.calculateFreight(heavyRequest);

        // Weight surcharge should be shown separately
        assertThat(heavyResponse.getWeightSurcharge()).isGreaterThan(BigDecimal.ZERO);
        assertThat(lightResponse.getWeightSurcharge()).isGreaterThan(BigDecimal.ZERO);

        // Heavier cargo should have higher weight surcharge
        assertThat(heavyResponse.getWeightSurcharge()).isGreaterThan(lightResponse.getWeightSurcharge());
        assertThat(heavyResponse.getFreightCost()).isGreaterThan(lightResponse.getFreightCost());
    }

    @Test
    @DisplayName("Larger volume increases cost")
    void testVolumeImpact() {
        FreightCalculationRequest smallRequest = createBaseRequest();
        smallRequest.setVolumeCubicMeters(new BigDecimal("1"));
        FreightCalculationResponse smallResponse = service.calculateFreight(smallRequest);

        FreightCalculationRequest largeRequest = createBaseRequest();
        largeRequest.setVolumeCubicMeters(new BigDecimal("5"));
        FreightCalculationResponse largeResponse = service.calculateFreight(largeRequest);

        // Weight surcharge should be shown separately
        assertThat(largeResponse.getWeightSurcharge()).isGreaterThan(BigDecimal.ZERO);
        assertThat(smallResponse.getWeightSurcharge()).isGreaterThan(BigDecimal.ZERO);

        // Larger volume should increase weight surcharge due to dimensional weight
        assertThat(largeResponse.getWeightSurcharge()).isGreaterThanOrEqualTo(smallResponse.getWeightSurcharge());
        assertThat(largeResponse.getFreightCost()).isGreaterThan(smallResponse.getFreightCost());
    }

    @Test
    @DisplayName("CO2 emissions calculation")
    void testCO2EmissionsCalculation() {
        FreightCalculationRequest seaRequest = createBaseRequest();
        seaRequest.setTransportMode("sea");
        FreightCalculationResponse seaResponse = service.calculateFreight(seaRequest);

        FreightCalculationRequest airRequest = createBaseRequest();
        airRequest.setTransportMode("air");
        FreightCalculationResponse airResponse = service.calculateFreight(airRequest);

        // Air transport should have higher CO2 emissions than sea
        assertThat(airResponse.getCo2EmissionsKg()).isGreaterThan(seaResponse.getCo2EmissionsKg());

        // Verify emissions are not zero
        assertThat(seaResponse.getCo2EmissionsKg()).isGreaterThan(BigDecimal.ZERO);
        assertThat(airResponse.getCo2EmissionsKg()).isGreaterThan(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Invalid transport mode throws exception")
    void testInvalidTransportMode() {
        FreightCalculationRequest request = createBaseRequest();
        request.setTransportMode("invalid");

        assertThrows(IllegalArgumentException.class, () -> service.calculateFreight(request));
    }

    @Test
    @DisplayName("Country not found throws exception")
    void testCountryNotFound() {
        when(countryRepository.findByIso3("XYZ")).thenReturn(Optional.empty());

        FreightCalculationRequest request = createBaseRequest();
        request.setExportIso3("XYZ");

        assertThrows(IllegalArgumentException.class, () -> service.calculateFreight(request));
    }

    @Test
    @DisplayName("Coordinates not found throws exception")
    void testCoordinatesNotFound() {
        FreightCalculationRequest request = createBaseRequest();
        request.setExportIso3("ABC");

        assertThrows(IllegalStateException.class, () -> service.calculateFreight(request));
    }

    @Test
    @DisplayName("Minimum charge applied for short distances")
    void testMinimumCharge() {
        // Set up very close coordinates (short distance)
        Country usaCountry = Country.builder().id(1L).iso3("USA").country("United States").build();
        Country canadaCountry = Country.builder().id(3L).iso3("CAN").country("Canada").build();

        // Create very close coordinates for testing minimum charge
        app.features.coordinate.CoordinateDTO usaCloseDTO = new app.features.coordinate.CoordinateDTO();
        usaCloseDTO.setLatitude(40.7128);
        usaCloseDTO.setLongitude(-74.0060);

        app.features.coordinate.CoordinateDTO canCloseDTO = new app.features.coordinate.CoordinateDTO();
        canCloseDTO.setLatitude(40.7128);
        canCloseDTO.setLongitude(-74.0061); // Very close

        // Override previous mocking for this specific test
        when(coordinateService.getCoordinateByCountryIso3("USA")).thenReturn(Optional.of(usaCloseDTO));
        when(coordinateService.getCoordinateByCountryIso3("CAN")).thenReturn(Optional.of(canCloseDTO));
        when(countryRepository.findByIso3("USA")).thenReturn(Optional.of(usaCountry));
        when(countryRepository.findByIso3("CAN")).thenReturn(Optional.of(canadaCountry));

        FreightCalculationRequest request = createBaseRequest();
        request.setExportIso3("CAN");
        FreightCalculationResponse response = service.calculateFreight(request);

        // Base rate should be at least the minimum charge ($50)
        assertThat(response.getBaseRate()).isGreaterThanOrEqualTo(new BigDecimal("50.00"));
    }

    @Test
    @DisplayName("Rail transport calculation")
    void testRailTransport() {
        FreightCalculationRequest request = createBaseRequest();
        request.setTransportMode("rail");
        FreightCalculationResponse response = service.calculateFreight(request);

        assertNotNull(response);
        assertEquals("rail", response.getTransportMode());

        // Rail should be faster than sea but slower than air
        FreightCalculationRequest seaRequest = createBaseRequest();
        seaRequest.setTransportMode("sea");
        FreightCalculationResponse seaResponse = service.calculateFreight(seaRequest);

        FreightCalculationRequest airRequest = createBaseRequest();
        airRequest.setTransportMode("air");
        FreightCalculationResponse airResponse = service.calculateFreight(airRequest);

        assertThat(response.getEstimatedTransitDays()).isLessThan(seaResponse.getEstimatedTransitDays());
        assertThat(response.getEstimatedTransitDays()).isGreaterThan(airResponse.getEstimatedTransitDays());
    }

    @Test
    @DisplayName("Land transport calculation")
    void testLandTransport() {
        FreightCalculationRequest request = createBaseRequest();
        request.setTransportMode("land");
        FreightCalculationResponse response = service.calculateFreight(request);

        assertNotNull(response);
        assertEquals("land", response.getTransportMode());
        assertNotNull(response.getFreightCost());

        // Land should have the appropriate surcharge rate
        FreightCalculationRequest heavyRequest = createBaseRequest();
        heavyRequest.setTransportMode("land");
        heavyRequest.setWeightKg(new BigDecimal("5000"));
        FreightCalculationResponse heavyResponse = service.calculateFreight(heavyRequest);

        // Verify weight surcharge calculation for land
        assertThat(heavyResponse.getWeightSurcharge()).isGreaterThan(response.getWeightSurcharge());
    }

    @Test
    @DisplayName("Zero weight with positive volume")
    void testZeroWeightWithPositiveVolume() {
        FreightCalculationRequest request = createBaseRequest();
        request.setWeightKg(BigDecimal.ZERO);
        request.setVolumeCubicMeters(new BigDecimal("5"));
        FreightCalculationResponse response = service.calculateFreight(request);

        assertNotNull(response);
        assertThat(response.getFreightCost()).isGreaterThan(BigDecimal.ZERO);
        assertThat(response.getWeightSurcharge()).isGreaterThanOrEqualTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Zero volume with positive weight")
    void testZeroVolumeWithPositiveWeight() {
        FreightCalculationRequest request = createBaseRequest();
        request.setWeightKg(new BigDecimal("1000"));
        request.setVolumeCubicMeters(BigDecimal.ZERO);
        FreightCalculationResponse response = service.calculateFreight(request);

        assertNotNull(response);
        assertThat(response.getFreightCost()).isGreaterThan(BigDecimal.ZERO);
        assertThat(response.getWeightSurcharge()).isGreaterThan(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Extremely high weight cargo")
    void testExtremelyHighWeight() {
        FreightCalculationRequest request = createBaseRequest();
        request.setWeightKg(new BigDecimal("50000"));
        request.setVolumeCubicMeters(new BigDecimal("10"));
        FreightCalculationResponse response = service.calculateFreight(request);

        assertNotNull(response);
        assertThat(response.getWeightSurcharge()).isGreaterThan(new BigDecimal("100"));
        assertThat(response.getFreightCost()).isGreaterThan(new BigDecimal("1000"));
    }

    @Test
    @DisplayName("Extremely high volume cargo")
    void testExtremelyHighVolume() {
        FreightCalculationRequest request = createBaseRequest();
        request.setWeightKg(new BigDecimal("1000"));
        request.setVolumeCubicMeters(new BigDecimal("100"));
        FreightCalculationResponse response = service.calculateFreight(request);

        assertNotNull(response);
        assertThat(response.getWeightSurcharge()).isGreaterThan(BigDecimal.ZERO);
        assertThat(response.getFreightCost()).isGreaterThan(new BigDecimal("1000"));
    }

    @Test
    @DisplayName("Very short distance route")
    void testVeryShortDistance() {
        app.features.coordinate.CoordinateDTO usaDTO = new app.features.coordinate.CoordinateDTO();
        usaDTO.setLatitude(40.7128);
        usaDTO.setLongitude(-74.0060);

        app.features.coordinate.CoordinateDTO canDTO = new app.features.coordinate.CoordinateDTO();
        canDTO.setLatitude(40.7200);
        canDTO.setLongitude(-74.0100);

        when(coordinateService.getCoordinateByCountryIso3("USA")).thenReturn(Optional.of(usaDTO));
        when(coordinateService.getCoordinateByCountryIso3("CAN")).thenReturn(Optional.of(canDTO));

        FreightCalculationRequest request = createBaseRequest();
        request.setExportIso3("CAN");
        FreightCalculationResponse response = service.calculateFreight(request);

        assertNotNull(response);
        assertThat(response.getDistanceKm()).isLessThan(10.0);
        assertThat(response.getBaseRate()).isGreaterThanOrEqualTo(new BigDecimal("50.00"));
    }

    @Test
    @DisplayName("Very long distance route")
    void testVeryLongDistance() {
        app.features.coordinate.CoordinateDTO ausDTO = new app.features.coordinate.CoordinateDTO();
        ausDTO.setLatitude(-33.8688);
        ausDTO.setLongitude(151.2093);

        app.features.coordinate.CoordinateDTO norDTO = new app.features.coordinate.CoordinateDTO();
        norDTO.setLatitude(59.9139);
        norDTO.setLongitude(10.7522);

        when(countryRepository.existsByIso3("AUS")).thenReturn(true);
        when(countryRepository.existsByIso3("NOR")).thenReturn(true);
        when(coordinateService.getCoordinateByCountryIso3("AUS")).thenReturn(Optional.of(ausDTO));
        when(coordinateService.getCoordinateByCountryIso3("NOR")).thenReturn(Optional.of(norDTO));

        FreightCalculationRequest request = createBaseRequest();
        request.setImportIso3("AUS");
        request.setExportIso3("NOR");
        FreightCalculationResponse response = service.calculateFreight(request);

        assertNotNull(response);
        assertThat(response.getDistanceKm()).isGreaterThan(15000.0);
        assertThat(response.getBaseRate()).isGreaterThan(new BigDecimal("500"));
    }

    @Test
    @DisplayName("Equal import and export coordinates")
    void testEqualImportExportCoordinates() {
        app.features.coordinate.CoordinateDTO sameDTO = new app.features.coordinate.CoordinateDTO();
        sameDTO.setLatitude(40.7128);
        sameDTO.setLongitude(-74.0060);

        when(coordinateService.getCoordinateByCountryIso3("USA")).thenReturn(Optional.of(sameDTO));
        when(coordinateService.getCoordinateByCountryIso3("CHN")).thenReturn(Optional.of(sameDTO));

        FreightCalculationRequest request = createBaseRequest();
        FreightCalculationResponse response = service.calculateFreight(request);

        assertNotNull(response);
        assertThat(response.getDistanceKm()).isLessThanOrEqualTo(1.0);
        assertThat(response.getBaseRate()).isGreaterThanOrEqualTo(new BigDecimal("50.00"));
    }

    @Test
    @DisplayName("International dateline crossing route")
    void testInternationalDatelineCrossing() {
        app.features.coordinate.CoordinateDTO japanDTO = new app.features.coordinate.CoordinateDTO();
        japanDTO.setLatitude(35.6762);
        japanDTO.setLongitude(139.6503);

        app.features.coordinate.CoordinateDTO usaWestDTO = new app.features.coordinate.CoordinateDTO();
        usaWestDTO.setLatitude(37.7749);
        usaWestDTO.setLongitude(-122.4194);

        when(countryRepository.existsByIso3("JPN")).thenReturn(true);
        when(coordinateService.getCoordinateByCountryIso3("JPN")).thenReturn(Optional.of(japanDTO));
        when(coordinateService.getCoordinateByCountryIso3("USA")).thenReturn(Optional.of(usaWestDTO));

        FreightCalculationRequest request = createBaseRequest();
        request.setImportIso3("JPN");
        request.setExportIso3("USA");
        FreightCalculationResponse response = service.calculateFreight(request);

        assertNotNull(response);
        assertThat(response.getDistanceKm()).isGreaterThan(8000.0);
        assertThat(response.getFreightCost()).isGreaterThan(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Hazardous and refrigerated combination sea transport")
    void testHazardousRefrigeratedSeaTransport() {
        FreightCalculationRequest request = createBaseRequest();
        request.setTransportMode("sea");
        request.setIsHazardous(true);
        request.setIsRefrigerated(true);
        FreightCalculationResponse response = service.calculateFreight(request);

        assertNotNull(response);
        assertThat(response.getSpecialHandlingSurcharge()).isGreaterThan(BigDecimal.ZERO);

        FreightCalculationRequest singleFlagRequest = createBaseRequest();
        singleFlagRequest.setIsHazardous(true);
        FreightCalculationResponse singleFlagResponse = service.calculateFreight(singleFlagRequest);

        assertThat(response.getSpecialHandlingSurcharge())
                .isGreaterThan(singleFlagResponse.getSpecialHandlingSurcharge());
    }

    @Test
    @DisplayName("Fragile and hazardous combination air transport")
    void testFragileHazardousAirTransport() {
        FreightCalculationRequest request = createBaseRequest();
        request.setTransportMode("air");
        request.setIsFragile(true);
        request.setIsHazardous(true);
        FreightCalculationResponse response = service.calculateFreight(request);

        assertNotNull(response);
        assertThat(response.getSpecialHandlingSurcharge()).isGreaterThan(BigDecimal.ZERO);

        FreightCalculationRequest singleFlagRequest = createBaseRequest();
        singleFlagRequest.setTransportMode("air");
        singleFlagRequest.setIsFragile(true);
        FreightCalculationResponse singleFlagResponse = service.calculateFreight(singleFlagRequest);

        assertThat(response.getSpecialHandlingSurcharge())
                .isGreaterThan(singleFlagResponse.getSpecialHandlingSurcharge());
    }

    @Test
    @DisplayName("All special handling flags combined")
    void testAllSpecialHandlingFlagsCombined() {
        FreightCalculationRequest request = createBaseRequest();
        request.setIsHazardous(true);
        request.setIsRefrigerated(true);
        request.setIsFragile(true);
        FreightCalculationResponse allFlagsResponse = service.calculateFreight(request);

        FreightCalculationRequest twoFlagsRequest = createBaseRequest();
        twoFlagsRequest.setIsHazardous(true);
        twoFlagsRequest.setIsRefrigerated(true);
        FreightCalculationResponse twoFlagsResponse = service.calculateFreight(twoFlagsRequest);

        assertThat(allFlagsResponse.getSpecialHandlingSurcharge())
                .isGreaterThan(twoFlagsResponse.getSpecialHandlingSurcharge());
        assertThat(allFlagsResponse.getFreightCost()).isGreaterThan(twoFlagsResponse.getFreightCost());
    }

    @Test
    @DisplayName("Special handling cost escalation verification")
    void testSpecialHandlingCostEscalation() {
        FreightCalculationRequest noSpecialRequest = createBaseRequest();
        FreightCalculationResponse noSpecialResponse = service.calculateFreight(noSpecialRequest);

        FreightCalculationRequest oneSpecialRequest = createBaseRequest();
        oneSpecialRequest.setIsHazardous(true);
        FreightCalculationResponse oneSpecialResponse = service.calculateFreight(oneSpecialRequest);

        FreightCalculationRequest twoSpecialRequest = createBaseRequest();
        twoSpecialRequest.setIsHazardous(true);
        twoSpecialRequest.setIsFragile(true);
        FreightCalculationResponse twoSpecialResponse = service.calculateFreight(twoSpecialRequest);

        FreightCalculationRequest threeSpecialRequest = createBaseRequest();
        threeSpecialRequest.setIsHazardous(true);
        threeSpecialRequest.setIsFragile(true);
        threeSpecialRequest.setIsRefrigerated(true);
        FreightCalculationResponse threeSpecialResponse = service.calculateFreight(threeSpecialRequest);

        assertThat(oneSpecialResponse.getSpecialHandlingSurcharge())
                .isGreaterThan(noSpecialResponse.getSpecialHandlingSurcharge());
        assertThat(twoSpecialResponse.getSpecialHandlingSurcharge())
                .isGreaterThan(oneSpecialResponse.getSpecialHandlingSurcharge());
        assertThat(threeSpecialResponse.getSpecialHandlingSurcharge())
                .isGreaterThan(twoSpecialResponse.getSpecialHandlingSurcharge());
    }

    @Test
    @DisplayName("Special handling with very low risk")
    void testSpecialHandlingWithVeryLowRisk() {
        FreightCalculationRequest request = createBaseRequest();
        request.setIsHazardous(true);
        request.setRiskClass("Very Low Risk");
        FreightCalculationResponse response = service.calculateFreight(request);

        FreightCalculationRequest mediumRiskRequest = createBaseRequest();
        mediumRiskRequest.setIsHazardous(true);
        mediumRiskRequest.setRiskClass("Medium Risk");
        FreightCalculationResponse mediumRiskResponse = service.calculateFreight(mediumRiskRequest);

        assertThat(response.getSpecialHandlingSurcharge())
                .isLessThan(mediumRiskResponse.getSpecialHandlingSurcharge());
    }

    @Test
    @DisplayName("Special handling with very high risk")
    void testSpecialHandlingWithVeryHighRisk() {
        FreightCalculationRequest request = createBaseRequest();
        request.setIsHazardous(true);
        request.setRiskClass("Very High Risk");
        FreightCalculationResponse response = service.calculateFreight(request);

        FreightCalculationRequest mediumRiskRequest = createBaseRequest();
        mediumRiskRequest.setIsHazardous(true);
        mediumRiskRequest.setRiskClass("Medium Risk");
        FreightCalculationResponse mediumRiskResponse = service.calculateFreight(mediumRiskRequest);

        assertThat(response.getSpecialHandlingSurcharge())
                .isGreaterThan(mediumRiskResponse.getSpecialHandlingSurcharge());
    }

    @Test
    @DisplayName("Very low risk multiplier verification")
    void testVeryLowRiskMultiplier() {
        FreightCalculationRequest request = createBaseRequest();
        request.setIsHazardous(true);
        request.setRiskClass("Very Low Risk");
        FreightCalculationResponse response = service.calculateFreight(request);

        assertNotNull(response);
        assertThat(response.getSpecialHandlingSurcharge()).isGreaterThan(BigDecimal.ZERO);

        FreightCalculationRequest noRiskRequest = createBaseRequest();
        noRiskRequest.setIsHazardous(true);
        FreightCalculationResponse noRiskResponse = service.calculateFreight(noRiskRequest);

        assertThat(response.getSpecialHandlingSurcharge())
                .isLessThan(noRiskResponse.getSpecialHandlingSurcharge());
    }

    @Test
    @DisplayName("Low risk multiplier verification")
    void testLowRiskMultiplier() {
        FreightCalculationRequest lowRiskRequest = createBaseRequest();
        lowRiskRequest.setIsHazardous(true);
        lowRiskRequest.setRiskClass("Low Risk");
        FreightCalculationResponse lowRiskResponse = service.calculateFreight(lowRiskRequest);

        FreightCalculationRequest mediumRiskRequest = createBaseRequest();
        mediumRiskRequest.setIsHazardous(true);
        mediumRiskRequest.setRiskClass("Medium Risk");
        FreightCalculationResponse mediumRiskResponse = service.calculateFreight(mediumRiskRequest);

        assertThat(lowRiskResponse.getSpecialHandlingSurcharge())
                .isLessThan(mediumRiskResponse.getSpecialHandlingSurcharge());
    }

    @Test
    @DisplayName("Medium risk multiplier verification")
    void testMediumRiskMultiplier() {
        FreightCalculationRequest mediumRiskRequest = createBaseRequest();
        mediumRiskRequest.setIsHazardous(true);
        mediumRiskRequest.setRiskClass("Medium Risk");
        FreightCalculationResponse mediumRiskResponse = service.calculateFreight(mediumRiskRequest);

        assertNotNull(mediumRiskResponse);
        assertThat(mediumRiskResponse.getSpecialHandlingSurcharge()).isGreaterThan(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("High risk multiplier verification")
    void testHighRiskMultiplier() {
        FreightCalculationRequest highRiskRequest = createBaseRequest();
        highRiskRequest.setIsHazardous(true);
        highRiskRequest.setRiskClass("High Risk");
        FreightCalculationResponse highRiskResponse = service.calculateFreight(highRiskRequest);

        FreightCalculationRequest mediumRiskRequest = createBaseRequest();
        mediumRiskRequest.setIsHazardous(true);
        mediumRiskRequest.setRiskClass("Medium Risk");
        FreightCalculationResponse mediumRiskResponse = service.calculateFreight(mediumRiskRequest);

        assertThat(highRiskResponse.getSpecialHandlingSurcharge())
                .isGreaterThan(mediumRiskResponse.getSpecialHandlingSurcharge());
    }

    @Test
    @DisplayName("Very high risk multiplier verification")
    void testVeryHighRiskMultiplier() {
        FreightCalculationRequest veryHighRiskRequest = createBaseRequest();
        veryHighRiskRequest.setIsHazardous(true);
        veryHighRiskRequest.setRiskClass("Very High Risk");
        FreightCalculationResponse veryHighRiskResponse = service.calculateFreight(veryHighRiskRequest);

        FreightCalculationRequest highRiskRequest = createBaseRequest();
        highRiskRequest.setIsHazardous(true);
        highRiskRequest.setRiskClass("High Risk");
        FreightCalculationResponse highRiskResponse = service.calculateFreight(highRiskRequest);

        assertThat(veryHighRiskResponse.getSpecialHandlingSurcharge())
                .isGreaterThan(highRiskResponse.getSpecialHandlingSurcharge());
    }

    @Test
    @DisplayName("Null risk class default behavior")
    void testNullRiskClassDefaultBehavior() {
        FreightCalculationRequest request = createBaseRequest();
        request.setIsHazardous(true);
        request.setRiskClass(null);
        FreightCalculationResponse response = service.calculateFreight(request);

        assertNotNull(response);
        assertThat(response.getSpecialHandlingSurcharge()).isGreaterThan(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Rail vs land cost comparison")
    void testRailVsLandCostComparison() {
        FreightCalculationRequest railRequest = createBaseRequest();
        railRequest.setTransportMode("rail");
        FreightCalculationResponse railResponse = service.calculateFreight(railRequest);

        FreightCalculationRequest landRequest = createBaseRequest();
        landRequest.setTransportMode("land");
        FreightCalculationResponse landResponse = service.calculateFreight(landRequest);

        assertNotNull(railResponse);
        assertNotNull(landResponse);
        assertThat(railResponse.getFreightCost()).isNotEqualTo(landResponse.getFreightCost());
    }

    @Test
    @DisplayName("Transit time accuracy per transport mode")
    void testTransitTimeAccuracyPerMode() {
        FreightCalculationRequest seaRequest = createBaseRequest();
        seaRequest.setTransportMode("sea");
        FreightCalculationResponse seaResponse = service.calculateFreight(seaRequest);

        FreightCalculationRequest airRequest = createBaseRequest();
        airRequest.setTransportMode("air");
        FreightCalculationResponse airResponse = service.calculateFreight(airRequest);

        FreightCalculationRequest railRequest = createBaseRequest();
        railRequest.setTransportMode("rail");
        FreightCalculationResponse railResponse = service.calculateFreight(railRequest);

        assertThat(airResponse.getEstimatedTransitDays()).isLessThan(railResponse.getEstimatedTransitDays());
        assertThat(railResponse.getEstimatedTransitDays()).isLessThan(seaResponse.getEstimatedTransitDays());
    }

    @Test
    @DisplayName("CO2 emissions per transport mode verification")
    void testCO2EmissionsPerTransportMode() {
        FreightCalculationRequest seaRequest = createBaseRequest();
        seaRequest.setTransportMode("sea");
        FreightCalculationResponse seaResponse = service.calculateFreight(seaRequest);

        FreightCalculationRequest airRequest = createBaseRequest();
        airRequest.setTransportMode("air");
        FreightCalculationResponse airResponse = service.calculateFreight(airRequest);

        FreightCalculationRequest landRequest = createBaseRequest();
        landRequest.setTransportMode("land");
        FreightCalculationResponse landResponse = service.calculateFreight(landRequest);

        assertThat(seaResponse.getCo2EmissionsKg()).isGreaterThan(BigDecimal.ZERO);
        assertThat(airResponse.getCo2EmissionsKg()).isGreaterThan(seaResponse.getCo2EmissionsKg());
        assertThat(landResponse.getCo2EmissionsKg()).isGreaterThan(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Fuel surcharge by transport mode")
    void testFuelSurchargeByMode() {
        FreightCalculationRequest seaRequest = createBaseRequest();
        seaRequest.setTransportMode("sea");
        FreightCalculationResponse seaResponse = service.calculateFreight(seaRequest);

        FreightCalculationRequest airRequest = createBaseRequest();
        airRequest.setTransportMode("air");
        FreightCalculationResponse airResponse = service.calculateFreight(airRequest);

        assertThat(seaResponse.getFuelSurcharge()).isGreaterThan(BigDecimal.ZERO);
        assertThat(airResponse.getFuelSurcharge()).isGreaterThan(BigDecimal.ZERO);
        assertThat(airResponse.getFuelSurcharge()).isGreaterThan(seaResponse.getFuelSurcharge());
    }

    @Test
    @DisplayName("Volumetric weight exceeds actual weight")
    void testVolumetricWeightExceedsActual() {
        FreightCalculationRequest request = createBaseRequest();
        request.setTransportMode("air");
        request.setWeightKg(new BigDecimal("100"));
        request.setVolumeCubicMeters(new BigDecimal("10"));
        FreightCalculationResponse response = service.calculateFreight(request);

        assertNotNull(response);
        assertThat(response.getWeightSurcharge()).isGreaterThan(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Air freight dimensional factor verification")
    void testAirFreightDimensionalFactor() {
        FreightCalculationRequest lowVolumeRequest = createBaseRequest();
        lowVolumeRequest.setTransportMode("air");
        lowVolumeRequest.setWeightKg(new BigDecimal("1000"));
        lowVolumeRequest.setVolumeCubicMeters(new BigDecimal("1"));
        FreightCalculationResponse lowVolumeResponse = service.calculateFreight(lowVolumeRequest);

        FreightCalculationRequest highVolumeRequest = createBaseRequest();
        highVolumeRequest.setTransportMode("air");
        highVolumeRequest.setWeightKg(new BigDecimal("1000"));
        highVolumeRequest.setVolumeCubicMeters(new BigDecimal("10"));
        FreightCalculationResponse highVolumeResponse = service.calculateFreight(highVolumeRequest);

        assertThat(highVolumeResponse.getWeightSurcharge())
                .isGreaterThan(lowVolumeResponse.getWeightSurcharge());
    }

    @Test
    @DisplayName("Sea freight no dimensional weight")
    void testSeaFreightNoDimensionalWeight() {
        FreightCalculationRequest request = createBaseRequest();
        request.setTransportMode("sea");
        request.setWeightKg(new BigDecimal("1000"));
        request.setVolumeCubicMeters(new BigDecimal("20"));
        FreightCalculationResponse response = service.calculateFreight(request);

        assertNotNull(response);
        assertThat(response.getWeightSurcharge()).isGreaterThanOrEqualTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Land freight dimensional weight rules")
    void testLandFreightDimensionalWeight() {
        FreightCalculationRequest lowVolumeRequest = createBaseRequest();
        lowVolumeRequest.setTransportMode("land");
        lowVolumeRequest.setWeightKg(new BigDecimal("1000"));
        lowVolumeRequest.setVolumeCubicMeters(new BigDecimal("2"));
        FreightCalculationResponse lowVolumeResponse = service.calculateFreight(lowVolumeRequest);

        FreightCalculationRequest highVolumeRequest = createBaseRequest();
        highVolumeRequest.setTransportMode("land");
        highVolumeRequest.setWeightKg(new BigDecimal("1000"));
        highVolumeRequest.setVolumeCubicMeters(new BigDecimal("15"));
        FreightCalculationResponse highVolumeResponse = service.calculateFreight(highVolumeRequest);

        assertNotNull(lowVolumeResponse);
        assertNotNull(highVolumeResponse);
        assertThat(highVolumeResponse.getWeightSurcharge())
                .isGreaterThanOrEqualTo(lowVolumeResponse.getWeightSurcharge());
    }
}