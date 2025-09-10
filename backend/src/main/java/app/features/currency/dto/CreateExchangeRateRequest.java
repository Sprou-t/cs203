package app.features.currency.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

@Data
public class CreateExchangeRateRequest {
    private String baseCurrency;
    private String counterCurrency;
    private BigDecimal rate;
    private LocalDate dateEffective;
    private String source;
}
