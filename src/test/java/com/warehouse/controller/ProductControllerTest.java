package com.warehouse.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.warehouse.dto.ProductRequest;
import com.warehouse.entity.Product;
import com.warehouse.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * ProductController 集成测试
 */
@SpringBootTest
@AutoConfigureMockMvc
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @Autowired
    private ObjectMapper objectMapper;

    private Product testProduct;
    private ProductRequest productRequest;

    @BeforeEach
    void setUp() {
        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setProductCode("P001");
        testProduct.setProductName("测试商品");
        testProduct.setDescription("测试商品描述");
        testProduct.setCurrentStock(100);
        testProduct.setSafeStock(10);
        testProduct.setCreatedAt(LocalDateTime.now());
        testProduct.setUpdatedAt(LocalDateTime.now());

        productRequest = new ProductRequest();
        productRequest.setProductCode("P002");
        productRequest.setProductName("新商品");
        productRequest.setDescription("新商品描述");
        productRequest.setCurrentStock(50);
        productRequest.setSafeStock(5);
    }

    @Test
    @WithMockUser(roles = "OPERATOR")
    void testGetAllProducts() throws Exception {
        // Given
        List<Product> products = Arrays.asList(testProduct);
        when(productService.findAllProducts()).thenReturn(products);

        // When & Then
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.data[0].productName").value("测试商品"))
                .andExpect(jsonPath("$.data[0].currentStock").value(100));

        verify(productService, times(1)).findAllProducts();
    }

    @Test
    @WithMockUser(roles = "OPERATOR")
    void testGetProductById_Success() throws Exception {
        // Given
        when(productService.findById(1L)).thenReturn(Optional.of(testProduct));

        // When & Then
        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.productName").value("测试商品"));

        verify(productService, times(1)).findById(1L);
    }

    @Test
    @WithMockUser(roles = "OPERATOR")
    void testGetProductById_NotFound() throws Exception {
        // Given
        when(productService.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/api/products/999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        verify(productService, times(1)).findById(999L);
    }

    @Test
    @WithMockUser(roles = "OPERATOR")
    void testGetProductByCode_Success() throws Exception {
        // Given
        when(productService.findByProductCode("P001")).thenReturn(Optional.of(testProduct));

        // When & Then
        mockMvc.perform(get("/api/products/code/P001"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.productCode").value("P001"))
                .andExpect(jsonPath("$.data.productName").value("测试商品"));

        verify(productService, times(1)).findByProductCode("P001");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testCreateProduct_Success() throws Exception {
        // Given
        when(productService.createProduct(any(ProductRequest.class))).thenReturn(testProduct);

        // When & Then
        mockMvc.perform(post("/api/products")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.productName").value("测试商品"));

        verify(productService, times(1)).createProduct(any(ProductRequest.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testCreateProduct_ValidationError() throws Exception {
        // Given
        productRequest.setProductName(""); // 空名称应该触发验证错误

        // When & Then
        mockMvc.perform(post("/api/products")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productRequest)))
                .andExpect(status().isBadRequest());

        verify(productService, never()).createProduct(any(ProductRequest.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testCreateProduct_Forbidden() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/products")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productRequest)))
                .andExpect(status().isForbidden());

        verify(productService, never()).createProduct(any(ProductRequest.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testUpdateProduct_Success() throws Exception {
        // Given
        when(productService.updateProduct(eq(1L), any(ProductRequest.class))).thenReturn(testProduct);

        // When & Then
        mockMvc.perform(put("/api/products/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.productName").value("测试商品"));

        verify(productService, times(1)).updateProduct(eq(1L), any(ProductRequest.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testUpdateProduct_NotFound() throws Exception {
        // Given
        when(productService.updateProduct(eq(999L), any(ProductRequest.class)))
                .thenThrow(new IllegalArgumentException("商品不存在"));

        // When & Then
        mockMvc.perform(put("/api/products/999")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productRequest)))
                .andExpect(status().isBadRequest());

        verify(productService, times(1)).updateProduct(eq(999L), any(ProductRequest.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testDeleteProduct_Success() throws Exception {
        // Given
        doNothing().when(productService).deleteProduct(1L);

        // When & Then
        mockMvc.perform(delete("/api/products/1")
                        .with(csrf()))
                .andExpect(status().isOk());

        verify(productService, times(1)).deleteProduct(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testDeleteProduct_NotFound() throws Exception {
        // Given
        doThrow(new IllegalArgumentException("商品不存在")).when(productService).deleteProduct(999L);

        // When & Then
        mockMvc.perform(delete("/api/products/999")
                        .with(csrf()))
                .andExpect(status().isBadRequest());

        verify(productService, times(1)).deleteProduct(999L);
    }

    @Test
    @WithMockUser(roles = "OPERATOR")
    void testSearchProducts() throws Exception {
        // Given
        List<Product> products = Arrays.asList(testProduct);
        when(productService.searchProducts("测试")).thenReturn(products);

        // When & Then
        mockMvc.perform(get("/api/products/search")
                        .param("keyword", "测试"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].productName").value("测试商品"));

        verify(productService, times(1)).searchProducts("测试");
    }

    @Test
    @WithMockUser(roles = "OPERATOR")
    void testGetLowStockProducts() throws Exception {
        // Given
        List<Product> products = Arrays.asList(testProduct);
        when(productService.getLowStockProducts()).thenReturn(products);

        // When & Then
        mockMvc.perform(get("/api/products/low-stock"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].productName").value("测试商品"));

        verify(productService, times(1)).getLowStockProducts();
    }

    @Test
    @WithMockUser(roles = "OPERATOR")
    void testGetZeroStockProducts() throws Exception {
        // Given
        List<Product> products = Arrays.asList(testProduct);
        when(productService.getZeroStockProducts()).thenReturn(products);

        // When & Then
        mockMvc.perform(get("/api/products/zero-stock"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].productName").value("测试商品"));

        verify(productService, times(1)).getZeroStockProducts();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetProductStatistics() throws Exception {
        // Given
        ProductService.ProductStatistics stats = new ProductService.ProductStatistics(100L, 10L, 5000L);
        when(productService.getStatistics()).thenReturn(stats);

        // When & Then
        mockMvc.perform(get("/api/products/statistics"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalProducts").value(100))
                .andExpect(jsonPath("$.data.lowStockProducts").value(10))
                .andExpect(jsonPath("$.data.totalStockQuantity").value(5000));

        verify(productService, times(1)).getStatistics();
    }

    @Test
    void testUnauthorizedAccess() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isForbidden());

        verify(productService, never()).findAllProducts();
    }
}