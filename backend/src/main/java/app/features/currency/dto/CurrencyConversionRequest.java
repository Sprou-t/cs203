package app.features.currency.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

@Data
public class CurrencyConversionRequest {
    private BigDecimal amount;
    private String fromCurrency;
    private String toCurrency;
    private LocalDate date;

    public LocalDate getDate() {
        return date != null ? date : LocalDate.now();
    }
}
