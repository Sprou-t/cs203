package app.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestTemplate;
import org.zalando.jackson.datatype.money.MoneyModule;

/**
 * Configuration for JavaMoney (JSR 354) integration.
 * Sets up proper JSON serialization/deserialization and formatting for monetary
 * amounts.
 */
@Configuration
public class MoneyConfig {

    /**
     * Configure Jackson ObjectMapper to handle JavaMoney types properly.
     */
    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        // Support JavaMoney types
        mapper.registerModule(new MoneyModule());
        // Support Java 8 date/time (LocalDate, LocalDateTime, etc.)
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }

    /**
     * Configure RestTemplate for external API calls.
     * Used by currency rate providers to fetch exchange rates.
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
