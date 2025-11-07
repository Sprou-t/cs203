package app.features.currency.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import javax.money.CurrencyUnit;
import javax.money.Monetary;
import javax.money.MonetaryAmount;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import app.exceptions.GlobalExceptionHandler;
import app.features.currency.ExchangeRate;
import app.features.currency.dto.CreateExchangeRateRequest;
import app.features.currency.dto.CurrencyConversionRequest;
import app.features.currency.services.CurrencyService;

public class CurrencyControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CurrencyService currencyService;

    @InjectMocks
    private CurrencyController currencyController;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(currencyController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    private ExchangeRate createMockExchangeRate() {
        ExchangeRate rate = new ExchangeRate();
        rate.setId(1L);
        rate.setBaseCurrency("USD");
        rate.setCounterCurrency("EUR");
        rate.setRate(new BigDecimal("0.85"));
        rate.setDateEffective(LocalDate.of(2024, 11, 1));
        rate.setSource("MANUAL");
        return rate;
    }

    @Test
    @DisplayName("GET /api/v1/currency/exchange-rates - Get Exchange Rate Success")
    void testGetExchangeRate_Success() throws Exception {
        ExchangeRate mockRate = createMockExchangeRate();
        when(currencyService.getExchangeRate("USD", "EUR", LocalDate.of(2024, 11, 1)))
                .thenReturn(Optional.of(mockRate));

        mockMvc.perform(get("/api/v1/currency/exchange-rates")
                .param("fromCurrency", "USD")
                .param("toCurrency", "EUR")
                .param("date", "2024-11-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.baseCurrency").value("USD"))
                .andExpect(jsonPath("$.counterCurrency").value("EUR"))
                .andExpect(jsonPath("$.rate").value(0.85));
    }

    @Test
    @DisplayName("GET /api/v1/currency/exchange-rates - Get Exchange Rate Not Found")
    void testGetExchangeRate_NotFound() throws Exception {
        when(currencyService.getExchangeRate("USD", "XYZ", LocalDate.now()))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/currency/exchange-rates")
                .param("fromCurrency", "USD")
                .param("toCurrency", "XYZ"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/v1/currency/exchange-rates - Without Date Parameter")
    void testGetExchangeRate_WithoutDate() throws Exception {
        ExchangeRate mockRate = createMockExchangeRate();
        mockRate.setDateEffective(LocalDate.now());

        when(currencyService.getExchangeRate(eq("USD"), eq("EUR"), any(LocalDate.class)))
                .thenReturn(Optional.of(mockRate));

        mockMvc.perform(get("/api/v1/currency/exchange-rates")
                .param("fromCurrency", "USD")
                .param("toCurrency", "EUR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.baseCurrency").value("USD"))
                .andExpect(jsonPath("$.counterCurrency").value("EUR"));
    }

    @Test
    @DisplayName("POST /api/v1/currency/exchange-rates - Create Exchange Rate Success")
    void testCreateExchangeRate_Success() throws Exception {
        CreateExchangeRateRequest request = new CreateExchangeRateRequest();
        request.setBaseCurrency("USD");
        request.setCounterCurrency("EUR");
        request.setRate(new BigDecimal("0.85"));
        request.setDateEffective(LocalDate.of(2024, 11, 1));
        request.setSource("MANUAL");

        ExchangeRate mockRate = createMockExchangeRate();
        when(currencyService.saveExchangeRate("USD", "EUR", new BigDecimal("0.85"),
                LocalDate.of(2024, 11, 1), "MANUAL"))
                .thenReturn(mockRate);

        mockMvc.perform(post("/api/v1/currency/exchange-rates")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.baseCurrency").value("USD"))
                .andExpect(jsonPath("$.counterCurrency").value("EUR"))
                .andExpect(jsonPath("$.rate").value(0.85))
                .andExpect(jsonPath("$.source").value("MANUAL"));
    }

    @Test
    @DisplayName("POST /api/v1/currency/exchange-rates - Missing Required Fields")
    void testCreateExchangeRate_MissingFields() throws Exception {
        CreateExchangeRateRequest request = new CreateExchangeRateRequest();
        request.setBaseCurrency("USD");
        // Missing counterCurrency, rate, dateEffective, source

        mockMvc.perform(post("/api/v1/currency/exchange-rates")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/currency/convert - Convert Currency Success")
    void testConvertCurrency_Success() throws Exception {
        CurrencyConversionRequest request = new CurrencyConversionRequest();
        request.setAmount(new BigDecimal("100.00"));
        request.setFromCurrency("USD");
        request.setToCurrency("EUR");
        request.setDate(LocalDate.of(2024, 11, 1));

        // Mock the service methods
        MonetaryAmount sourceAmount = Monetary.getDefaultAmountFactory()
                .setCurrency("USD")
                .setNumber(new BigDecimal("100.00"))
                .create();

        MonetaryAmount convertedAmount = Monetary.getDefaultAmountFactory()
                .setCurrency("EUR")
                .setNumber(new BigDecimal("85.00"))
                .create();

        when(currencyService.createMoney(new BigDecimal("100.00"), "USD"))
                .thenReturn(sourceAmount);
        when(currencyService.convert(eq(sourceAmount), any(CurrencyUnit.class), eq(LocalDate.of(2024, 11, 1))))
                .thenReturn(convertedAmount);

        mockMvc.perform(post("/api/v1/currency/convert")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.originalAmount").value(100.00))
                .andExpect(jsonPath("$.fromCurrency").value("USD"))
                .andExpect(jsonPath("$.convertedAmount").value(85.00))
                .andExpect(jsonPath("$.toCurrency").value("EUR"));
    }

    @Test
    @DisplayName("POST /api/v1/currency/convert - Missing Required Fields")
    void testConvertCurrency_MissingFields() throws Exception {
        CurrencyConversionRequest request = new CurrencyConversionRequest();
        request.setAmount(new BigDecimal("100.00"));
        // Missing fromCurrency, toCurrency

        mockMvc.perform(post("/api/v1/currency/convert")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/currency/convert - Invalid Currency Code")
    void testConvertCurrency_InvalidCurrencyCode() throws Exception {
        CurrencyConversionRequest request = new CurrencyConversionRequest();
        request.setAmount(new BigDecimal("100.00"));
        request.setFromCurrency("USD");
        request.setToCurrency("INVALID");
        request.setDate(LocalDate.now());

        when(currencyService.createMoney(any(BigDecimal.class), eq("USD")))
                .thenThrow(new javax.money.UnknownCurrencyException("INVALID"));

        mockMvc.perform(post("/api/v1/currency/convert")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/currency/convert - Same Currency Conversion")
    void testConvertCurrency_SameCurrency() throws Exception {
        CurrencyConversionRequest request = new CurrencyConversionRequest();
        request.setAmount(new BigDecimal("100.00"));
        request.setFromCurrency("USD");
        request.setToCurrency("USD");
        request.setDate(LocalDate.now());

        MonetaryAmount amount = Monetary.getDefaultAmountFactory()
                .setCurrency("USD")
                .setNumber(new BigDecimal("100.00"))
                .create();

        when(currencyService.createMoney(new BigDecimal("100.00"), "USD"))
                .thenReturn(amount);
        when(currencyService.convert(eq(amount), any(CurrencyUnit.class), any(LocalDate.class)))
                .thenReturn(amount);

        mockMvc.perform(post("/api/v1/currency/convert")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.originalAmount").value(100.00))
                .andExpect(jsonPath("$.convertedAmount").value(100.00))
                .andExpect(jsonPath("$.fromCurrency").value("USD"))
                .andExpect(jsonPath("$.toCurrency").value("USD"));
    }

    @Test
    @DisplayName("POST /api/v1/currency/convert - Large Amount Conversion")
    void testConvertCurrency_LargeAmount() throws Exception {
        CurrencyConversionRequest request = new CurrencyConversionRequest();
        request.setAmount(new BigDecimal("1000000.00"));
        request.setFromCurrency("USD");
        request.setToCurrency("EUR");
        request.setDate(LocalDate.now());

        MonetaryAmount sourceAmount = Monetary.getDefaultAmountFactory()
                .setCurrency("USD")
                .setNumber(new BigDecimal("1000000.00"))
                .create();

        MonetaryAmount convertedAmount = Monetary.getDefaultAmountFactory()
                .setCurrency("EUR")
                .setNumber(new BigDecimal("850000.00"))
                .create();

        when(currencyService.createMoney(new BigDecimal("1000000.00"), "USD"))
                .thenReturn(sourceAmount);
        when(currencyService.convert(eq(sourceAmount), any(CurrencyUnit.class), any(LocalDate.class)))
                .thenReturn(convertedAmount);

        mockMvc.perform(post("/api/v1/currency/convert")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.originalAmount").value(1000000.00))
                .andExpect(jsonPath("$.convertedAmount").value(850000.00));
    }

    @Test
    @DisplayName("POST /api/v1/currency/convert - Zero Amount")
    void testConvertCurrency_ZeroAmount() throws Exception {
        CurrencyConversionRequest request = new CurrencyConversionRequest();
        request.setAmount(BigDecimal.ZERO);
        request.setFromCurrency("USD");
        request.setToCurrency("EUR");
        request.setDate(LocalDate.now());

        // Zero amount should fail validation
        mockMvc.perform(post("/api/v1/currency/convert")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/v1/currency/exchange-rates - Multiple Currency Pairs")
    void testGetExchangeRate_MultiplePairs() throws Exception {
        ExchangeRate usdEurRate = createMockExchangeRate();
        when(currencyService.getExchangeRate("USD", "EUR", LocalDate.now()))
                .thenReturn(Optional.of(usdEurRate));

        mockMvc.perform(get("/api/v1/currency/exchange-rates")
                .param("fromCurrency", "USD")
                .param("toCurrency", "EUR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.baseCurrency").value("USD"))
                .andExpect(jsonPath("$.counterCurrency").value("EUR"));

        ExchangeRate usdGbpRate = new ExchangeRate();
        usdGbpRate.setBaseCurrency("USD");
        usdGbpRate.setCounterCurrency("GBP");
        usdGbpRate.setRate(new BigDecimal("0.75"));
        usdGbpRate.setDateEffective(LocalDate.now());

        when(currencyService.getExchangeRate("USD", "GBP", LocalDate.now()))
                .thenReturn(Optional.of(usdGbpRate));

        mockMvc.perform(get("/api/v1/currency/exchange-rates")
                .param("fromCurrency", "USD")
                .param("toCurrency", "GBP"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.baseCurrency").value("USD"))
                .andExpect(jsonPath("$.counterCurrency").value("GBP"))
                .andExpect(jsonPath("$.rate").value(0.75));
    }

    @Test
    @DisplayName("POST /api/v1/currency/exchange-rates - Create With Different Sources")
    void testCreateExchangeRate_DifferentSources() throws Exception {
        CreateExchangeRateRequest request = new CreateExchangeRateRequest();
        request.setBaseCurrency("USD");
        request.setCounterCurrency("EUR");
        request.setRate(new BigDecimal("0.85"));
        request.setDateEffective(LocalDate.of(2024, 11, 1));
        request.setSource("FRANKFURTER");

        ExchangeRate mockRate = createMockExchangeRate();
        mockRate.setSource("FRANKFURTER");

        when(currencyService.saveExchangeRate("USD", "EUR", new BigDecimal("0.85"),
                LocalDate.of(2024, 11, 1), "FRANKFURTER"))
                .thenReturn(mockRate);

        mockMvc.perform(post("/api/v1/currency/exchange-rates")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.source").value("FRANKFURTER"));
    }

    @Test
    @DisplayName("POST /api/v1/currency/convert - Decimal Precision")
    void testConvertCurrency_DecimalPrecision() throws Exception {
        CurrencyConversionRequest request = new CurrencyConversionRequest();
        request.setAmount(new BigDecimal("123.456"));
        request.setFromCurrency("USD");
        request.setToCurrency("EUR");
        request.setDate(LocalDate.now());

        MonetaryAmount sourceAmount = Monetary.getDefaultAmountFactory()
                .setCurrency("USD")
                .setNumber(new BigDecimal("123.456"))
                .create();

        MonetaryAmount convertedAmount = Monetary.getDefaultAmountFactory()
                .setCurrency("EUR")
                .setNumber(new BigDecimal("104.94"))
                .create();

        when(currencyService.createMoney(new BigDecimal("123.456"), "USD"))
                .thenReturn(sourceAmount);
        when(currencyService.convert(eq(sourceAmount), any(CurrencyUnit.class), any(LocalDate.class)))
                .thenReturn(convertedAmount);

        mockMvc.perform(post("/api/v1/currency/convert")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.originalAmount").value(123.456))
                .andExpect(jsonPath("$.convertedAmount").value(104.94));
    }
}
