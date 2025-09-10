package app.features.currency;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entity representing exchange rates between currencies.
 * Stores historical exchange rate data for deterministic tariff calculations.
 */
@Entity
@Table(name = "exchange_rates", indexes = {
        @Index(name = "idx_currencies_date", columnList = "base_currency, counter_currency, date_effective"),
        @Index(name = "idx_date_effective", columnList = "date_effective")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uq_rate_base_counter_date", columnNames = { "base_currency",
                "counter_currency", "date_effective" })
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExchangeRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Base currency code (e.g., "USD", "EUR")
     */
    @Column(name = "base_currency", nullable = false, length = 3)
    private String baseCurrency;

    /**
     * Counter currency code (e.g., "USD", "EUR")
     */
    @Column(name = "counter_currency", nullable = false, length = 3)
    private String counterCurrency;

    /**
     * Exchange rate value (1 unit of base currency = rate units of counter
     * currency)
     */
    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal rate;

    /**
     * Date when this rate becomes effective
     */
    @Column(name = "date_effective", nullable = false)
    private LocalDate dateEffective;

    /**
     * Source of the exchange rate (e.g., "ECB", "CUSTOM_UPLOAD", "API")
     */
    @Column(nullable = false, length = 50)
    private String source;

    /**
     * When this rate record was created
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * When this rate record was last updated
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Creates a currency pair identifier for this exchange rate
     */
    public String getCurrencyPair() {
        return baseCurrency + "/" + counterCurrency;
    }

    /**
     * Checks if this rate is for the given currency pair
     */
    public boolean isForCurrencyPair(String base, String counter) {
        return baseCurrency.equals(base) && counterCurrency.equals(counter);
    }
}
