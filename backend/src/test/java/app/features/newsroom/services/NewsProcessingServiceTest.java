package app.features.newsroom.services;

import app.features.newsroom.dto.NewsProcessingResponse;
import app.features.newsroom.entities.NewsArticle;
import app.features.newsroom.repositories.NewsArticleRepository;
import app.features.newsroom.utilities.ImpactDirection;
import app.features.tariffs.entities.Country;
import app.features.tariffs.repositories.CountryRepository;
import app.features.notifications.services.NotificationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.PageImpl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@DisplayName("NewsProcessingService Tests")
class NewsProcessingServiceTest {

    @Mock
    private PerplexityService perplexityService;

    @Mock
    private NewsArticleRepository newsArticleRepository;

    @Mock
    private CountryRepository countryRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private NewsProcessingService newsProcessingService;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        // Inject objectMapper into service through reflection since it's a dependency
        try {
            java.lang.reflect.Field field = NewsProcessingService.class.getDeclaredField("objectMapper");
            field.setAccessible(true);
            field.set(newsProcessingService, objectMapper);
        } catch (Exception e) {
            throw new RuntimeException("Failed to inject ObjectMapper", e);
        }
        when(newsArticleRepository.findAllByCreatedAtDesc(any()))
            .thenReturn(new PageImpl<>(Collections.emptyList()));

