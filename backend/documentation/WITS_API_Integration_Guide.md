# WITS API Integration Guide for Spring Boot

This guide provides step-by-step instructions to integrate the World Integrated Trade Solution (WITS) API into your Spring Boot application to fetch tariff price data.

## Table of Contents
1. [Dependencies](#1-dependencies)
2. [Configuration](#2-configuration)
3. [Data Models](#3-data-models)
4. [Service Layer](#4-service-layer)
5. [Controller Layer](#5-controller-layer)
6. [Application Properties](#6-application-properties)
7. [Usage Examples](#7-usage-examples)
8. [Error Handling](#8-error-handling)
9. [Testing](#9-testing)
10. [Important Notes](#10-important-notes)

## 1. Dependencies

Add these dependencies to your `pom.xml`:

```xml
<dependencies>
    <!-- Existing dependencies... -->
    
    <!-- Web and WebFlux for HTTP calls -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webflux</artifactId>
    </dependency>
    
    <!-- JSON processing -->
    <dependency>
        <groupId>com.fasterxml.jackson.core</groupId>
        <artifactId>jackson-databind</artifactId>
    </dependency>
    
    <!-- For reactive testing (optional) -->
    <dependency>
        <groupId>io.projectreactor</groupId>
        <artifactId>reactor-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

## 2. Configuration

Create a configuration class for the WITS API WebClient:

**File: `src/main/java/com/cs203/config/WitsApiConfig.java`**

```java
package com.cs203.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WitsApiConfig {
    
    @Value("${wits.api.base-url:https://wits.worldbank.org/API/V1}")
    private String baseUrl;
    
    @Bean
    public WebClient witsWebClient() {
        return WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.USER_AGENT, "SpringBoot-CS203-App")
                .build();
    }
}
```

## 3. Data Models

Create DTOs to handle the API responses:

**File: `src/main/java/com/cs203/features/tariffs/dto/TariffResponse.java`**

```java
package com.cs203.features.tariffs.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TariffResponse {
    private List<TariffData> data;
    private String status;
    private String message;
}
```

**File: `src/main/java/com/cs203/features/tariffs/dto/TariffData.java`**

```java
package com.cs203.features.tariffs.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TariffData {
    private String country;
    private String product;
    private String year;
    private String partner;
    private Double tariff;
    private String productcode;
    private String partnercode;
    private String countrycode;
    private String productdescription;
    private String partnerdescription;
    private String countrydescription;
    private String unit;
    private String tarifftype;
}
```

**File: `src/main/java/com/cs203/features/tariffs/dto/TariffRequest.java`**

```java
package com.cs203.features.tariffs.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class TariffRequest {
    
    @NotBlank(message = "Reporter country is required")
    @Pattern(regexp = "[A-Z]{3}", message = "Country code must be 3 uppercase letters")
    private String reporter;
    
    @NotBlank(message = "Year is required")
    @Pattern(regexp = "\\d{4}", message = "Year must be 4 digits")
    private String year;
    
    private String partner = "ALL";
    private String product = "ALL";
    private String datasource = "TRAINS";
}
```

## 4. Service Layer

Create the service to handle WITS API calls:

**File: `src/main/java/com/cs203/features/tariffs/service/WitsTariffService.java`**

```java
package com.cs203.features.tariffs.service;

import com.cs203.features.tariffs.dto.TariffResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;

@Service
@Slf4j
public class WitsTariffService {
    
    private final WebClient webClient;
    
    public WitsTariffService(WebClient witsWebClient) {
        this.webClient = witsWebClient;
    }
    
    /**
     * Get tariff data using the standard WITS API format
     * @param datasource - Data source (e.g., "TRAINS")
     * @param reporter - Reporter country code (e.g., "USA")
     * @param year - Year (e.g., "2020")
     * @param partner - Partner country code (e.g., "CHN") or "ALL"
     * @param product - Product code (e.g., "010121") or "ALL"
     * @return Mono<TariffResponse>
     */
    public Mono<TariffResponse> getTariffData(String datasource, String reporter, 
                                            String year, String partner, String product) {
        
        String endpoint = String.format("/SDMX/V21/rest/data/%s,DF_WITS_Tariff,1.0/%s.%s.%s.%s",
                datasource, reporter, partner, product, year);
        
        log.info("Calling WITS API: {}", endpoint);
        
        return webClient.get()
                .uri(endpoint)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .onStatus(HttpStatus::isError, response -> {
                    log.error("API call failed with status: {}", response.statusCode());
                    return response.bodyToMono(String.class)
                            .flatMap(errorBody -> {
                                log.error("Error response body: {}", errorBody);
                                return Mono.error(new RuntimeException("API call failed: " + errorBody));
                            });
                })
                .bodyToMono(TariffResponse.class)
                .retryWhen(Retry.backoff(3, Duration.ofSeconds(1)))
                .doOnSuccess(response -> log.info("Successfully fetched tariff data"))
                .doOnError(error -> log.error("Error fetching tariff data", error));
    }
    
    /**
     * Alternative method using query parameters (simpler format)
     */
    public Mono<TariffResponse> getTariffDataSimple(String country, String partner, 
                                                   String product, String year) {
        
        log.info("Calling WITS API (simple) for country: {}, partner: {}, product: {}, year: {}", 
                country, partner, product, year);
        
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/Tariff/Country")
                        .queryParam("countries", country)
                        .queryParam("partners", partner)
                        .queryParam("products", product)
                        .queryParam("years", year)
                        .queryParam("format", "JSON")
                        .build())
                .retrieve()
                .onStatus(HttpStatus::isError, response -> {
                    return Mono.error(new WebClientResponseException(
                            "Error from WITS API", response.statusCode().value(), 
                            response.statusCode().getReasonPhrase(), null, null, null));
                })
                .bodyToMono(TariffResponse.class)
                .retryWhen(Retry.backoff(3, Duration.ofSeconds(1)))
                .doOnError(error -> log.error("Error in simple tariff data fetch", error));
    }
    
    /**
     * Get country codes available in WITS
     */
    public Mono<String> getCountryCodes() {
        return webClient.get()
                .uri("/Indicator/Country")
                .retrieve()
                .bodyToMono(String.class)
                .doOnError(error -> log.error("Error fetching country codes", error));
    }
    
    /**
     * Get product codes available in WITS
     */
    public Mono<String> getProductCodes() {
        return webClient.get()
                .uri("/Indicator/Product")
                .retrieve()
                .bodyToMono(String.class)
                .doOnError(error -> log.error("Error fetching product codes", error));
    }
}
```

## 5. Controller Layer

Create REST endpoints to expose the tariff data:

**File: `src/main/java/com/cs203/features/tariffs/controller/TariffController.java`**

```java
package com.cs203.features.tariffs.controller;

import com.cs203.features.tariffs.dto.TariffRequest;
import com.cs203.features.tariffs.dto.TariffResponse;
import com.cs203.features.tariffs.service.WitsTariffService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/tariffs")
@CrossOrigin(origins = "*", maxAge = 3600)
@Slf4j
public class TariffController {
    
    private final WitsTariffService tariffService;
    
    public TariffController(WitsTariffService tariffService) {
        this.tariffService = tariffService;
    }
    
    /**
     * Get tariff data with full parameter control
     */
    @GetMapping("/data")
    @PreAuthorize("hasRole('USER')")
    public Mono<ResponseEntity<TariffResponse>> getTariffData(
            @RequestParam(defaultValue = "TRAINS") String datasource,
            @RequestParam String reporter,
            @RequestParam String year,
            @RequestParam(defaultValue = "ALL") String partner,
            @RequestParam(defaultValue = "ALL") String product) {
        
        log.info("Received tariff data request: datasource={}, reporter={}, year={}, partner={}, product={}", 
                datasource, reporter, year, partner, product);
        
        return tariffService.getTariffData(datasource, reporter, year, partner, product)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build())
                .onErrorReturn(ResponseEntity.internalServerError().build());
    }
    
    /**
     * Simplified tariff data endpoint
     */
    @GetMapping("/simple")
    @PreAuthorize("hasRole('USER')")
    public Mono<ResponseEntity<TariffResponse>> getTariffDataSimple(
            @RequestParam String country,
            @RequestParam(defaultValue = "ALL") String partner,
            @RequestParam(defaultValue = "ALL") String product,
            @RequestParam String year) {
        
        return tariffService.getTariffDataSimple(country, partner, product, year)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build())
                .onErrorReturn(ResponseEntity.internalServerError().build());
    }
    
    /**
     * Post endpoint for complex queries
     */
    @PostMapping("/query")
    @PreAuthorize("hasRole('USER')")
    public Mono<ResponseEntity<TariffResponse>> queryTariffData(@Valid @RequestBody TariffRequest request) {
        
        return tariffService.getTariffData(
                request.getDatasource(), 
                request.getReporter(), 
                request.getYear(), 
                request.getPartner(), 
                request.getProduct())
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build())
                .onErrorReturn(ResponseEntity.internalServerError().build());
    }
    
    /**
     * Get available countries - no authentication required for metadata
     */
    @GetMapping("/countries")
    public Mono<ResponseEntity<String>> getCountries() {
        return tariffService.getCountryCodes()
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }
    
    /**
     * Get available products - no authentication required for metadata
     */
    @GetMapping("/products")
    public Mono<ResponseEntity<String>> getProducts() {
        return tariffService.getProductCodes()
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }
}
```

## 6. Application Properties

Add WITS API configuration to your `application.properties`:

```properties
# WITS API Configuration
wits.api.base-url=https://wits.worldbank.org/API/V1
wits.api.timeout.read=30s
wits.api.timeout.write=30s

# Logging for WITS API calls
logging.level.com.cs203.features.tariffs.service.WitsTariffService=DEBUG
logging.level.org.springframework.web.reactive.function.client=DEBUG

# WebFlux configuration
spring.webflux.timeout.read=30s
spring.webflux.timeout.write=30s
```

## 7. Usage Examples

### Authentication Required Endpoints

**First, login to get JWT token:**
```bash
curl -X POST "http://localhost:8080/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "password": "securepass123"
  }'
```

**Then use the token for tariff endpoints:**

### 7.1 Get US tariffs on Chinese products for 2020:
```bash
curl -X GET "http://localhost:8080/api/tariffs/data?reporter=USA&partner=CHN&year=2020" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 7.2 Get tariffs for specific product:
```bash
curl -X GET "http://localhost:8080/api/tariffs/simple?country=USA&product=010121&year=2020" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 7.3 Complex query using POST:
```bash
curl -X POST "http://localhost:8080/api/tariffs/query" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "reporter": "USA",
    "year": "2020",
    "partner": "CHN",
    "product": "ALL",
    "datasource": "TRAINS"
  }'
```

### No Authentication Required

### 7.4 Get available countries:
```bash
curl -X GET "http://localhost:8080/api/tariffs/countries"
```

### 7.5 Get available products:
```bash
curl -X GET "http://localhost:8080/api/tariffs/products"
```

## 8. Error Handling

Create a global exception handler for WITS API errors:

**File: `src/main/java/com/cs203/common/exception/TariffApiExceptionHandler.java`**

```java
package com.cs203.common.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
@Slf4j
public class TariffApiExceptionHandler {
    
    @ExceptionHandler(WebClientResponseException.class)
    public ResponseEntity<Map<String, Object>> handleWebClientException(WebClientResponseException ex) {
        log.error("WITS API error: {}", ex.getMessage());
        
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("status", ex.getStatusCode().value());
        errorResponse.put("error", "WITS API Error");
        errorResponse.put("message", "Error fetching tariff data: " + ex.getMessage());
        errorResponse.put("timestamp", System.currentTimeMillis());
        
        return ResponseEntity.status(ex.getStatusCode()).body(errorResponse);
    }
    
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(RuntimeException ex) {
        log.error("Runtime error in tariff service", ex);
        
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("status", 500);
        errorResponse.put("error", "Internal Server Error");
        errorResponse.put("message", "An unexpected error occurred while processing tariff data");
        errorResponse.put("timestamp", System.currentTimeMillis());
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
}
```

## 9. Testing

Create tests for your WITS integration:

**File: `src/test/java/com/cs203/features/tariffs/WitsTariffServiceTest.java`**

```java
package com.cs203.features.tariffs;

import com.cs203.features.tariffs.service.WitsTariffService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.test.StepVerifier;

import java.time.Duration;

@SpringBootTest
@TestMethodOrder(OrderAnnotation.class)
class WitsTariffServiceTest {
    
    @Autowired
    private WitsTariffService tariffService;
    
    @Test
    @Order(1)
    void testGetTariffData() {
        StepVerifier.create(
                tariffService.getTariffData("TRAINS", "USA", "2020", "CHN", "ALL")
        )
        .expectNextMatches(response -> response != null && response.getData() != null)
        .expectComplete()
        .verify(Duration.ofSeconds(30));
    }
    
    @Test
    @Order(2)
    void testGetCountryCodes() {
        StepVerifier.create(
                tariffService.getCountryCodes()
        )
        .expectNextMatches(response -> response != null && !response.isEmpty())
        .expectComplete()
        .verify(Duration.ofSeconds(30));
    }
}
```

## 10. Important Notes

### API Limits and Best Practices:
1. **Rate Limiting**: WITS API may have rate limits. The service includes retry logic with exponential backoff.
2. **Caching**: Consider implementing caching for frequently requested data to reduce API calls.
3. **Authentication**: Tariff endpoints require JWT authentication in this implementation.
4. **Error Handling**: Comprehensive error handling is implemented for network issues and API errors.

### Common Country Codes:
- USA: United States
- CHN: China
- DEU: Germany
- JPN: Japan
- GBR: United Kingdom
- FRA: France

### Common Data Sources:
- TRAINS: Trade Analysis Information System
- COMTRADE: UN Comtrade database
- WITS: World Integrated Trade Solution

### Product Codes:
- Use HS (Harmonized System) codes
- Use "ALL" to get data for all products
- Examples: "010121" (Live horses), "170111" (Raw cane sugar)

### Security Updates:
Update your `SecurityConfig.java` to allow the new endpoints:

```java
.requestMatchers("/api/tariffs/countries").permitAll()
.requestMatchers("/api/tariffs/products").permitAll()
.requestMatchers("/api/tariffs/**").authenticated()
```

This completes the WITS API integration for your Spring Boot application!
