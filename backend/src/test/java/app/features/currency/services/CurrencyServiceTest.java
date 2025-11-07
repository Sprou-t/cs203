package app.features.currency.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import javax.money.CurrencyUnit;
import javax.money.Monetary;
import javax.money.MonetaryAmount;
import javax.money.UnknownCurrencyException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import app.features.currency.ExchangeRate;
import app.features.currency.ExchangeRateRepository;

public class CurrencyServiceTest {

    @Mock
    private ExchangeRateRepository exchangeRateRepository;

    @Mock
    private FrankfurterRateProvider frankfurterRateProvider;

    @InjectMocks
    private CurrencyService currencyService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    private ExchangeRate createMockExchangeRate(String base, String counter, BigDecimal rate, LocalDate date) {
        ExchangeRate exchangeRate = new ExchangeRate();
        exchangeRate.setBaseCurrency(base);
        exchangeRate.setCounterCurrency(counter);
        exchangeRate.setRate(rate);
        exchangeRate.setDateEffective(date);
        exchangeRate.setSource("TEST");
        return exchangeRate;
    }

    @Test
    @DisplayName("Convert - Same Currency Returns Same Amount")
    void testConvert_SameCurrency() {
        CurrencyUnit usd = Monetary.getCurrency("USD");
        MonetaryAmount amount = Monetary.getDefaultAmountFactory()
                .setCurrency(usd)
                .setNumber(100)
                .create();

        MonetaryAmount result = currencyService.convert(amount, usd, LocalDate.now());

        assertEquals(amount, result);
        assertEquals("USD", result.getCurrency().getCurrencyCode());
        assertEquals(100, result.getNumber().intValue());
    }

    @Test
    @DisplayName("Convert - Using Stored Exchange Rate")
    void testConvert_WithStoredRate() {
        LocalDate testDate = LocalDate.of(2024, 11, 1);
        ExchangeRate storedRate = createMockExchangeRate("USD", "EUR", new BigDecimal("0.85"), testDate);

        when(exchangeRateRepository.findByBaseCurrencyAndCounterCurrencyAndDateEffective("USD", "EUR", testDate))
                .thenReturn(Optional.of(storedRate));

        CurrencyUnit usd = Monetary.getCurrency("USD");
        CurrencyUnit eur = Monetary.getCurrency("EUR");
        MonetaryAmount usdAmount = Monetary.getDefaultAmountFactory()
                .setCurrency(usd)
                .setNumber(100)
                .create();

        MonetaryAmount result = currencyService.convert(usdAmount, eur, testDate);

        assertNotNull(result);
        assertEquals("EUR", result.getCurrency().getCurrencyCode());
        assertThat(result.getNumber().numberValue(BigDecimal.class))
                .isEqualByComparingTo(new BigDecimal("85.00"));
        verify(exchangeRateRepository).findByBaseCurrencyAndCounterCurrencyAndDateEffective("USD", "EUR", testDate);
    }

    @Test
    @DisplayName("Convert - Fallback to Frankfurter When Not in DB")
    void testConvert_FallbackToFrankfurter() {
        LocalDate testDate = LocalDate.of(2024, 11, 1);

        when(exchangeRateRepository.findByBaseCurrencyAndCounterCurrencyAndDateEffective("USD", "EUR", testDate))
                .thenReturn(Optional.empty());

        FrankfurterRateProvider.RateQuote quote = new FrankfurterRateProvider.RateQuote(
                new BigDecimal("0.85"), testDate);
        when(frankfurterRateProvider.fetchRateWithDate("USD", "EUR", testDate))
                .thenReturn(quote);

        ExchangeRate savedRate = createMockExchangeRate("USD", "EUR", new BigDecimal("0.85"), testDate);
        when(exchangeRateRepository.save(any(ExchangeRate.class)))
                .thenReturn(savedRate);

        CurrencyUnit usd = Monetary.getCurrency("USD");
        CurrencyUnit eur = Monetary.getCurrency("EUR");
        MonetaryAmount usdAmount = Monetary.getDefaultAmountFactory()
                .setCurrency(usd)
                .setNumber(100)
                .create();

        MonetaryAmount result = currencyService.convert(usdAmount, eur, testDate);

        assertNotNull(result);
        assertEquals("EUR", result.getCurrency().getCurrencyCode());
        assertThat(result.getNumber().numberValue(BigDecimal.class))
                .isEqualByComparingTo(new BigDecimal("85.00"));
        verify(frankfurterRateProvider).fetchRateWithDate("USD", "EUR", testDate);
        verify(exchangeRateRepository).save(any(ExchangeRate.class));
    }

