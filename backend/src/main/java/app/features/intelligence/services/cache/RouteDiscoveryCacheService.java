package app.features.intelligence.services.cache;

import app.features.coordinate.CoordinateDTO;
import app.features.tariffs.entities.Country;
import app.features.tariffs.entities.TariffMeasure;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Supplier;

/**
 * Service for caching route discovery data.
 * Extracted from CheapestRouteDiscoveryService to follow Single Responsibility Principle.
 * 
 * Handles caching of:
 * - Tariff measures
 * - Country lists
 * - Coordinates
 * - Preferred export countries
 */
@Service
public class RouteDiscoveryCacheService {
    
    private static final Duration DEFAULT_CACHE_TTL = Duration.ofMinutes(15);
    
    private final ConcurrentMap<String, CacheEntry<List<TariffMeasure>>> tariffMeasureCache = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, CacheEntry<List<Country>>> countryCache = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, CacheEntry<Optional<CoordinateDTO>>> coordinateCache = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, CacheEntry<List<String>>> preferredExportsCache = new ConcurrentHashMap<>();
    
    /**
     * Get cached tariff measures or load them if not cached or expired.
     * 
     * @param importIso3 Import country ISO3 code
     * @param htsCode HTS code
     * @param loader Supplier to load data if not cached
     * @return List of tariff measures
     */
    public List<TariffMeasure> getCachedTariffMeasures(String importIso3, String htsCode, Supplier<List<TariffMeasure>> loader) {
        String key = importIso3.toUpperCase() + "|" + htsCode.toUpperCase();
        return getCachedValue(key, tariffMeasureCache, loader, DEFAULT_CACHE_TTL);
    }
    
    /**
     * Get cached countries or load them if not cached or expired.
     * 
     * @param loader Supplier to load data if not cached
     * @return List of countries
     */
    public List<Country> getCachedCountries(Supplier<List<Country>> loader) {
        return getCachedValue("ALL", countryCache, loader, DEFAULT_CACHE_TTL);
    }
    
    /**
     * Get cached coordinate or load it if not cached or expired.
     * 
     * @param iso3 Country ISO3 code
     * @param loader Supplier to load data if not cached
     * @return Optional coordinate DTO
     */
    public Optional<CoordinateDTO> getCachedCoordinate(String iso3, Supplier<Optional<CoordinateDTO>> loader) {
        String key = iso3.toUpperCase();
        return getCachedValue(key, coordinateCache, loader, DEFAULT_CACHE_TTL);
    }
    
    /**
     * Get cached preferred exports or load them if not cached or expired.
     * 
     * @param importIso3 Import country ISO3 code
     * @param loader Supplier to load data if not cached
     * @return List of preferred export country ISO3 codes
     */
    public List<String> getCachedPreferredExports(String importIso3, Supplier<List<String>> loader) {
        String key = importIso3.toUpperCase();
        return getCachedValue(key, preferredExportsCache, loader, DEFAULT_CACHE_TTL);
    }
    
    /**
     * Generic cache get-or-load method.
     * 
     * @param key Cache key
     * @param cache The cache map to use
     * @param loader Supplier to load data if not cached
     * @param ttl Time-to-live for the cache entry
     * @return Cached or loaded value
     */
    private <T> T getCachedValue(String key, ConcurrentMap<String, CacheEntry<T>> cache,
            Supplier<T> loader, Duration ttl) {
        CacheEntry<T> existing = cache.get(key);
        if (existing != null && !existing.isExpired()) {
            return existing.value();
        }
        T value = loader.get();
        cache.put(key, new CacheEntry<>(value, ttl));
        return value;
    }
    
    /**
     * Clear all caches. Useful for testing or when data changes.
     */
    public void clearAllCaches() {
        tariffMeasureCache.clear();
        countryCache.clear();
        coordinateCache.clear();
        preferredExportsCache.clear();
    }
    
    /**
     * Cache entry with expiration time.
     */
    private static final class CacheEntry<T> {
        private final T value;
        private final Instant expiresAt;
        
        CacheEntry(T value, Duration ttl) {
            this.value = value;
            this.expiresAt = Instant.now().plus(ttl);
        }
        
        boolean isExpired() {
            return Instant.now().isAfter(expiresAt);
        }
        
        T value() {
            return value;
        }
    }
}

