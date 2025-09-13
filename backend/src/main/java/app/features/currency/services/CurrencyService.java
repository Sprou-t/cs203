package app.features.currency.services;

import app.features.currency.ExchangeRate;
import app.features.currency.ExchangeRateRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Optional;
import javax.money.CurrencyUnit;
import javax.money.Monetary;
import javax.money.MonetaryAmount;
import javax.money.UnknownCurrencyException;
import javax.money.convert.CurrencyConversion;
import javax.money.convert.MonetaryConversions;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CurrencyService {

    private final ExchangeRateRepository exchangeRateRepository;
    private final FrankfurterRateProvider frankfurterRateProvider;

    public MonetaryAmount convert(MonetaryAmount amount, CurrencyUnit targetCurrency, LocalDate conversionDate) {
        if (amount.getCurrency().equals(targetCurrency)) {
            return amount;
        }

        String fromCurrency = amount.getCurrency().getCurrencyCode();
        String toCurrency = targetCurrency.getCurrencyCode();

        Optional<ExchangeRate> storedRate = exchangeRateRepository
                .findByBaseCurrencyAndCounterCurrencyAndDateEffective(fromCurrency, toCurrency, conversionDate);

        if (storedRate.isPresent()) {
            ExchangeRate rate = storedRate.get();
            log.debug("Using stored exchange rate {} for {} -> {} on {}",
                    rate.getRate(), fromCurrency, toCurrency, conversionDate);

            BigDecimal convertedValue = amount.getNumber().numberValueExact(BigDecimal.class)
                    .multiply(rate.getRate())
                    .setScale(2, RoundingMode.HALF_UP);

            return Monetary.getDefaultAmountFactory()
                    .setCurrency(targetCurrency)
                    .setNumber(convertedValue)
                    .create();
        } else {
            // Fallback: fetch exact-date (or API's effective date), persist, and use
            try {
                FrankfurterRateProvider.RateQuote quote = frankfurterRateProvider.fetchRateWithDate(fromCurrency,
                        toCurrency, conversionDate);
                ExchangeRate saved = saveExchangeRate(fromCurrency, toCurrency, quote.rate(), quote.effectiveDate(),
                        "FRANKFURTER");

                BigDecimal convertedValue = amount.getNumber().numberValueExact(BigDecimal.class)
                        .multiply(saved.getRate())
                        .setScale(2, RoundingMode.HALF_UP);

                return Monetary.getDefaultAmountFactory()
                        .setCurrency(targetCurrency)
                        .setNumber(convertedValue)
                        .create();
            } catch (Exception e) {
                log.warn("Frankfurter fallback failed for {} -> {} on {}: {}", fromCurrency, toCurrency, conversionDate,
                        e.getMessage());
                try {
                    CurrencyConversion conversion = MonetaryConversions.getConversion(targetCurrency);
                    return amount.with(conversion);
                } catch (Exception e2) {
                    log.error("Failed to convert {} to {} using default provider", fromCurrency, toCurrency, e2);
                    throw new CurrencyConversionException(
                            "Unable to convert from " + fromCurrency + " to " + toCurrency, e2);
                }
            }
        }
    }

    public Optional<ExchangeRate> getExchangeRate(String fromCurrency, String toCurrency, LocalDate date) {
        // Exact-date lookup first
        Optional<ExchangeRate> existing = exchangeRateRepository
                .findByBaseCurrencyAndCounterCurrencyAndDateEffective(fromCurrency, toCurrency, date);
        if (existing.isPresent()) {
            return existing;
        }
        // Fallback to Frankfurter; persist and return
        try {
            FrankfurterRateProvider.RateQuote quote = frankfurterRateProvider
                    .fetchRateWithDate(fromCurrency, toCurrency, date);
            ExchangeRate saved = saveExchangeRate(fromCurrency, toCurrency, quote.rate(), quote.effectiveDate(),
                    "FRANKFURTER");
            return Optional.of(saved);
        } catch (Exception e) {
            log.warn("No rate found in DB and provider failed for {} -> {} on {}: {}",
                    fromCurrency, toCurrency, date, e.getMessage());
            return Optional.empty();
        }
    }

    public ExchangeRate saveExchangeRate(String baseCurrency, String counterCurrency,
            BigDecimal rate, LocalDate effectiveDate, String source) {
        Optional<ExchangeRate> existing = exchangeRateRepository
                .findByBaseCurrencyAndCounterCurrencyAndDateEffective(
                        baseCurrency, counterCurrency, effectiveDate);

        ExchangeRate er = existing.orElseGet(ExchangeRate::new);
        er.setBaseCurrency(baseCurrency);
        er.setCounterCurrency(counterCurrency);
        er.setDateEffective(effectiveDate);
        er.setSource(source);
        er.setRate(rate);
        return exchangeRateRepository.save(er);
    }

    public MonetaryAmount createMoney(BigDecimal amount, String currencyCode) {
        CurrencyUnit currency = Monetary.getCurrency(currencyCode);
        return Monetary.getDefaultAmountFactory()
                .setCurrency(currency)
                .setNumber(amount)
                .create();
    }

    public MonetaryAmount createMoney(double amount, String currencyCode) {
        return createMoney(BigDecimal.valueOf(amount), currencyCode);
    }

    public boolean isCurrencySupported(String currencyCode) {
        try {
            Monetary.getCurrency(currencyCode);
            return true;
        } catch (UnknownCurrencyException e) {
            return false;
        }
    }

    public static class CurrencyConversionException extends RuntimeException {
        public CurrencyConversionException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