    @Test
    @DisplayName("GetExchangeRate - Returns Stored Rate")
    void testGetExchangeRate_StoredRate() {
        LocalDate testDate = LocalDate.of(2024, 11, 1);
        ExchangeRate storedRate = createMockExchangeRate("USD", "EUR", new BigDecimal("0.85"), testDate);

        when(exchangeRateRepository.findByBaseCurrencyAndCounterCurrencyAndDateEffective("USD", "EUR", testDate))
                .thenReturn(Optional.of(storedRate));

        Optional<ExchangeRate> result = currencyService.getExchangeRate("USD", "EUR", testDate);

        assertTrue(result.isPresent());
        assertEquals("USD", result.get().getBaseCurrency());
        assertEquals("EUR", result.get().getCounterCurrency());
        assertEquals(new BigDecimal("0.85"), result.get().getRate());
    }

    @Test
    @DisplayName("GetExchangeRate - Fallback to Frankfurter")
    void testGetExchangeRate_FallbackToFrankfurter() {
        LocalDate testDate = LocalDate.of(2024, 11, 1);

        when(exchangeRateRepository.findByBaseCurrencyAndCounterCurrencyAndDateEffective("USD", "GBP", testDate))
                .thenReturn(Optional.empty());

        FrankfurterRateProvider.RateQuote quote = new FrankfurterRateProvider.RateQuote(
                new BigDecimal("0.75"), testDate);
        when(frankfurterRateProvider.fetchRateWithDate("USD", "GBP", testDate))
                .thenReturn(quote);

        ExchangeRate savedRate = createMockExchangeRate("USD", "GBP", new BigDecimal("0.75"), testDate);
        when(exchangeRateRepository.save(any(ExchangeRate.class)))
                .thenReturn(savedRate);

        Optional<ExchangeRate> result = currencyService.getExchangeRate("USD", "GBP", testDate);

        assertTrue(result.isPresent());
        assertEquals("USD", result.get().getBaseCurrency());
        assertEquals("GBP", result.get().getCounterCurrency());
        assertEquals(new BigDecimal("0.75"), result.get().getRate());
        verify(frankfurterRateProvider).fetchRateWithDate("USD", "GBP", testDate);
    }

    @Test
    @DisplayName("GetExchangeRate - Returns Empty When Provider Fails")
    void testGetExchangeRate_ProviderFails() {
        LocalDate testDate = LocalDate.of(2024, 11, 1);

        when(exchangeRateRepository.findByBaseCurrencyAndCounterCurrencyAndDateEffective("USD", "XYZ", testDate))
                .thenReturn(Optional.empty());

        when(frankfurterRateProvider.fetchRateWithDate("USD", "XYZ", testDate))
                .thenThrow(new IllegalStateException("Rate not available"));

        Optional<ExchangeRate> result = currencyService.getExchangeRate("USD", "XYZ", testDate);

        assertFalse(result.isPresent());
        verify(frankfurterRateProvider).fetchRateWithDate("USD", "XYZ", testDate);
    }

    @Test
    @DisplayName("SaveExchangeRate - Creates New Rate")
    void testSaveExchangeRate_NewRate() {
        LocalDate testDate = LocalDate.of(2024, 11, 1);

        when(exchangeRateRepository.findByBaseCurrencyAndCounterCurrencyAndDateEffective("USD", "EUR", testDate))
                .thenReturn(Optional.empty());

        ExchangeRate savedRate = createMockExchangeRate("USD", "EUR", new BigDecimal("0.85"), testDate);
        when(exchangeRateRepository.save(any(ExchangeRate.class)))
                .thenReturn(savedRate);

        ExchangeRate result = currencyService.saveExchangeRate("USD", "EUR", new BigDecimal("0.85"),
                testDate, "MANUAL");

        assertNotNull(result);
        assertEquals("USD", result.getBaseCurrency());
        assertEquals("EUR", result.getCounterCurrency());
        assertEquals(new BigDecimal("0.85"), result.getRate());
        verify(exchangeRateRepository).save(any(ExchangeRate.class));
    }

