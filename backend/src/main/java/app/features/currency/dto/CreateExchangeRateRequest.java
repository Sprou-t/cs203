package app.features.currency.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateExchangeRateRequest {

    @NotBlank(message = "Base currency is required")
    @Size(min = 3, max = 3, message = "Base currency must be exactly 3 characters")
    @Pattern(regexp = "^[A-Z]{3}$", message = "Base currency must be 3 uppercase letters")
    private String baseCurrency;

    @NotBlank(message = "Counter currency is required")
    @Size(min = 3, max = 3, message = "Counter currency must be exactly 3 characters")
    @Pattern(regexp = "^[A-Z]{3}$", message = "Counter currency must be 3 uppercase letters")
    private String counterCurrency;

    @NotNull(message = "Exchange rate is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Exchange rate must be positive")
    private BigDecimal rate;

    @NotNull(message = "Effective date is required")
    private LocalDate dateEffective;

    @NotBlank(message = "Source is required")
    @Size(max = 50, message = "Source must not exceed 50 characters")
    private String source;
}
