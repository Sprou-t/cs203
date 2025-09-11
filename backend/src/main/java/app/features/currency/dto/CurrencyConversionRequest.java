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
public class CurrencyConversionRequest {

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Amount must be positive")
    private BigDecimal amount;

    @NotBlank(message = "From currency is required")
    @Size(min = 3, max = 3, message = "From currency must be exactly 3 characters")
    @Pattern(regexp = "^[A-Z]{3}$", message = "From currency must be 3 uppercase letters")
    private String fromCurrency;

    @NotBlank(message = "To currency is required")
    @Size(min = 3, max = 3, message = "To currency must be exactly 3 characters")
    @Pattern(regexp = "^[A-Z]{3}$", message = "To currency must be 3 uppercase letters")
    private String toCurrency;

    // Date is optional - defaults to today if not provided
    private LocalDate date;

    public LocalDate getDate() {
        return date != null ? date : LocalDate.now();
    }
}
