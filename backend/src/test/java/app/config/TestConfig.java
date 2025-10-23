package app.config;

import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import app.features.coordinate.CoordinateRepository;
import app.features.tariffs.repositories.CountryRepository;

/**
 * Configuration class for tests.
 * Provides mock beans and necessary configuration for tests.
 */
@TestConfiguration
public class TestConfig {

    /**
     * Creates a mock CountryRepository for tests.
     */
    @Bean
    @Primary
    public CountryRepository countryRepository() {
        return Mockito.mock(CountryRepository.class);
    }

    /**
     * Creates a mock CoordinateRepository for tests.
     */
    @Bean
    @Primary
    public CoordinateRepository coordinateRepository() {
        return Mockito.mock(CoordinateRepository.class);
    }
}