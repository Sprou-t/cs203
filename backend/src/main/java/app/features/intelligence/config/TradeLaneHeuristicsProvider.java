package app.features.intelligence.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Loads a simple mapping of preferred export countries per import country from
 * a JSON resource on the classpath. This provides a lightweight way to inject
 * trade-lane heuristics without database changes.
 */
@Component
public class TradeLaneHeuristicsProvider {

    private static final Logger LOGGER = LoggerFactory.getLogger(TradeLaneHeuristicsProvider.class);
    private static final String RESOURCE_PATH = "heuristics/trade-lane-heuristics.json";

    private final Map<String, List<String>> preferredExports = new ConcurrentHashMap<>();

    public TradeLaneHeuristicsProvider(ObjectMapper objectMapper) {
        ClassPathResource resource = new ClassPathResource(RESOURCE_PATH);
        if (!resource.exists()) {
            LOGGER.warn("Trade lane heuristics file not found at {}. Discovery will rely on live data only.",
                    RESOURCE_PATH);
            return;
        }

        try (InputStream in = resource.getInputStream()) {
            Map<String, List<String>> loaded = objectMapper.readValue(
                    in, new TypeReference<Map<String, List<String>>>() {
                    });
            preferredExports.putAll(loaded);
            LOGGER.info("Loaded trade lane heuristics for {} import countries", preferredExports.size());
        } catch (IOException e) {
            LOGGER.error("Failed to load trade lane heuristics from {}", RESOURCE_PATH, e);
        }
    }

    /**
     * Returns the configured preferred export countries for the given import ISO3,
     * or an empty list if none are configured.
     */
    public List<String> getPreferredExports(String importIso3) {
        if (importIso3 == null) {
            return Collections.emptyList();
        }
        return preferredExports.getOrDefault(importIso3.toUpperCase(), Collections.emptyList());
    }
}