        doNothing().when(notificationService).createNotificationsForNewArticles(any());
    }

    @Test
    @DisplayName("processTradeNewsInternal - Should process new articles successfully")
    void processTradeNewsInternal_WithNewArticles_ShouldProcessSuccessfully() throws Exception {
        // Arrange
        String contentJson = """
                {"news":[{"headline":"US Increases Tariffs on Chinese Steel","summary":"The US has increased tariffs on Chinese steel imports by 25%.","admin_impact":"Update tariff rates for steel HTS codes","user_impact":"Cost increases of 25% for steel imports","url":"https://example.com/article1","tags":["tariff","steel","china"],"urgency":"high","published_at":"2025-01-15T08:00:00Z","hts_codes":["7208.10"],"import_countries":["USA"],"export_countries":["CHN"],"affected_percentage":25,"affected_direction":"NEGATIVE","effective_date":"2025-02-01","citations":[{"source":"Reuters","url":"https://reuters.com/article1"}]}]}
                """;
        String perplexityResponse = wrapContent(contentJson);

        Country usa = createMockCountry(1L, "United States", "USA");
        Country china = createMockCountry(2L, "China", "CHN");

        when(perplexityService.fetchTradeNews(any())).thenReturn(perplexityResponse);
        when(newsArticleRepository.findByPerplexityId(anyString())).thenReturn(Optional.empty());
        when(countryRepository.findByIso3("USA")).thenReturn(Optional.of(usa));
        when(countryRepository.findByIso3("CHN")).thenReturn(Optional.of(china));
        when(newsArticleRepository.save(any(NewsArticle.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        NewsProcessingResponse response = newsProcessingService.processTradeNewsInternal();

        // Assert
        assertThat(response.getStatus()).isEqualTo("success");
        assertThat(response.getNewArticles()).isEqualTo(1);
        assertThat(response.getDuplicates()).isEqualTo(0);
        assertThat(response.getErrors()).isEqualTo(0);

        verify(perplexityService).fetchTradeNews(any());
        verify(newsArticleRepository).findByPerplexityId(anyString());
        verify(newsArticleRepository).save(any(NewsArticle.class));
        verify(countryRepository).findByIso3("USA");
        verify(countryRepository).findByIso3("CHN");
    }

    @Test
    @DisplayName("processTradeNewsInternal - Should skip duplicate articles")
    void processTradeNewsInternal_WithDuplicateArticles_ShouldSkipDuplicates() throws Exception {
        // Arrange
        String duplicateContent = """
                {"news":[{"headline":"Existing Article","summary":"This article already exists","admin_impact":"None","user_impact":"None","url":"https://example.com/duplicate","tags":["test"],"urgency":"low","published_at":"2025-01-10T10:00:00Z","hts_codes":[],"import_countries":[],"export_countries":[],"citations":[{"url":"https://example.com/duplicate"}]}]}
                """;
        String perplexityResponse = wrapContent(duplicateContent);

        NewsArticle existingArticle = NewsArticle.builder()
                .newsId(1L)
                .headline("Existing Article")
                .perplexityId("existing-perplexity-id")
                .build();

        when(perplexityService.fetchTradeNews(any())).thenReturn(perplexityResponse);
        when(newsArticleRepository.findByPerplexityId(anyString())).thenReturn(Optional.of(existingArticle));

        // Act
        NewsProcessingResponse response = newsProcessingService.processTradeNewsInternal();

        // Assert
        assertThat(response.getStatus()).isEqualTo("success");
        assertThat(response.getNewArticles()).isEqualTo(0);
        assertThat(response.getDuplicates()).isEqualTo(1);
        assertThat(response.getErrors()).isEqualTo(0);

        verify(perplexityService).fetchTradeNews(any());
        verify(newsArticleRepository).findByPerplexityId(anyString());
        verify(newsArticleRepository, never()).save(any(NewsArticle.class));
    }

    @Test
    @DisplayName("processTradeNewsInternal - Should skip structurally duplicate articles detected via similarity")
    void processTradeNewsInternal_WithStructuredDuplicate_ShouldSkip() throws Exception {
        ObjectNode articleNode = objectMapper.createObjectNode();
        articleNode.put("headline", "Fentanyl Tariffs Reduced to 10% for Chinese Imports");
        articleNode.put("summary", "The United States confirmed that tariffs on fentanyl-related imports from China will fall from 20% to 10% effective November 10, 2025, following bilateral negotiations.");
        articleNode.put("admin_impact", "Update tariff tables for fentanyl HTS codes");
        articleNode.put("user_impact", "Importers of fentanyl precursors from China will see costs decline.");
        articleNode.put("url", "https://example.com/new-fentanyl-update");
        ArrayNode tags = objectMapper.createArrayNode();
        tags.add("fentanyl tariff").add("China").add("tariff reduction");
        articleNode.set("tags", tags);
        articleNode.put("urgency", "high");
        articleNode.put("published_at", "2025-11-05T12:00:00Z");
        ArrayNode htsCodes = objectMapper.createArrayNode();
        htsCodes.add("9903.01.24");
        articleNode.set("hts_codes", htsCodes);
        ArrayNode importCountries = objectMapper.createArrayNode();
        importCountries.add("USA");
        articleNode.set("import_countries", importCountries);
        ArrayNode exportCountries = objectMapper.createArrayNode();
        exportCountries.add("CHN");
        articleNode.set("export_countries", exportCountries);
        articleNode.put("affected_percentage", 10);
        articleNode.put("affected_direction", "POSITIVE");
        articleNode.put("effective_date", "2025-11-10");
        ArrayNode citations = objectMapper.createArrayNode();
        citations.add(objectMapper.createObjectNode().put("url", "https://example.com/new-fentanyl-update"));
        articleNode.set("citations", citations);

        ObjectNode contentWrapper = objectMapper.createObjectNode();
        contentWrapper.set("news", objectMapper.createArrayNode().add(articleNode));
        String escapedContent = contentWrapper.toString().replace("\"", "\\\"");

        String perplexityResponse = """
                {
                  "choices": [{
                    "message": {
                      "content": "%s"
                    }
                  }]
                }
                """.formatted(escapedContent);

        Country usa = createMockCountry(1L, "United States", "USA");
        Country china = createMockCountry(2L, "China", "CHN");

        NewsArticle existingArticle = NewsArticle.builder()
            .newsId(5L)
            .headline("U.S. lowers fentanyl tariff on Chinese imports to 10 percent")
            .summary("Existing record notes the fentanyl tariff reduction to 10 percent effective 10 November 2025 for shipments from China.")
            .originalUrl("https://example.com/new-fentanyl-update")
            .affectedPercentage(10)
            .affectedDirection(ImpactDirection.POSITIVE)
            .effectiveDate(LocalDate.of(2025, 11, 10))
            .importCountry(usa)
            .exportCountry(china)
            .urgencyLevel("high")
            .htsCodes("[\"9903.01.24\"]")
            .citations("[\"https://example.com/new-fentanyl-update\"]")
            .publishedAt(LocalDateTime.of(2025, 11, 5, 12, 0))
            .perplexityId("existing-structured-duplicate")
            .build();

        when(perplexityService.fetchTradeNews(any())).thenReturn(perplexityResponse);
        when(newsArticleRepository.findByPerplexityId(anyString())).thenReturn(Optional.empty());
        when(newsArticleRepository.findAllByCreatedAtDesc(any()))
            .thenReturn(new PageImpl<>(List.of(existingArticle)));
        when(countryRepository.findByIso3("USA")).thenReturn(Optional.of(usa));
        when(countryRepository.findByIso3("CHN")).thenReturn(Optional.of(china));

        NewsProcessingResponse response = newsProcessingService.processTradeNewsInternal();

        assertThat(response.getStatus()).isEqualTo("success");
        assertThat(response.getNewArticles()).isEqualTo(0);
        assertThat(response.getDuplicates()).isEqualTo(1);

        verify(newsArticleRepository, atLeastOnce()).findAllByCreatedAtDesc(any());
        verify(newsArticleRepository, never()).save(any(NewsArticle.class));
    }

    @Test
    @DisplayName("processTradeNewsInternal - Should handle empty news array")
    void processTradeNewsInternal_WithEmptyNewsArray_ShouldReturnZeroCounts() throws Exception {
        // Arrange
        String perplexityResponse = """
                {
                  "choices": [{
                    "message": {
                      "content": "{\\"news\\":[]}"
                    }
                  }]
                }
                """;

        when(perplexityService.fetchTradeNews(any())).thenReturn(perplexityResponse);

        // Act
        NewsProcessingResponse response = newsProcessingService.processTradeNewsInternal();

        // Assert
        assertThat(response.getStatus()).isEqualTo("success");
        assertThat(response.getNewArticles()).isEqualTo(0);
        assertThat(response.getDuplicates()).isEqualTo(0);
        assertThat(response.getErrors()).isEqualTo(0);

        verify(perplexityService).fetchTradeNews(any());
        verify(newsArticleRepository, never()).save(any(NewsArticle.class));
    }

    @Test
    @DisplayName("processTradeNewsInternal - Should handle markdown code block wrapping")
    void processTradeNewsInternal_WithMarkdownCodeBlocks_ShouldStripMarkers() throws Exception {
        // Arrange
        String markdownContent = """
                {"news":[{"headline":"Test Article","summary":"Test","admin_impact":"Test","user_impact":"Test","url":"https://example.com/test","tags":[],"urgency":"medium","published_at":"2025-01-05T05:30:00Z","hts_codes":[],"import_countries":[],"export_countries":[],"citations":[{"url":"https://example.com/test"}]}]}
                """;
        String perplexityResponse = wrapContent("```json\n" + markdownContent + "\n```");

        when(perplexityService.fetchTradeNews(any())).thenReturn(perplexityResponse);
        when(newsArticleRepository.findByPerplexityId(anyString())).thenReturn(Optional.empty());
        when(newsArticleRepository.save(any(NewsArticle.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        NewsProcessingResponse response = newsProcessingService.processTradeNewsInternal();

        // Assert
        assertThat(response.getStatus()).isEqualTo("success");
        assertThat(response.getNewArticles()).isEqualTo(1);

        verify(perplexityService).fetchTradeNews(any());
        verify(newsArticleRepository).save(any(NewsArticle.class));
    }

    @Test
    @DisplayName("processTradeNewsInternal - Should handle API failure gracefully")
    void processTradeNewsInternal_WhenApiFails_ShouldReturnErrorResponse() throws Exception {
        // Arrange
        when(perplexityService.fetchTradeNews(any())).thenThrow(new RuntimeException("API connection failed"));

        // Act
        NewsProcessingResponse response = newsProcessingService.processTradeNewsInternal();

        // Assert
        assertThat(response.getStatus()).isEqualTo("error");
        assertThat(response.getMessage()).contains("Failed to process news");
        assertThat(response.getNewArticles()).isEqualTo(0);
        assertThat(response.getErrors()).isEqualTo(1);

        verify(perplexityService).fetchTradeNews(any());
        verify(newsArticleRepository, never()).save(any(NewsArticle.class));
    }

    @Test
    @DisplayName("processTradeNewsInternal - Should map country relationships correctly")
    void processTradeNewsInternal_WithCountries_ShouldMapRelationships() throws Exception {
        // Arrange
        String countryContent = """
                {"news":[{"headline":"Trade News","summary":"Test","admin_impact":"Test","user_impact":"Test","url":"https://example.com/article","tags":[],"urgency":"medium","published_at":"2025-01-08T09:45:00Z","hts_codes":[],"import_countries":["USA"],"export_countries":["CHN"],"citations":[{"url":"https://example.com/article"}]}]}
                """;
        String perplexityResponse = wrapContent(countryContent);

        Country usa = createMockCountry(1L, "United States", "USA");
        Country china = createMockCountry(2L, "China", "CHN");

        when(perplexityService.fetchTradeNews(any())).thenReturn(perplexityResponse);
        when(newsArticleRepository.findByPerplexityId(anyString())).thenReturn(Optional.empty());
        when(countryRepository.findByIso3("USA")).thenReturn(Optional.of(usa));
        when(countryRepository.findByIso3("CHN")).thenReturn(Optional.of(china));
        when(newsArticleRepository.save(any(NewsArticle.class))).thenAnswer(invocation -> {
            NewsArticle saved = invocation.getArgument(0);
            assertThat(saved.getImportCountry()).isNotNull();
            assertThat(saved.getImportCountry().getIso3()).isEqualTo("USA");
            assertThat(saved.getExportCountry()).isNotNull();
            assertThat(saved.getExportCountry().getIso3()).isEqualTo("CHN");
            return saved;
        });

        // Act
        NewsProcessingResponse response = newsProcessingService.processTradeNewsInternal();

        // Assert
        assertThat(response.getStatus()).isEqualTo("success");
        assertThat(response.getNewArticles()).isEqualTo(1);

        verify(countryRepository).findByIso3("USA");
        verify(countryRepository).findByIso3("CHN");
        verify(newsArticleRepository).save(any(NewsArticle.class));
    }

    @Test
    @DisplayName("processTradeNewsInternal - Should parse all article fields correctly")
    void processTradeNewsInternal_WithFullArticleData_ShouldParseAllFields() throws Exception {
        // Arrange
        String fullArticleContent = """
                {"news":[{"headline":"Full Article","summary":"Complete summary","admin_impact":"Admin impact details","user_impact":"User impact details","url":"https://example.com/full","tags":["tariff","trade"],"urgency":"high","published_at":"2025-02-20T12:00:00Z","hts_codes":["1234.56","7890.12"],"import_countries":["USA"],"export_countries":["CHN"],"affected_percentage":15,"affected_direction":"POSITIVE","effective_date":"2025-03-15","citations":[{"source":"Reuters","url":"https://reuters.com"}]}]}
                """;
        String perplexityResponse = wrapContent(fullArticleContent);

        Country usa = createMockCountry(1L, "United States", "USA");
        Country china = createMockCountry(2L, "China", "CHN");

        when(perplexityService.fetchTradeNews(any())).thenReturn(perplexityResponse);
        when(newsArticleRepository.findByPerplexityId(anyString())).thenReturn(Optional.empty());
        when(countryRepository.findByIso3("USA")).thenReturn(Optional.of(usa));
        when(countryRepository.findByIso3("CHN")).thenReturn(Optional.of(china));
        when(newsArticleRepository.save(any(NewsArticle.class))).thenAnswer(invocation -> {
            NewsArticle saved = invocation.getArgument(0);
            assertThat(saved.getHeadline()).isEqualTo("Full Article");
            assertThat(saved.getSummary()).isEqualTo("Complete summary");
            assertThat(saved.getAdminImpact()).isEqualTo("Admin impact details");
            assertThat(saved.getUserImpact()).isEqualTo("User impact details");
            assertThat(saved.getOriginalUrl()).isEqualTo("https://example.com/full");
            assertThat(saved.getUrgencyLevel()).isEqualTo("high");
            assertThat(saved.getAffectedPercentage()).isEqualTo(15);
            assertThat(saved.getAffectedDirection()).isEqualTo(ImpactDirection.POSITIVE);
            assertThat(saved.getEffectiveDate()).isEqualTo(LocalDate.of(2025, 3, 15));
            return saved;
        });

        // Act
        NewsProcessingResponse response = newsProcessingService.processTradeNewsInternal();

        // Assert
        assertThat(response.getStatus()).isEqualTo("success");
        assertThat(response.getNewArticles()).isEqualTo(1);

        verify(newsArticleRepository).save(any(NewsArticle.class));
    }

    @Test
    @DisplayName("processTradeNewsInternal - Should handle missing optional fields")
    void processTradeNewsInternal_WithMissingOptionalFields_ShouldStillSaveArticle() throws Exception {
        // Arrange
        String minimalContent = """
                {"news":[{"headline":"Minimal Article","summary":"Basic summary","admin_impact":"Basic admin","user_impact":"Basic user","url":"https://example.com/minimal","tags":[],"published_at":"2025-01-02T09:00:00Z","hts_codes":[],"citations":[{"url":"https://example.com/minimal"}]}]}
                """;
        String perplexityResponse = wrapContent(minimalContent);

        when(perplexityService.fetchTradeNews(any())).thenReturn(perplexityResponse);
        when(newsArticleRepository.findByPerplexityId(anyString())).thenReturn(Optional.empty());
        when(newsArticleRepository.save(any(NewsArticle.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        NewsProcessingResponse response = newsProcessingService.processTradeNewsInternal();

        // Assert
        assertThat(response.getStatus()).isEqualTo("success");
        assertThat(response.getNewArticles()).isEqualTo(1);

        verify(newsArticleRepository).save(any(NewsArticle.class));
    }

    @Test
    @DisplayName("processTradeNewsInternal - Should handle country not found in database")
    void processTradeNewsInternal_WhenCountryNotFound_ShouldStillSaveArticle() throws Exception {
        // Arrange
        String unknownCountryContent = """
                {"news":[{"headline":"Article With Unknown Country","summary":"Test","admin_impact":"Test","user_impact":"Test","url":"https://example.com/article","tags":[],"urgency":"medium","published_at":"2025-01-12T07:15:00Z","hts_codes":[],"import_countries":["XYZ"],"export_countries":["ABC"],"citations":[{"url":"https://example.com/article"}]}]}
                """;
        String perplexityResponse = wrapContent(unknownCountryContent);

        when(perplexityService.fetchTradeNews(any())).thenReturn(perplexityResponse);
        when(newsArticleRepository.findByPerplexityId(anyString())).thenReturn(Optional.empty());
        when(countryRepository.findByIso3("XYZ")).thenReturn(Optional.empty());
        when(countryRepository.findByIso3("ABC")).thenReturn(Optional.empty());
        when(newsArticleRepository.save(any(NewsArticle.class))).thenAnswer(invocation -> {
            NewsArticle saved = invocation.getArgument(0);
            assertThat(saved.getImportCountry()).isNull();
            assertThat(saved.getExportCountry()).isNull();
            return saved;
        });

        // Act
        NewsProcessingResponse response = newsProcessingService.processTradeNewsInternal();

        // Assert
        assertThat(response.getStatus()).isEqualTo("success");
        assertThat(response.getNewArticles()).isEqualTo(1);

        verify(countryRepository).findByIso3("XYZ");
        verify(countryRepository).findByIso3("ABC");
        verify(newsArticleRepository).save(any(NewsArticle.class));
    }

    @Test
    @DisplayName("processTradeNewsInternal - Should handle multiple articles with mixed results")
    void processTradeNewsInternal_WithMultipleArticles_ShouldHandleMixedResults() throws Exception {
        // Arrange
        String multiContent = """
                {"news":[
                    {"headline":"New Article 1","summary":"Test 1","admin_impact":"Test","user_impact":"Test","url":"https://example.com/new1","tags":[],"urgency":"medium","published_at":"2025-01-03T04:00:00Z","hts_codes":[],"citations":[{"url":"https://example.com/new1"}]},
                    {"headline":"Duplicate Article","summary":"Test 2","admin_impact":"Test","user_impact":"Test","url":"https://example.com/dup","tags":[],"urgency":"medium","published_at":"2025-01-03T04:05:00Z","hts_codes":[],"citations":[{"url":"https://example.com/dup"}]},
                    {"headline":"New Article 2","summary":"Test 3","admin_impact":"Test","user_impact":"Test","url":"https://example.com/new2","tags":[],"urgency":"high","published_at":"2025-01-03T05:00:00Z","hts_codes":[],"citations":[{"url":"https://example.com/new2"}]}
                ]}
                """;
        String perplexityResponse = wrapContent(multiContent);

        when(perplexityService.fetchTradeNews(any())).thenReturn(perplexityResponse);
        when(newsArticleRepository.findByPerplexityId(anyString()))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(NewsArticle.builder().build())) // Second one is duplicate
                .thenReturn(Optional.empty());
        when(newsArticleRepository.save(any(NewsArticle.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        NewsProcessingResponse response = newsProcessingService.processTradeNewsInternal();

        // Assert
        assertThat(response.getStatus()).isEqualTo("success");
        assertThat(response.getNewArticles()).isEqualTo(2);
        assertThat(response.getDuplicates()).isEqualTo(1);
        assertThat(response.getErrors()).isEqualTo(0);

        verify(perplexityService).fetchTradeNews(any());
        verify(newsArticleRepository, times(3)).findByPerplexityId(anyString());
        verify(newsArticleRepository, times(2)).save(any(NewsArticle.class));
    }

    private String wrapContent(String contentJson) {
        String escaped = contentJson
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r");

        return """
                {
                  "choices": [{
                    "message": {
                      "content": "%s"
                    }
                  }]
                }
                """.formatted(escaped);
    }

    private Country createMockCountry(Long id, String name, String iso3) {
        Country country = new Country();
        country.setId(id);
        country.setCountry(name);
        country.setIso3(iso3);
        return country;
    }
}
