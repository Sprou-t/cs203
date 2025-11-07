package app.features.newsroom.services;

import app.features.newsroom.dto.NewsProcessingResponse;
import app.features.newsroom.entities.NewsArticle;
import app.features.newsroom.repositories.NewsArticleRepository;
import app.features.newsroom.utilities.ImpactDirection;
import app.features.tariffs.entities.Country;
import app.features.tariffs.repositories.CountryRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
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
    }

    @Test
    @DisplayName("processTradeNewsInternal - Should process new articles successfully")
    void processTradeNewsInternal_WithNewArticles_ShouldProcessSuccessfully() throws Exception {
        // Arrange
        String perplexityResponse = """
                {
                  "choices": [{
                    "message": {
                      "content": "{\\"news\\":[{\\"headline\\":\\"US Increases Tariffs on Chinese Steel\\",\\"summary\\":\\"The US has increased tariffs on Chinese steel imports by 25%.\\",\\"admin_impact\\":\\"Update tariff rates for steel HTS codes\\",\\"user_impact\\":\\"Cost increases of 25% for steel imports\\",\\"url\\":\\"https://example.com/article1\\",\\"tags\\":[\\"tariff\\",\\"steel\\",\\"china\\"],\\"urgency\\":\\"high\\",\\"hts_codes\\":[\\"7208.10\\"],\\"import_countries\\":[\\"USA\\"],\\"export_countries\\":[\\"CHN\\"],\\"affected_percentage\\":25,\\"affected_direction\\":\\"NEGATIVE\\",\\"effective_date\\":\\"2025-02-01\\",\\"citations\\":[{\\"source\\":\\"Reuters\\",\\"url\\":\\"https://reuters.com/article1\\"}]}]}"
                    }
                  }]
                }
                """;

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
        String perplexityResponse = """
                {
                  "choices": [{
                    "message": {
                      "content": "{\\"news\\":[{\\"headline\\":\\"Existing Article\\",\\"summary\\":\\"This article already exists\\",\\"admin_impact\\":\\"None\\",\\"user_impact\\":\\"None\\",\\"url\\":\\"https://example.com/duplicate\\",\\"tags\\":[\\"test\\"],\\"urgency\\":\\"low\\",\\"hts_codes\\":[],\\"import_countries\\":[],\\"export_countries\\":[],\\"citations\\":[{\\"url\\":\\"https://example.com/duplicate\\"}]}]}"
                    }
                  }]
                }
                """;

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
        String perplexityResponse = """
                {
                  "choices": [{
                    "message": {
                      "content": "```json\\n{\\"news\\":[{\\"headline\\":\\"Test Article\\",\\"summary\\":\\"Test\\",\\"admin_impact\\":\\"Test\\",\\"user_impact\\":\\"Test\\",\\"url\\":\\"https://example.com/test\\",\\"tags\\":[],\\"urgency\\":\\"medium\\",\\"hts_codes\\":[],\\"import_countries\\":[],\\"export_countries\\":[],\\"citations\\":[{\\"url\\":\\"https://example.com/test\\"}]}]}\\n```"
                    }
                  }]
                }
                """;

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
        String perplexityResponse = """
                {
                  "choices": [{
                    "message": {
                      "content": "{\\"news\\":[{\\"headline\\":\\"Trade News\\",\\"summary\\":\\"Test\\",\\"admin_impact\\":\\"Test\\",\\"user_impact\\":\\"Test\\",\\"url\\":\\"https://example.com/article\\",\\"tags\\":[],\\"urgency\\":\\"medium\\",\\"hts_codes\\":[],\\"import_countries\\":[\\"USA\\"],\\"export_countries\\":[\\"CHN\\"],\\"citations\\":[{\\"url\\":\\"https://example.com/article\\"}]}]}"
                    }
                  }]
                }
                """;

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
        String perplexityResponse = """
                {
                  "choices": [{
                    "message": {
                      "content": "{\\"news\\":[{\\"headline\\":\\"Full Article\\",\\"summary\\":\\"Complete summary\\",\\"admin_impact\\":\\"Admin impact details\\",\\"user_impact\\":\\"User impact details\\",\\"url\\":\\"https://example.com/full\\",\\"tags\\":[\\"tariff\\",\\"trade\\"],\\"urgency\\":\\"high\\",\\"hts_codes\\":[\\"1234.56\\",\\"7890.12\\"],\\"import_countries\\":[\\"USA\\"],\\"export_countries\\":[\\"CHN\\"],\\"affected_percentage\\":15,\\"affected_direction\\":\\"POSITIVE\\",\\"effective_date\\":\\"2025-03-15\\",\\"citations\\":[{\\"source\\":\\"Reuters\\",\\"url\\":\\"https://reuters.com\\"}]}]}"
                    }
                  }]
                }
                """;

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
        String perplexityResponse = """
                {
                  "choices": [{
                    "message": {
                      "content": "{\\"news\\":[{\\"headline\\":\\"Minimal Article\\",\\"summary\\":\\"Basic summary\\",\\"admin_impact\\":\\"Basic admin\\",\\"user_impact\\":\\"Basic user\\",\\"url\\":\\"https://example.com/minimal\\",\\"tags\\":[],\\"hts_codes\\":[],\\"citations\\":[{\\"url\\":\\"https://example.com/minimal\\"}]}]}"
                    }
                  }]
                }
                """;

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
        String perplexityResponse = """
                {
                  "choices": [{
                    "message": {
                      "content": "{\\"news\\":[{\\"headline\\":\\"Article With Unknown Country\\",\\"summary\\":\\"Test\\",\\"admin_impact\\":\\"Test\\",\\"user_impact\\":\\"Test\\",\\"url\\":\\"https://example.com/article\\",\\"tags\\":[],\\"urgency\\":\\"medium\\",\\"hts_codes\\":[],\\"import_countries\\":[\\"XYZ\\"],\\"export_countries\\":[\\"ABC\\"],\\"citations\\":[{\\"url\\":\\"https://example.com/article\\"}]}]}"
                    }
                  }]
                }
                """;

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
        String perplexityResponse = """
                {
                  "choices": [{
                    "message": {
                      "content": "{\\"news\\":[{\\"headline\\":\\"New Article 1\\",\\"summary\\":\\"Test 1\\",\\"admin_impact\\":\\"Test\\",\\"user_impact\\":\\"Test\\",\\"url\\":\\"https://example.com/new1\\",\\"tags\\":[],\\"urgency\\":\\"medium\\",\\"hts_codes\\":[],\\"citations\\":[{\\"url\\":\\"https://example.com/new1\\"}]},{\\"headline\\":\\"Duplicate Article\\",\\"summary\\":\\"Test 2\\",\\"admin_impact\\":\\"Test\\",\\"user_impact\\":\\"Test\\",\\"url\\":\\"https://example.com/dup\\",\\"tags\\":[],\\"urgency\\":\\"medium\\",\\"hts_codes\\":[],\\"citations\\":[{\\"url\\":\\"https://example.com/dup\\"}]},{\\"headline\\":\\"New Article 2\\",\\"summary\\":\\"Test 3\\",\\"admin_impact\\":\\"Test\\",\\"user_impact\\":\\"Test\\",\\"url\\":\\"https://example.com/new2\\",\\"tags\\":[],\\"urgency\\":\\"medium\\",\\"hts_codes\\":[],\\"citations\\":[{\\"url\\":\\"https://example.com/new2\\"}]}]}"
                    }
                  }]
                }
                """;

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

    private Country createMockCountry(Long id, String name, String iso3) {
        Country country = new Country();
        country.setId(id);
        country.setCountry(name);
        country.setIso3(iso3);
        return country;
    }
}
