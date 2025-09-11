package app.features.currency;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Repository for ExchangeRate entities.
 * Provides methods to find exchange rates for specific currency pairs and
 * dates.
 */
@Repository
public interface ExchangeRateRepository extends JpaRepository<ExchangeRate, Long> {

    // Removed nearest-prior lookups; we use exact-date + provider fallback now

    /**
     * Finds the exact exchange rate for a currency pair on a specific date.
     */
    Optional<ExchangeRate> findByBaseCurrencyAndCounterCurrencyAndDateEffective(
            String baseCurrency, String counterCurrency, LocalDate dateEffective);
}
