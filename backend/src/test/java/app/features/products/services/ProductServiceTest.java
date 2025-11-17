package app.features.products.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import app.exceptions.ResourceNotFoundException;
import app.features.products.Product;
import app.features.products.dto.CreateProductRequest;
import app.features.products.dto.DeleteProductResponse;
import app.features.products.dto.ProductResponse;
import app.features.products.dto.UpdateProductRequest;
import app.features.products.repositories.ProductRepository;
import app.features.tariffs.entities.Country;
import app.features.tariffs.entities.HtsCode;
import app.features.tariffs.repositories.CountryRepository;
import app.features.tariffs.repositories.HtsCodeRepository;
import app.utilities.AuthUtils;

public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private HtsCodeRepository htsCodeRepository;

    @Mock
    private CountryRepository countryRepository;

    @InjectMocks
    private ProductService productService;

    private static final String TEST_USER_ID = "user_test123";
    private static final Long TEST_PRODUCT_ID = 1L;
    private static final Long TEST_HTS_CODE_ID = 100L;
    private static final Long TEST_COUNTRY_ID_USA = 200L;
    private static final Long TEST_COUNTRY_ID_CHN = 201L;

    private HtsCode mockHtsCode;
    private Country mockCountryUSA;
    private Country mockCountryCHN;
    private Product mockProduct;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Setup mock HTS code
        mockHtsCode = new HtsCode();
        mockHtsCode.setId(TEST_HTS_CODE_ID);
        mockHtsCode.setHtsCode("8517120000");
        mockHtsCode.setBriefDescription("Telephones for cellular networks");

        // Setup mock countries
        mockCountryUSA = new Country();
        mockCountryUSA.setId(TEST_COUNTRY_ID_USA);
        mockCountryUSA.setIso3("USA");

        mockCountryCHN = new Country();
        mockCountryCHN.setId(TEST_COUNTRY_ID_CHN);
        mockCountryCHN.setIso3("CHN");

        // Setup mock product
        mockProduct = Product.builder()
                .id(TEST_PRODUCT_ID)
                .clerkUserId(TEST_USER_ID)
                .name("iPhone 15")
                .notes("Test product")
                .htsCode(mockHtsCode)
                .importCountryId(TEST_COUNTRY_ID_USA)
                .exportCountryId(TEST_COUNTRY_ID_CHN)
                .weightKg(200) // grams as Integer
                .volumeCubicMeters(1000) // cubic centimeters as Integer
                .goodsValue(new BigDecimal("999.99"))
                .build();
    }

    @Test
    @DisplayName("Create Product - Success")
    void testCreateProduct_Success() {
        try (MockedStatic<AuthUtils> authUtils = mockStatic(AuthUtils.class)) {
            authUtils.when(AuthUtils::getCurrentUserId).thenReturn(TEST_USER_ID);

            // Given
            CreateProductRequest request = CreateProductRequest.builder()
                    .htsCodeId(TEST_HTS_CODE_ID)
                    .name("iPhone 15")
                    .notes("Test product")
                    .importCountryIso3("USA")
                    .exportCountryIso3("CHN")
                    .weightKg(200)
                    .volumeCubicMeters(1000)
                    .goodsValue(new BigDecimal("999.99"))
                    .build();

            when(htsCodeRepository.findById(TEST_HTS_CODE_ID)).thenReturn(Optional.of(mockHtsCode));
            when(countryRepository.findByIso3("USA")).thenReturn(Optional.of(mockCountryUSA));
            when(countryRepository.findByIso3("CHN")).thenReturn(Optional.of(mockCountryCHN));
            when(productRepository.save(any(Product.class))).thenReturn(mockProduct);
            when(countryRepository.findById(TEST_COUNTRY_ID_USA)).thenReturn(Optional.of(mockCountryUSA));
            when(countryRepository.findById(TEST_COUNTRY_ID_CHN)).thenReturn(Optional.of(mockCountryCHN));

            // When
            ProductResponse response = productService.createProduct(request);

            // Then
            assertNotNull(response);
            assertEquals(TEST_PRODUCT_ID, response.getId());
            assertEquals("iPhone 15", response.getName());
            assertEquals("USA", response.getImportCountryIso3());
            assertEquals("CHN", response.getExportCountryIso3());
            verify(productRepository).save(any(Product.class));
        }
    }

    @Test
    @DisplayName("Create Product - HTS Code Not Found")
    void testCreateProduct_HtsCodeNotFound() {
        try (MockedStatic<AuthUtils> authUtils = mockStatic(AuthUtils.class)) {
            authUtils.when(AuthUtils::getCurrentUserId).thenReturn(TEST_USER_ID);

            CreateProductRequest request = CreateProductRequest.builder()
                    .htsCodeId(999L)
                    .name("Test Product")
                    .build();

            when(htsCodeRepository.findById(999L)).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class, () -> {
                productService.createProduct(request);
            });
        }
    }

    @Test
    @DisplayName("Get All User Products - Success")
    void testGetAllUserProducts_Success() {
        try (MockedStatic<AuthUtils> authUtils = mockStatic(AuthUtils.class)) {
            authUtils.when(AuthUtils::getCurrentUserId).thenReturn(TEST_USER_ID);

            List<Product> mockProducts = Arrays.asList(mockProduct);
            when(productRepository.findByClerkUserIdOrderByCreatedAtDesc(TEST_USER_ID))
                    .thenReturn(mockProducts);
            when(countryRepository.findById(TEST_COUNTRY_ID_USA)).thenReturn(Optional.of(mockCountryUSA));
            when(countryRepository.findById(TEST_COUNTRY_ID_CHN)).thenReturn(Optional.of(mockCountryCHN));

            List<ProductResponse> responses = productService.getAllUserProducts();

            assertNotNull(responses);
            assertEquals(1, responses.size());
            assertEquals("iPhone 15", responses.get(0).getName());
            verify(productRepository).findByClerkUserIdOrderByCreatedAtDesc(TEST_USER_ID);
        }
    }

    @Test
    @DisplayName("Get All User Products - Empty List")
    void testGetAllUserProducts_Empty() {
        try (MockedStatic<AuthUtils> authUtils = mockStatic(AuthUtils.class)) {
            authUtils.when(AuthUtils::getCurrentUserId).thenReturn(TEST_USER_ID);

            when(productRepository.findByClerkUserIdOrderByCreatedAtDesc(TEST_USER_ID))
                    .thenReturn(Arrays.asList());

            List<ProductResponse> responses = productService.getAllUserProducts();

            assertNotNull(responses);
            assertEquals(0, responses.size());
        }
    }

    @Test
    @DisplayName("Get Product By ID - Success")
    void testGetProductById_Success() {
        try (MockedStatic<AuthUtils> authUtils = mockStatic(AuthUtils.class)) {
            authUtils.when(AuthUtils::getCurrentUserId).thenReturn(TEST_USER_ID);

            when(productRepository.findByIdAndClerkUserId(TEST_PRODUCT_ID, TEST_USER_ID))
                    .thenReturn(Optional.of(mockProduct));
            when(countryRepository.findById(TEST_COUNTRY_ID_USA)).thenReturn(Optional.of(mockCountryUSA));
            when(countryRepository.findById(TEST_COUNTRY_ID_CHN)).thenReturn(Optional.of(mockCountryCHN));

            ProductResponse response = productService.getProductById(TEST_PRODUCT_ID);

            assertNotNull(response);
            assertEquals(TEST_PRODUCT_ID, response.getId());
            assertEquals("iPhone 15", response.getName());
        }
    }

    @Test
    @DisplayName("Get Product By ID - Not Found")
    void testGetProductById_NotFound() {
        try (MockedStatic<AuthUtils> authUtils = mockStatic(AuthUtils.class)) {
            authUtils.when(AuthUtils::getCurrentUserId).thenReturn(TEST_USER_ID);

            when(productRepository.findByIdAndClerkUserId(999L, TEST_USER_ID))
                    .thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class, () -> {
                productService.getProductById(999L);
            });
        }
    }

    @Test
    @DisplayName("Update Product - Success")
    void testUpdateProduct_Success() {
        try (MockedStatic<AuthUtils> authUtils = mockStatic(AuthUtils.class)) {
            authUtils.when(AuthUtils::getCurrentUserId).thenReturn(TEST_USER_ID);

            UpdateProductRequest request = UpdateProductRequest.builder()
                    .name("Updated iPhone 15 Pro")
                    .notes("Updated notes")
                    .importCountryIso3("USA")
                    .exportCountryIso3("CHN")
                    .weightKg(250)
                    .build();

            when(productRepository.findByIdAndClerkUserId(TEST_PRODUCT_ID, TEST_USER_ID))
                    .thenReturn(Optional.of(mockProduct));
            when(countryRepository.findByIso3("USA")).thenReturn(Optional.of(mockCountryUSA));
            when(countryRepository.findByIso3("CHN")).thenReturn(Optional.of(mockCountryCHN));
            when(productRepository.save(any(Product.class))).thenReturn(mockProduct);
            when(countryRepository.findById(TEST_COUNTRY_ID_USA)).thenReturn(Optional.of(mockCountryUSA));
            when(countryRepository.findById(TEST_COUNTRY_ID_CHN)).thenReturn(Optional.of(mockCountryCHN));

            ProductResponse response = productService.updateProduct(TEST_PRODUCT_ID, request);

            assertNotNull(response);
            verify(productRepository).save(mockProduct);
        }
    }

    @Test
    @DisplayName("Update Product - Not Found")
    void testUpdateProduct_NotFound() {
        try (MockedStatic<AuthUtils> authUtils = mockStatic(AuthUtils.class)) {
            authUtils.when(AuthUtils::getCurrentUserId).thenReturn(TEST_USER_ID);

            UpdateProductRequest request = UpdateProductRequest.builder()
                    .name("Updated Name")
                    .build();

            when(productRepository.findByIdAndClerkUserId(999L, TEST_USER_ID))
                    .thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class, () -> {
                productService.updateProduct(999L, request);
            });
        }
    }

    @Test
    @DisplayName("Delete Product - Success")
    void testDeleteProduct_Success() {
        try (MockedStatic<AuthUtils> authUtils = mockStatic(AuthUtils.class)) {
            authUtils.when(AuthUtils::getCurrentUserId).thenReturn(TEST_USER_ID);

            when(productRepository.findByIdAndClerkUserId(TEST_PRODUCT_ID, TEST_USER_ID))
                    .thenReturn(Optional.of(mockProduct));

            DeleteProductResponse response = productService.deleteProduct(TEST_PRODUCT_ID);

            assertNotNull(response);
            assertNotNull(response.getMessage());
            assertEquals(TEST_PRODUCT_ID, response.getProductId());
            verify(productRepository).delete(mockProduct);
        }
    }

    @Test
    @DisplayName("Delete Product - Not Found")
    void testDeleteProduct_NotFound() {
        try (MockedStatic<AuthUtils> authUtils = mockStatic(AuthUtils.class)) {
            authUtils.when(AuthUtils::getCurrentUserId).thenReturn(TEST_USER_ID);

            when(productRepository.findByIdAndClerkUserId(999L, TEST_USER_ID))
                    .thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class, () -> {
                productService.deleteProduct(999L);
            });
        }
    }

    @Test
    @DisplayName("Get User Product Count - Success")
    void testGetUserProductCount_Success() {
        try (MockedStatic<AuthUtils> authUtils = mockStatic(AuthUtils.class)) {
            authUtils.when(AuthUtils::getCurrentUserId).thenReturn(TEST_USER_ID);

            when(productRepository.countByClerkUserId(TEST_USER_ID)).thenReturn(5L);

            long count = productService.getUserProductCount();

            assertEquals(5L, count);
            verify(productRepository).countByClerkUserId(TEST_USER_ID);
        }
    }

    @Test
    @DisplayName("Get Products By HTS Code - Success")
    void testGetProductsByHtsCode_Success() {
        try (MockedStatic<AuthUtils> authUtils = mockStatic(AuthUtils.class)) {
            authUtils.when(AuthUtils::getCurrentUserId).thenReturn(TEST_USER_ID);

            List<Product> mockProducts = Arrays.asList(mockProduct);
            when(productRepository.findByHtsCodeIdAndClerkUserId(TEST_HTS_CODE_ID, TEST_USER_ID))
                    .thenReturn(mockProducts);
            when(countryRepository.findById(TEST_COUNTRY_ID_USA)).thenReturn(Optional.of(mockCountryUSA));
            when(countryRepository.findById(TEST_COUNTRY_ID_CHN)).thenReturn(Optional.of(mockCountryCHN));

            List<ProductResponse> responses = productService.getProductsByHtsCode(TEST_HTS_CODE_ID);

            assertNotNull(responses);
            assertEquals(1, responses.size());
            verify(productRepository).findByHtsCodeIdAndClerkUserId(TEST_HTS_CODE_ID, TEST_USER_ID);
        }
    }

    @Test
    @DisplayName("Create Product With Null Country Codes - Success")
    void testCreateProduct_NullCountryCodes() {
        try (MockedStatic<AuthUtils> authUtils = mockStatic(AuthUtils.class)) {
            authUtils.when(AuthUtils::getCurrentUserId).thenReturn(TEST_USER_ID);

            CreateProductRequest request = CreateProductRequest.builder()
                    .htsCodeId(TEST_HTS_CODE_ID)
                    .name("Test Product")
                    .importCountryIso3(null)
                    .exportCountryIso3(null)
                    .build();

            Product productWithoutCountries = Product.builder()
                    .id(TEST_PRODUCT_ID)
                    .clerkUserId(TEST_USER_ID)
                    .name("Test Product")
                    .htsCode(mockHtsCode)
                    .importCountryId(null)
                    .exportCountryId(null)
                    .build();

            when(htsCodeRepository.findById(TEST_HTS_CODE_ID)).thenReturn(Optional.of(mockHtsCode));
            when(productRepository.save(any(Product.class))).thenReturn(productWithoutCountries);

            ProductResponse response = productService.createProduct(request);

            assertNotNull(response);
            assertNull(response.getImportCountryIso3());
            assertNull(response.getExportCountryIso3());
        }
    }
}