    @Test
    @DisplayName("SaveExchangeRate - Updates Existing Rate")
    void testSaveExchangeRate_UpdateExisting() {
        LocalDate testDate = LocalDate.of(2024, 11, 1);
        ExchangeRate existingRate = createMockExchangeRate("USD", "EUR", new BigDecimal("0.80"), testDate);

        when(exchangeRateRepository.findByBaseCurrencyAndCounterCurrencyAndDateEffective("USD", "EUR", testDate))
                .thenReturn(Optional.of(existingRate));

        ExchangeRate updatedRate = createMockExchangeRate("USD", "EUR", new BigDecimal("0.85"), testDate);
        when(exchangeRateRepository.save(any(ExchangeRate.class)))
                .thenReturn(updatedRate);

        ExchangeRate result = currencyService.saveExchangeRate("USD", "EUR", new BigDecimal("0.85"),
                testDate, "MANUAL");

        assertNotNull(result);
        assertEquals(new BigDecimal("0.85"), result.getRate());
        verify(exchangeRateRepository).save(any(ExchangeRate.class));
    }

    @Test
    @DisplayName("CreateMoney - Creates MonetaryAmount with BigDecimal")
    void testCreateMoney_BigDecimal() {
        MonetaryAmount amount = currencyService.createMoney(new BigDecimal("100.50"), "USD");

        assertNotNull(amount);
        assertEquals("USD", amount.getCurrency().getCurrencyCode());
        assertThat(amount.getNumber().numberValue(BigDecimal.class))
                .isEqualByComparingTo(new BigDecimal("100.50"));
    }

    @Test
    @DisplayName("CreateMoney - Creates MonetaryAmount with Double")
    void testCreateMoney_Double() {
        MonetaryAmount amount = currencyService.createMoney(100.50, "EUR");

        assertNotNull(amount);
        assertEquals("EUR", amount.getCurrency().getCurrencyCode());
        assertEquals(100.50, amount.getNumber().doubleValue(), 0.01);
    }

    @Test
    @DisplayName("CreateMoney - Throws Exception for Invalid Currency")
    void testCreateMoney_InvalidCurrency() {
        assertThrows(UnknownCurrencyException.class, () -> {
            currencyService.createMoney(new BigDecimal("100"), "INVALID");
        });
    }

    @Test
    @DisplayName("IsCurrencySupported - Returns True for Valid Currency")
    void testIsCurrencySupported_ValidCurrency() {
        assertTrue(currencyService.isCurrencySupported("USD"));
        assertTrue(currencyService.isCurrencySupported("EUR"));
        assertTrue(currencyService.isCurrencySupported("GBP"));
        assertTrue(currencyService.isCurrencySupported("JPY"));
    }

    @Test
    @DisplayName("IsCurrencySupported - Returns False for Invalid Currency")
    void testIsCurrencySupported_InvalidCurrency() {
        assertFalse(currencyService.isCurrencySupported("INVALID"));
        assertFalse(currencyService.isCurrencySupported("ABCD"));
        assertFalse(currencyService.isCurrencySupported(""));
    }

    @Test
    @DisplayName("Convert - Large Amount Conversion")
    void testConvert_LargeAmount() {
        LocalDate testDate = LocalDate.of(2024, 11, 1);
        ExchangeRate storedRate = createMockExchangeRate("USD", "EUR", new BigDecimal("0.85"), testDate);

        when(exchangeRateRepository.findByBaseCurrencyAndCounterCurrencyAndDateEffective("USD", "EUR", testDate))
                .thenReturn(Optional.of(storedRate));

        CurrencyUnit usd = Monetary.getCurrency("USD");
        CurrencyUnit eur = Monetary.getCurrency("EUR");
        MonetaryAmount usdAmount = Monetary.getDefaultAmountFactory()
                .setCurrency(usd)
                .setNumber(1000000)
                .create();

        MonetaryAmount result = currencyService.convert(usdAmount, eur, testDate);

        assertNotNull(result);
        assertEquals("EUR", result.getCurrency().getCurrencyCode());
        assertThat(result.getNumber().numberValue(BigDecimal.class))
                .isEqualByComparingTo(new BigDecimal("850000.00"));
    }

