package app.features.newsroom.controllers;

import app.features.newsroom.entities.NewsArticle;
import app.features.newsroom.repositories.NewsArticleRepository;
import app.features.newsroom.utilities.ImpactDirection;
import app.features.tariffs.entities.Country;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("NewsArticleController Tests")
class NewsArticleControllerTest {

    private MockMvc mockMvc;

    @Mock
    private NewsArticleRepository newsArticleRepository;

    @InjectMocks
    private NewsArticleController newsArticleController;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(newsArticleController).build();
        objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();
    }

    @Test
    @DisplayName("GET /api/news - Should return paginated articles with default pagination")
    void getAllArticles_WithDefaultPagination_ShouldReturnArticles() throws Exception {
        // Arrange
        List<NewsArticle> articles = Arrays.asList(
                createMockArticle(1L, "Trade War Updates"),
                createMockArticle(2L, "New Tariff Announced")
        );
        Page<NewsArticle> page = new PageImpl<>(articles, PageRequest.of(0, 20), 2);

        when(newsArticleRepository.findAll(any(Pageable.class))).thenReturn(page);

        // Act & Assert
        mockMvc.perform(get("/api/news"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].headline").value("Trade War Updates"))
                .andExpect(jsonPath("$.content[1].headline").value("New Tariff Announced"))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.size").value(20));

        verify(newsArticleRepository).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("GET /api/news - Should return articles sorted by createdAt descending")
    void getAllArticles_ShouldReturnArticlesSortedByCreatedAtDesc() throws Exception {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        NewsArticle older = createMockArticle(1L, "Older Article");
        older.setCreatedAt(now.minusDays(1));
        
        NewsArticle newer = createMockArticle(2L, "Newer Article");
        newer.setCreatedAt(now);

        List<NewsArticle> articles = Arrays.asList(newer, older); // Should be returned newest first
        Page<NewsArticle> page = new PageImpl<>(articles, PageRequest.of(0, 20), 2);

        when(newsArticleRepository.findAll(any(Pageable.class))).thenReturn(page);

        // Act & Assert
        mockMvc.perform(get("/api/news"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].headline").value("Newer Article"))
                .andExpect(jsonPath("$.content[1].headline").value("Older Article"));

        verify(newsArticleRepository).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("GET /api/news - Should return custom page size when specified")
    void getAllArticles_WithCustomPageSize_ShouldReturnCorrectSize() throws Exception {
        // Arrange
        List<NewsArticle> articles = Arrays.asList(
                createMockArticle(1L, "Article 1"),
                createMockArticle(2L, "Article 2"),
                createMockArticle(3L, "Article 3")
        );
        Page<NewsArticle> page = new PageImpl<>(articles, PageRequest.of(0, 3), 10);

        when(newsArticleRepository.findAll(any(Pageable.class))).thenReturn(page);

        // Act & Assert
        mockMvc.perform(get("/api/news")
                        .param("page", "0")
                        .param("size", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(3))
                .andExpect(jsonPath("$.size").value(3));

        verify(newsArticleRepository).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("GET /api/news - Should return empty page when no articles exist")
    void getAllArticles_WhenNoArticles_ShouldReturnEmptyPage() throws Exception {
        // Arrange
        Page<NewsArticle> emptyPage = new PageImpl<>(List.of(), PageRequest.of(0, 20), 0);
        when(newsArticleRepository.findAll(any(Pageable.class))).thenReturn(emptyPage);

        // Act & Assert
        mockMvc.perform(get("/api/news"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(0))
                .andExpect(jsonPath("$.totalElements").value(0));

        verify(newsArticleRepository).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("GET /api/news/{id} - Should return article and increment view count")
    void getArticleById_WhenArticleExists_ShouldReturnArticleAndIncrementViewCount() throws Exception {
        // Arrange
        NewsArticle article = createMockArticle(1L, "Test Article");
        article.setViewCount(5);

        when(newsArticleRepository.findById(1L)).thenReturn(Optional.of(article));
        when(newsArticleRepository.save(any(NewsArticle.class))).thenReturn(article);

        // Act & Assert
        mockMvc.perform(get("/api/news/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.newsId").value(1))
                .andExpect(jsonPath("$.headline").value("Test Article"))
                .andExpect(jsonPath("$.viewCount").value(6));

        verify(newsArticleRepository).findById(1L);
        verify(newsArticleRepository).save(article);
    }

    @Test
    @DisplayName("GET /api/news/{id} - Should return 404 when article not found")
    void getArticleById_WhenArticleNotFound_ShouldReturn404() throws Exception {
        // Arrange
        when(newsArticleRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/api/news/999"))
                .andExpect(status().isNotFound());

        verify(newsArticleRepository).findById(999L);
        verify(newsArticleRepository, never()).save(any());
    }

    @Test
    @DisplayName("GET /api/news/{id} - Should correctly increment view count from zero")
    void getArticleById_WithZeroViewCount_ShouldIncrementToOne() throws Exception {
        // Arrange
        NewsArticle article = createMockArticle(1L, "Fresh Article");
        article.setViewCount(0);

        when(newsArticleRepository.findById(1L)).thenReturn(Optional.of(article));
        when(newsArticleRepository.save(any(NewsArticle.class))).thenReturn(article);

        // Act & Assert
        mockMvc.perform(get("/api/news/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.viewCount").value(1));

        verify(newsArticleRepository).findById(1L);
    }

    @Test
    @DisplayName("GET /api/news/date-range - Should return articles within date range")
    void getArticlesByDateRange_WhenArticlesExist_ShouldReturnArticles() throws Exception {
        // Arrange
        LocalDateTime start = LocalDateTime.parse("2025-01-01T00:00:00");
        LocalDateTime end = LocalDateTime.parse("2025-01-31T23:59:59");

        List<NewsArticle> articles = Arrays.asList(
                createMockArticle(1L, "January Article 1"),
                createMockArticle(2L, "January Article 2")
        );
        Page<NewsArticle> page = new PageImpl<>(articles, PageRequest.of(0, 20), 2);

        when(newsArticleRepository.findByCreatedAtBetween(eq(start), eq(end), any(Pageable.class)))
                .thenReturn(page);

        // Act & Assert
        mockMvc.perform(get("/api/news/date-range")
                        .param("startDate", "2025-01-01T00:00:00")
                        .param("endDate", "2025-01-31T23:59:59"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].headline").value("January Article 1"))
                .andExpect(jsonPath("$.totalElements").value(2));

        verify(newsArticleRepository).findByCreatedAtBetween(eq(start), eq(end), any(Pageable.class));
    }

    @Test
    @DisplayName("GET /api/news/date-range - Should return empty page when no articles in range")
    void getArticlesByDateRange_WhenNoArticlesInRange_ShouldReturnEmptyPage() throws Exception {
        // Arrange
        LocalDateTime start = LocalDateTime.parse("2025-12-01T00:00:00");
        LocalDateTime end = LocalDateTime.parse("2025-12-31T23:59:59");

        Page<NewsArticle> emptyPage = new PageImpl<>(List.of(), PageRequest.of(0, 20), 0);
        when(newsArticleRepository.findByCreatedAtBetween(eq(start), eq(end), any(Pageable.class)))
                .thenReturn(emptyPage);

        // Act & Assert
        mockMvc.perform(get("/api/news/date-range")
                        .param("startDate", "2025-12-01T00:00:00")
                        .param("endDate", "2025-12-31T23:59:59"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0))
                .andExpect(jsonPath("$.totalElements").value(0));

        verify(newsArticleRepository).findByCreatedAtBetween(eq(start), eq(end), any(Pageable.class));
    }

    @Test
    @DisplayName("GET /api/news/date-range - Should support custom pagination")
    void getArticlesByDateRange_WithCustomPagination_ShouldReturnCorrectPage() throws Exception {
        // Arrange
        LocalDateTime start = LocalDateTime.parse("2025-01-01T00:00:00");
        LocalDateTime end = LocalDateTime.parse("2025-01-31T23:59:59");

        List<NewsArticle> articles = Arrays.asList(
                createMockArticle(3L, "Article 3"),
                createMockArticle(4L, "Article 4")
        );
        Page<NewsArticle> page = new PageImpl<>(articles, PageRequest.of(1, 2), 10);

        when(newsArticleRepository.findByCreatedAtBetween(eq(start), eq(end), any(Pageable.class)))
                .thenReturn(page);

        // Act & Assert
        mockMvc.perform(get("/api/news/date-range")
                        .param("startDate", "2025-01-01T00:00:00")
                        .param("endDate", "2025-01-31T23:59:59")
                        .param("page", "1")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.number").value(1))
                .andExpect(jsonPath("$.size").value(2));

        verify(newsArticleRepository).findByCreatedAtBetween(eq(start), eq(end), any(Pageable.class));
    }

    @Test
    @DisplayName("GET /api/news/by-country - Should return articles filtered by import country")
    void getArticlesByCountry_WithImportCountry_ShouldReturnArticles() throws Exception {
        // Arrange
        List<NewsArticle> articles = Arrays.asList(
                createMockArticle(1L, "USA Import News")
        );
        Page<NewsArticle> page = new PageImpl<>(articles, PageRequest.of(0, 20), 1);

        when(newsArticleRepository.findByCountries(eq(1L), eq(null), any(Pageable.class)))
                .thenReturn(page);

        // Act & Assert
        mockMvc.perform(get("/api/news/by-country")
                        .param("importCountryId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].headline").value("USA Import News"));

        verify(newsArticleRepository).findByCountries(eq(1L), eq(null), any(Pageable.class));
    }

    @Test
    @DisplayName("GET /api/news/by-country - Should return articles filtered by export country")
    void getArticlesByCountry_WithExportCountry_ShouldReturnArticles() throws Exception {
        // Arrange
        List<NewsArticle> articles = Arrays.asList(
                createMockArticle(1L, "China Export News")
        );
        Page<NewsArticle> page = new PageImpl<>(articles, PageRequest.of(0, 20), 1);

        when(newsArticleRepository.findByCountries(eq(null), eq(2L), any(Pageable.class)))
                .thenReturn(page);

        // Act & Assert
        mockMvc.perform(get("/api/news/by-country")
                        .param("exportCountryId", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].headline").value("China Export News"));

        verify(newsArticleRepository).findByCountries(eq(null), eq(2L), any(Pageable.class));
    }

    @Test
    @DisplayName("GET /api/news/by-country - Should return articles filtered by both countries")
    void getArticlesByCountry_WithBothCountries_ShouldReturnArticles() throws Exception {
        // Arrange
        List<NewsArticle> articles = Arrays.asList(
                createMockArticle(1L, "USA-China Trade News")
        );
        Page<NewsArticle> page = new PageImpl<>(articles, PageRequest.of(0, 20), 1);

        when(newsArticleRepository.findByCountries(eq(1L), eq(2L), any(Pageable.class)))
                .thenReturn(page);

        // Act & Assert
        mockMvc.perform(get("/api/news/by-country")
                        .param("importCountryId", "1")
                        .param("exportCountryId", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].headline").value("USA-China Trade News"));

        verify(newsArticleRepository).findByCountries(eq(1L), eq(2L), any(Pageable.class));
    }

    @Test
    @DisplayName("GET /api/news/by-country - Should return empty page when no articles match")
    void getArticlesByCountry_WhenNoMatch_ShouldReturnEmptyPage() throws Exception {
        // Arrange
        Page<NewsArticle> emptyPage = new PageImpl<>(List.of(), PageRequest.of(0, 20), 0);
        when(newsArticleRepository.findByCountries(eq(999L), eq(null), any(Pageable.class)))
                .thenReturn(emptyPage);

        // Act & Assert
        mockMvc.perform(get("/api/news/by-country")
                        .param("importCountryId", "999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0))
                .andExpect(jsonPath("$.totalElements").value(0));

        verify(newsArticleRepository).findByCountries(eq(999L), eq(null), any(Pageable.class));
    }

    @Test
    @DisplayName("GET /api/news/by-country - Should support pagination")
    void getArticlesByCountry_WithPagination_ShouldReturnCorrectPage() throws Exception {
        // Arrange
        List<NewsArticle> articles = Arrays.asList(
                createMockArticle(5L, "Article 5"),
                createMockArticle(6L, "Article 6")
        );
        Page<NewsArticle> page = new PageImpl<>(articles, PageRequest.of(1, 2), 10);

        when(newsArticleRepository.findByCountries(eq(1L), eq(null), any(Pageable.class)))
                .thenReturn(page);

        // Act & Assert
        mockMvc.perform(get("/api/news/by-country")
                        .param("importCountryId", "1")
                        .param("page", "1")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.number").value(1))
                .andExpect(jsonPath("$.size").value(2));

        verify(newsArticleRepository).findByCountries(eq(1L), eq(null), any(Pageable.class));
    }

    private NewsArticle createMockArticle(Long id, String headline) {
        Country usa = new Country();
        usa.setId(1L);
        usa.setCountry("United States");
        usa.setIso3("USA");

        Country china = new Country();
        china.setId(2L);
        china.setCountry("China");
        china.setIso3("CHN");

        return NewsArticle.builder()
                .newsId(id)
                .headline(headline)
                .summary("Summary for " + headline)
                .adminImpact("Admin impact description")
                .userImpact("User impact description")
                .originalUrl("https://example.com/article-" + id)
                .tags("[\"trade\",\"tariff\"]")
                .affectedPercentage(25)
                .affectedDirection(ImpactDirection.NEGATIVE)
                .importCountry(usa)
                .exportCountry(china)
                .htsCodes("[\"8542.31\"]")
                .effectiveDate(LocalDate.of(2025, 1, 15))
                .urgencyLevel("high")
                .perplexityId("perplexity-" + id)
                .citations("[{\"source\":\"Reuters\",\"url\":\"https://reuters.com\"}]")
                .viewCount(0)
                .likeCount(0)
                .commentCount(0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }
}
