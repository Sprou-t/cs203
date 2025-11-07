package app.features.products.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;

import app.exceptions.GlobalExceptionHandler;
import app.exceptions.ResourceNotFoundException;
import app.features.products.dto.CreateProductRequest;
import app.features.products.dto.DeleteProductResponse;
import app.features.products.dto.ProductResponse;
import app.features.products.dto.UpdateProductRequest;
import app.features.products.services.ProductService;

public class ProductControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductController productController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(productController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private ProductResponse createMockProductResponse() {
        ProductResponse.HtsCodeInfo htsCodeInfo = ProductResponse.HtsCodeInfo.builder()
                .id(100L)
                .htsCode("8471.30.0100")
                .briefDescription("Portable automatic data processing machines")
                .countryCode("USA")
                .build();

        return ProductResponse.builder()
                .id(1L)
                .name("Test Product")
                .notes("Test notes")
                .htsCode(htsCodeInfo)
                .importCountryIso3("USA")
                .exportCountryIso3("CHN")
                .weightKg(100)
                .volumeCubicMeters(5)
                .goodsValue(new BigDecimal("10000.00"))
                .build();
    }

    @Test
    @DisplayName("POST /api/v1/products - Create Product Success")
    void testCreateProduct_Success() throws Exception {
        CreateProductRequest request = new CreateProductRequest();
        request.setName("Test Product");
        request.setNotes("Test notes");
        request.setHtsCodeId(100L);
        request.setImportCountryIso3("USA");
        request.setExportCountryIso3("CHN");
        request.setWeightKg(100);
        request.setVolumeCubicMeters(5);
        request.setGoodsValue(new BigDecimal("10000.00"));

        ProductResponse mockResponse = createMockProductResponse();
        when(productService.createProduct(any(CreateProductRequest.class))).thenReturn(mockResponse);

        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test Product"))
                .andExpect(jsonPath("$.htsCode.id").value(100))
                .andExpect(jsonPath("$.importCountryIso3").value("USA"))
                .andExpect(jsonPath("$.exportCountryIso3").value("CHN"));
    }

    @Test
    @DisplayName("POST /api/v1/products - Create Product With Minimum Required Fields")
    void testCreateProduct_MinimumFields() throws Exception {
        CreateProductRequest request = new CreateProductRequest();
        request.setHtsCodeId(100L);

        ProductResponse.HtsCodeInfo htsCodeInfo = ProductResponse.HtsCodeInfo.builder()
                .id(100L)
                .htsCode("8471.30.0100")
                .build();

        ProductResponse mockResponse = ProductResponse.builder()
                .id(1L)
                .htsCode(htsCodeInfo)
                .build();

        when(productService.createProduct(any(CreateProductRequest.class))).thenReturn(mockResponse);

        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.htsCode.id").value(100));
    }

    @Test
    @DisplayName("POST /api/v1/products - Create Product Missing HtsCodeId")
    void testCreateProduct_MissingHtsCodeId() throws Exception {
        CreateProductRequest request = new CreateProductRequest();
        request.setName("Test Product");

        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/products - Create Product HTS Code Not Found")
    void testCreateProduct_HtsCodeNotFound() throws Exception {
        CreateProductRequest request = new CreateProductRequest();
        request.setHtsCodeId(999L);

        when(productService.createProduct(any(CreateProductRequest.class)))
                .thenThrow(new ResourceNotFoundException("HTS code not found with ID: 999"));

        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/v1/products - Get All Products Success")
    void testGetAllProducts_Success() throws Exception {
        List<ProductResponse> mockProducts = Arrays.asList(
                createMockProductResponse(),
                createMockProductResponse());

        when(productService.getAllUserProducts()).thenReturn(mockProducts);

        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Test Product"));
    }

    @Test
    @DisplayName("GET /api/v1/products - Get All Products Empty List")
    void testGetAllProducts_EmptyList() throws Exception {
        when(productService.getAllUserProducts()).thenReturn(Arrays.asList());

        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("GET /api/v1/products/{id} - Get Product By ID Success")
    void testGetProductById_Success() throws Exception {
        ProductResponse mockResponse = createMockProductResponse();
        when(productService.getProductById(1L)).thenReturn(mockResponse);

        mockMvc.perform(get("/api/v1/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test Product"))
                .andExpect(jsonPath("$.htsCode.id").value(100));
    }

    @Test
    @DisplayName("GET /api/v1/products/{id} - Product Not Found")
    void testGetProductById_NotFound() throws Exception {
        when(productService.getProductById(999L))
                .thenThrow(new ResourceNotFoundException("Product not found with ID: 999"));

        mockMvc.perform(get("/api/v1/products/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /api/v1/products/{id} - Update Product Success")
    void testUpdateProduct_Success() throws Exception {
        UpdateProductRequest request = new UpdateProductRequest();
        request.setName("Updated Product");
        request.setNotes("Updated notes");

        ProductResponse mockResponse = createMockProductResponse();
        mockResponse.setName("Updated Product");
        mockResponse.setNotes("Updated notes");

        when(productService.updateProduct(anyLong(), any(UpdateProductRequest.class)))
                .thenReturn(mockResponse);

        mockMvc.perform(put("/api/v1/products/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Updated Product"))
                .andExpect(jsonPath("$.notes").value("Updated notes"));
    }

    @Test
    @DisplayName("PUT /api/v1/products/{id} - Update Product Not Found")
    void testUpdateProduct_NotFound() throws Exception {
        UpdateProductRequest request = new UpdateProductRequest();
        request.setName("Updated Product");

        when(productService.updateProduct(anyLong(), any(UpdateProductRequest.class)))
                .thenThrow(new ResourceNotFoundException("Product not found with ID: 999"));

        mockMvc.perform(put("/api/v1/products/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /api/v1/products/{id} - Update Product HTS Code")
    void testUpdateProduct_UpdateHtsCode() throws Exception {
        UpdateProductRequest request = new UpdateProductRequest();
        request.setHtsCodeId(200L);

        ProductResponse.HtsCodeInfo htsCodeInfo = ProductResponse.HtsCodeInfo.builder()
                .id(200L)
                .htsCode("8517.12.00")
                .build();

        ProductResponse mockResponse = createMockProductResponse();
        mockResponse.setHtsCode(htsCodeInfo);

        when(productService.updateProduct(anyLong(), any(UpdateProductRequest.class)))
                .thenReturn(mockResponse);

        mockMvc.perform(put("/api/v1/products/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.htsCode.id").value(200));
    }

    @Test
    @DisplayName("PUT /api/v1/products/{id} - Update Product Countries")
    void testUpdateProduct_UpdateCountries() throws Exception {
        UpdateProductRequest request = new UpdateProductRequest();
        request.setImportCountryIso3("GBR");
        request.setExportCountryIso3("DEU");

        ProductResponse mockResponse = createMockProductResponse();
        mockResponse.setImportCountryIso3("GBR");
        mockResponse.setExportCountryIso3("DEU");

        when(productService.updateProduct(anyLong(), any(UpdateProductRequest.class)))
                .thenReturn(mockResponse);

        mockMvc.perform(put("/api/v1/products/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.importCountryIso3").value("GBR"))
                .andExpect(jsonPath("$.exportCountryIso3").value("DEU"));
    }

    @Test
    @DisplayName("DELETE /api/v1/products/{id} - Delete Product Success")
    void testDeleteProduct_Success() throws Exception {
        DeleteProductResponse mockResponse = DeleteProductResponse.success(1L, "Test Product");
        when(productService.deleteProduct(1L)).thenReturn(mockResponse);

        mockMvc.perform(delete("/api/v1/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Product deleted successfully"))
                .andExpect(jsonPath("$.productId").value(1))
                .andExpect(jsonPath("$.productName").value("Test Product"));
    }

    @Test
    @DisplayName("DELETE /api/v1/products/{id} - Delete Product Not Found")
    void testDeleteProduct_NotFound() throws Exception {
        when(productService.deleteProduct(999L))
                .thenThrow(new ResourceNotFoundException("Product not found with ID: 999"));

        mockMvc.perform(delete("/api/v1/products/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/v1/products/count - Get Product Count Success")
    void testGetProductCount_Success() throws Exception {
        when(productService.getUserProductCount()).thenReturn(5L);

        mockMvc.perform(get("/api/v1/products/count"))
                .andExpect(status().isOk())
                .andExpect(content().string("5"));
    }

    @Test
    @DisplayName("GET /api/v1/products/count - Get Product Count Zero")
    void testGetProductCount_Zero() throws Exception {
        when(productService.getUserProductCount()).thenReturn(0L);

        mockMvc.perform(get("/api/v1/products/count"))
                .andExpect(status().isOk())
                .andExpect(content().string("0"));
    }

    @Test
    @DisplayName("GET /api/v1/products/by-hts-code/{htsCodeId} - Get Products By HTS Code Success")
    void testGetProductsByHtsCode_Success() throws Exception {
        List<ProductResponse> mockProducts = Arrays.asList(
                createMockProductResponse(),
                createMockProductResponse());

        when(productService.getProductsByHtsCode(100L)).thenReturn(mockProducts);

        mockMvc.perform(get("/api/v1/products/by-hts-code/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].htsCode.id").value(100));
    }

    @Test
    @DisplayName("GET /api/v1/products/by-hts-code/{htsCodeId} - Get Products By HTS Code Empty")
    void testGetProductsByHtsCode_Empty() throws Exception {
        when(productService.getProductsByHtsCode(100L)).thenReturn(Arrays.asList());

        mockMvc.perform(get("/api/v1/products/by-hts-code/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("POST /api/v1/products - Create Product With Negative Weight")
    void testCreateProduct_NegativeWeight() throws Exception {
        CreateProductRequest request = new CreateProductRequest();
        request.setHtsCodeId(100L);
        request.setWeightKg(-10);

        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/products - Create Product With Negative Volume")
    void testCreateProduct_NegativeVolume() throws Exception {
        CreateProductRequest request = new CreateProductRequest();
        request.setHtsCodeId(100L);
        request.setVolumeCubicMeters(-2);

        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/products - Create Product With Negative Goods Value")
    void testCreateProduct_NegativeGoodsValue() throws Exception {
        CreateProductRequest request = new CreateProductRequest();
        request.setHtsCodeId(100L);
        request.setGoodsValue(new BigDecimal("-1000.00"));

        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