    @Test
    @DisplayName("Convert - Zero Amount")
    void testConvert_ZeroAmount() {
        LocalDate testDate = LocalDate.of(2024, 11, 1);
        ExchangeRate storedRate = createMockExchangeRate("USD", "EUR", new BigDecimal("0.85"), testDate);

        when(exchangeRateRepository.findByBaseCurrencyAndCounterCurrencyAndDateEffective("USD", "EUR", testDate))
                .thenReturn(Optional.of(storedRate));

        CurrencyUnit usd = Monetary.getCurrency("USD");
        CurrencyUnit eur = Monetary.getCurrency("EUR");
        MonetaryAmount usdAmount = Monetary.getDefaultAmountFactory()
                .setCurrency(usd)
                .setNumber(0)
                .create();

        MonetaryAmount result = currencyService.convert(usdAmount, eur, testDate);

        assertNotNull(result);
        assertEquals("EUR", result.getCurrency().getCurrencyCode());
        assertThat(result.getNumber().numberValue(BigDecimal.class))
                .isEqualByComparingTo(BigDecimal.ZERO.setScale(2));
    }

    @Test
    @DisplayName("Convert - Decimal Precision Handling")
    void testConvert_DecimalPrecision() {
        LocalDate testDate = LocalDate.of(2024, 11, 1);
        ExchangeRate storedRate = createMockExchangeRate("USD", "EUR", new BigDecimal("0.8503"), testDate);

        when(exchangeRateRepository.findByBaseCurrencyAndCounterCurrencyAndDateEffective("USD", "EUR", testDate))
                .thenReturn(Optional.of(storedRate));

        CurrencyUnit usd = Monetary.getCurrency("USD");
        CurrencyUnit eur = Monetary.getCurrency("EUR");
        MonetaryAmount usdAmount = Monetary.getDefaultAmountFactory()
                .setCurrency(usd)
                .setNumber(new BigDecimal("123.45"))
                .create();

        MonetaryAmount result = currencyService.convert(usdAmount, eur, testDate);

        assertNotNull(result);
        assertEquals("EUR", result.getCurrency().getCurrencyCode());
        // Result should be rounded to 2 decimal places
        assertEquals(2, result.getNumber().numberValue(BigDecimal.class).scale());
    }

    @Test
    @DisplayName("SaveExchangeRate - With Different Sources")
    void testSaveExchangeRate_DifferentSources() {
        LocalDate testDate = LocalDate.of(2024, 11, 1);

        when(exchangeRateRepository.findByBaseCurrencyAndCounterCurrencyAndDateEffective("USD", "EUR", testDate))
                .thenReturn(Optional.empty());

        ExchangeRate frankfurterRate = createMockExchangeRate("USD", "EUR", new BigDecimal("0.85"), testDate);
        frankfurterRate.setSource("FRANKFURTER");

        when(exchangeRateRepository.save(any(ExchangeRate.class)))
                .thenReturn(frankfurterRate);

        ExchangeRate result = currencyService.saveExchangeRate("USD", "EUR", new BigDecimal("0.85"),
                testDate, "FRANKFURTER");

        assertNotNull(result);
        assertEquals("FRANKFURTER", result.getSource());
    }

    @Test
    @DisplayName("Convert - Multiple Currency Pairs")
    void testConvert_MultipleCurrencyPairs() {
        LocalDate testDate = LocalDate.of(2024, 11, 1);

        // USD to EUR
        ExchangeRate usdEurRate = createMockExchangeRate("USD", "EUR", new BigDecimal("0.85"), testDate);
        when(exchangeRateRepository.findByBaseCurrencyAndCounterCurrencyAndDateEffective("USD", "EUR", testDate))
                .thenReturn(Optional.of(usdEurRate));

        // USD to GBP
        ExchangeRate usdGbpRate = createMockExchangeRate("USD", "GBP", new BigDecimal("0.75"), testDate);
        when(exchangeRateRepository.findByBaseCurrencyAndCounterCurrencyAndDateEffective("USD", "GBP", testDate))
                .thenReturn(Optional.of(usdGbpRate));

        CurrencyUnit usd = Monetary.getCurrency("USD");
        MonetaryAmount usdAmount = Monetary.getDefaultAmountFactory()
                .setCurrency(usd)
                .setNumber(100)
                .create();

        // Convert to EUR
        MonetaryAmount eurResult = currencyService.convert(usdAmount, Monetary.getCurrency("EUR"), testDate);
        assertThat(eurResult.getNumber().numberValue(BigDecimal.class))
                .isEqualByComparingTo(new BigDecimal("85.00"));

        // Convert to GBP
        MonetaryAmount gbpResult = currencyService.convert(usdAmount, Monetary.getCurrency("GBP"), testDate);
        assertThat(gbpResult.getNumber().numberValue(BigDecimal.class))
                .isEqualByComparingTo(new BigDecimal("75.00"));
    }
}
