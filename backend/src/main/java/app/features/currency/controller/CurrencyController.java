package app.features.currency.controller;

import static app.utility.constants.ApiConstants.CURRENCY_CONTROLLER_BASE_PATH;

import app.features.currency.ExchangeRate;
import app.features.currency.dto.ConversionResult;
import app.features.currency.dto.CreateExchangeRateRequest;
import app.features.currency.dto.CurrencyConversionRequest;
import app.features.currency.service.CurrencyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import javax.money.MonetaryAmount;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller for currency and exchange rate operations.
 */
@RestController
@RequestMapping(CURRENCY_CONTROLLER_BASE_PATH)
@RequiredArgsConstructor
@Tag(name = "Currency Management", description = "APIs for managing currencies and exchange rates")
public class CurrencyController {

    private final CurrencyService currencyService;

    @GetMapping("/exchange-rates")
    @Operation(summary = "Get exchange rate for a specific currency pair and date")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved exchange rate"),
            @ApiResponse(responseCode = "404", description = "Exchange rate not found")
    })
    public ResponseEntity<ExchangeRate> getExchangeRate(
            @RequestParam String fromCurrency,
            @RequestParam String toCurrency,
            @RequestParam(required = false) LocalDate date) {

        LocalDate targetDate = date != null ? date : LocalDate.now();
        Optional<ExchangeRate> rate = currencyService.getExchangeRate(fromCurrency, toCurrency, targetDate);
        return rate.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/exchange-rates")
    @Operation(summary = "Create a new exchange rate")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Exchange rate created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data")
    })
    public ResponseEntity<ExchangeRate> createExchangeRate(@RequestBody CreateExchangeRateRequest request) {
        ExchangeRate exchangeRate = currencyService.saveExchangeRate(
                request.getBaseCurrency(),
                request.getCounterCurrency(),
                request.getRate(),
                request.getDateEffective(),
                request.getSource());
        return ResponseEntity.status(201).body(exchangeRate);
    }

    @PostMapping("/convert")
    @Operation(summary = "Convert an amount from one currency to another")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully converted amount"),
            @ApiResponse(responseCode = "400", description = "Invalid conversion request")
    })
    public ResponseEntity<ConversionResult> convertCurrency(@RequestBody CurrencyConversionRequest request) {
        try {
            MonetaryAmount sourceAmount = currencyService.createMoney(request.getAmount(), request.getFromCurrency());
            var targetCurrency = javax.money.Monetary.getCurrency(request.getToCurrency());
            MonetaryAmount convertedAmount = currencyService.convert(sourceAmount, targetCurrency, request.getDate());

            return ResponseEntity.ok(new ConversionResult(
                    request.getAmount(),
                    request.getFromCurrency(),
                    convertedAmount.getNumber().numberValueExact(BigDecimal.class),
                    request.getToCurrency(),
                    request.getDate()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
