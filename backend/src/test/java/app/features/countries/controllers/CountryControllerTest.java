package app.features.countries.controllers;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import app.exceptions.GlobalExceptionHandler;
import app.features.coordinate.Coordinate;
import app.features.tariffs.entities.Country;
import app.features.tariffs.repositories.CountryRepository;

public class CountryControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CountryRepository countryRepository;

    @InjectMocks
    private CountryController countryController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(countryController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private Country createMockCountry(Long id, String name, String iso3) {
        Country country = new Country();
        country.setId(id);
        country.setCountry(name);
        country.setIso3(iso3);
        return country;
    }

    private Country createMockCountryWithCoordinates(Long id, String name, String iso3, double latitude,
            double longitude) {
        Country country = createMockCountry(id, name, iso3);
        Coordinate coordinate = new Coordinate();
        coordinate.setLatitude(latitude);
        coordinate.setLongitude(longitude);
        country.setCoordinate(coordinate);
        return country;
    }

    @Test
    @DisplayName("GET /api/v1/countries - Get All Countries Success")
    void testGetAllCountries_Success() throws Exception {
        List<Country> mockCountries = Arrays.asList(
                createMockCountry(1L, "United States", "USA"),
                createMockCountry(2L, "China", "CHN"),
                createMockCountry(3L, "United Kingdom", "GBR"));

        when(countryRepository.findAllByOrderByIso3AscWithoutCoordinates()).thenReturn(mockCountries);

        mockMvc.perform(get("/api/v1/countries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("United States"))
                .andExpect(jsonPath("$[0].iso3").value("USA"))
                .andExpect(jsonPath("$[0].coordinate").doesNotExist())
                .andExpect(jsonPath("$[1].name").value("China"))
                .andExpect(jsonPath("$[1].iso3").value("CHN"))
                .andExpect(jsonPath("$[2].name").value("United Kingdom"))
                .andExpect(jsonPath("$[2].iso3").value("GBR"));
    }

    @Test
    @DisplayName("GET /api/v1/countries - Empty List")
    void testGetAllCountries_EmptyList() throws Exception {
        when(countryRepository.findAllByOrderByIso3AscWithoutCoordinates()).thenReturn(Arrays.asList());

        mockMvc.perform(get("/api/v1/countries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("GET /api/v1/countries - Countries Ordered By ISO3")
    void testGetAllCountries_OrderedByIso3() throws Exception {
        List<Country> mockCountries = Arrays.asList(
                createMockCountry(3L, "China", "CHN"),
                createMockCountry(2L, "United Kingdom", "GBR"),
                createMockCountry(1L, "United States", "USA"));

        when(countryRepository.findAllByOrderByIso3AscWithoutCoordinates()).thenReturn(mockCountries);

        mockMvc.perform(get("/api/v1/countries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].iso3").value("CHN"))
                .andExpect(jsonPath("$[1].iso3").value("GBR"))
                .andExpect(jsonPath("$[2].iso3").value("USA"));
    }

    @Test
    @DisplayName("GET /api/v1/countries/{iso3} - Get Country By ISO3 Success")
    void testGetCountryByIso3_Success() throws Exception {
        Country mockCountry = createMockCountry(1L, "United States", "USA");
        when(countryRepository.findByIso3WithoutCoordinates("USA")).thenReturn(Optional.of(mockCountry));

        mockMvc.perform(get("/api/v1/countries/USA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("United States"))
                .andExpect(jsonPath("$.iso3").value("USA"))
                .andExpect(jsonPath("$.coordinate").doesNotExist());
    }

    @Test
    @DisplayName("GET /api/v1/countries/{iso3} - Country Not Found")
    void testGetCountryByIso3_NotFound() throws Exception {
        when(countryRepository.findByIso3WithoutCoordinates("XYZ")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/countries/XYZ"))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }

    @Test
    @DisplayName("GET /api/v1/countries/{iso3} - Case Sensitive ISO3")
    void testGetCountryByIso3_CaseSensitive() throws Exception {
        Country mockCountry = createMockCountry(1L, "United States", "USA");
        when(countryRepository.findByIso3WithoutCoordinates("USA")).thenReturn(Optional.of(mockCountry));
        when(countryRepository.findByIso3WithoutCoordinates("usa")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/countries/USA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.iso3").value("USA"));

        mockMvc.perform(get("/api/v1/countries/usa"))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }

    @Test
    @DisplayName("GET /api/v1/countries/{iso3}/with-coordinates - Get Country With Coordinates Success")
    void testGetCountryByIso3WithCoordinates_Success() throws Exception {
        Country mockCountry = createMockCountryWithCoordinates(1L, "United States", "USA", 37.0902, -95.7129);
        when(countryRepository.findByIso3("USA")).thenReturn(Optional.of(mockCountry));

        mockMvc.perform(get("/api/v1/countries/USA/with-coordinates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("United States"))
                .andExpect(jsonPath("$.iso3").value("USA"))
                .andExpect(jsonPath("$.coordinate").exists())
                .andExpect(jsonPath("$.coordinate.latitude").value(37.0902))
                .andExpect(jsonPath("$.coordinate.longitude").value(-95.7129));
    }

    @Test
    @DisplayName("GET /api/v1/countries/{iso3}/with-coordinates - Country Not Found")
    void testGetCountryByIso3WithCoordinates_NotFound() throws Exception {
        when(countryRepository.findByIso3("XYZ")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/countries/XYZ/with-coordinates"))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }

    @Test
    @DisplayName("GET /api/v1/countries/{iso3}/with-coordinates - Country Without Coordinates")
    void testGetCountryByIso3WithCoordinates_NoCoordinates() throws Exception {
        Country mockCountry = createMockCountry(1L, "Test Country", "TST");
        when(countryRepository.findByIso3("TST")).thenReturn(Optional.of(mockCountry));

        mockMvc.perform(get("/api/v1/countries/TST/with-coordinates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test Country"))
                .andExpect(jsonPath("$.iso3").value("TST"))
                .andExpect(jsonPath("$.coordinate").doesNotExist());
    }

    @Test
    @DisplayName("GET /api/v1/countries - Multiple Countries Without Coordinates")
    void testGetAllCountries_NoCoordinatesInResponse() throws Exception {
        List<Country> mockCountries = Arrays.asList(
                createMockCountryWithCoordinates(1L, "United States", "USA", 37.0902, -95.7129),
                createMockCountryWithCoordinates(2L, "China", "CHN", 35.8617, 104.1954));

        when(countryRepository.findAllByOrderByIso3AscWithoutCoordinates()).thenReturn(mockCountries);

        mockMvc.perform(get("/api/v1/countries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].coordinate").doesNotExist())
                .andExpect(jsonPath("$[1].coordinate").doesNotExist());
    }

    @Test
    @DisplayName("GET /api/v1/countries/{iso3}/with-coordinates - Verify Coordinates Included")
    void testGetCountryWithCoordinates_CoordinatesIncluded() throws Exception {
        Country mockCountry = createMockCountryWithCoordinates(1L, "Japan", "JPN", 36.2048, 138.2529);
        when(countryRepository.findByIso3("JPN")).thenReturn(Optional.of(mockCountry));

        mockMvc.perform(get("/api/v1/countries/JPN/with-coordinates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coordinate").exists())
                .andExpect(jsonPath("$.coordinate.latitude").exists())
                .andExpect(jsonPath("$.coordinate.longitude").exists());
    }

    @Test
    @DisplayName("GET /api/v1/countries - Large Number of Countries")
    void testGetAllCountries_LargeList() throws Exception {
        List<Country> mockCountries = Arrays.asList(
                createMockCountry(1L, "Country 1", "C01"),
                createMockCountry(2L, "Country 2", "C02"),
                createMockCountry(3L, "Country 3", "C03"),
                createMockCountry(4L, "Country 4", "C04"),
                createMockCountry(5L, "Country 5", "C05"));

        when(countryRepository.findAllByOrderByIso3AscWithoutCoordinates()).thenReturn(mockCountries);

        mockMvc.perform(get("/api/v1/countries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5));
    }

    @Test
    @DisplayName("GET /api/v1/countries/{iso3} - Various ISO3 Formats")
    void testGetCountryByIso3_VariousFormats() throws Exception {
        Country usa = createMockCountry(1L, "United States", "USA");
        Country chn = createMockCountry(2L, "China", "CHN");
        Country gbr = createMockCountry(3L, "United Kingdom", "GBR");

        when(countryRepository.findByIso3WithoutCoordinates("USA")).thenReturn(Optional.of(usa));
        when(countryRepository.findByIso3WithoutCoordinates("CHN")).thenReturn(Optional.of(chn));
        when(countryRepository.findByIso3WithoutCoordinates("GBR")).thenReturn(Optional.of(gbr));

        mockMvc.perform(get("/api/v1/countries/USA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.iso3").value("USA"));

        mockMvc.perform(get("/api/v1/countries/CHN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.iso3").value("CHN"));

        mockMvc.perform(get("/api/v1/countries/GBR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.iso3").value("GBR"));
    }

    @Test
    @DisplayName("GET /api/v1/countries/{iso3}/with-coordinates - Negative Coordinates")
    void testGetCountryWithCoordinates_NegativeCoordinates() throws Exception {
        Country mockCountry = createMockCountryWithCoordinates(1L, "Argentina", "ARG", -38.4161, -63.6167);
        when(countryRepository.findByIso3("ARG")).thenReturn(Optional.of(mockCountry));

        mockMvc.perform(get("/api/v1/countries/ARG/with-coordinates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coordinate.latitude").value(-38.4161))
                .andExpect(jsonPath("$.coordinate.longitude").value(-63.6167));
    }

    @Test
    @DisplayName("GET /api/v1/countries/{iso3}/with-coordinates - Coordinates at Extremes")
    void testGetCountryWithCoordinates_ExtremeCoordinates() throws Exception {
        Country mockCountry = createMockCountryWithCoordinates(1L, "Test Country", "TST", 90.0, 180.0);
        when(countryRepository.findByIso3("TST")).thenReturn(Optional.of(mockCountry));

        mockMvc.perform(get("/api/v1/countries/TST/with-coordinates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coordinate.latitude").value(90.0))
                .andExpect(jsonPath("$.coordinate.longitude").value(180.0));
    }

    @Test
    @DisplayName("GET /api/v1/countries - Response Contains All Required Fields")
    void testGetAllCountries_RequiredFields() throws Exception {
        List<Country> mockCountries = Arrays.asList(
                createMockCountry(1L, "United States", "USA"));

        when(countryRepository.findAllByOrderByIso3AscWithoutCoordinates()).thenReturn(mockCountries);

        mockMvc.perform(get("/api/v1/countries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].name").exists())
                .andExpect(jsonPath("$[0].iso3").exists());
    }

    @Test
    @DisplayName("GET /api/v1/countries/{iso3}/with-coordinates - Response Contains All Required Fields")
    void testGetCountryWithCoordinates_RequiredFields() throws Exception {
        Country mockCountry = createMockCountryWithCoordinates(1L, "United States", "USA", 37.0902, -95.7129);
        when(countryRepository.findByIso3("USA")).thenReturn(Optional.of(mockCountry));

        mockMvc.perform(get("/api/v1/countries/USA/with-coordinates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").exists())
                .andExpect(jsonPath("$.iso3").exists())
                .andExpect(jsonPath("$.coordinate").exists())
                .andExpect(jsonPath("$.coordinate.latitude").exists())
                .andExpect(jsonPath("$.coordinate.longitude").exists());
    }
}
