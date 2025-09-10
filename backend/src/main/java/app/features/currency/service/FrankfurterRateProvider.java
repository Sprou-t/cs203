package app.features.currency.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * Lightweight client for Frankfurter (JSON wrapper over ECB rates).
 * Docs: https://www.frankfurter.app/docs/
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class FrankfurterRateProvider {

    private final RestTemplate restTemplate = new RestTemplate();

    public record FrankfurterResponse(String base, String date, Map<String, BigDecimal> rates) {
    }

    public record RateQuote(BigDecimal rate, LocalDate effectiveDate) {
    }

    /**
     * Fetch a direct rate A->B for a given date.
     * Frankfurter supports non-EUR base; it triangulates internally.
     */
    public RateQuote fetchRateWithDate(String baseCurrency, String counterCurrency, LocalDate date) {
        String url = String.format("https://api.frankfurter.app/%s?from=%s&to=%s",
                date, baseCurrency, counterCurrency);
        ResponseEntity<FrankfurterResponse> resp = restTemplate.getForEntity(url, FrankfurterResponse.class);
        FrankfurterResponse body = resp.getBody();
        if (body == null || body.rates() == null || !body.rates().containsKey(counterCurrency)) {
            throw new IllegalStateException(
                    "Rate not available from Frankfurter for " + baseCurrency + "->" + counterCurrency + " on " + date);
        }
        BigDecimal rate = body.rates().get(counterCurrency);
        LocalDate effective = LocalDate.parse(body.date());
        return new RateQuote(rate, effective);
    }
}
