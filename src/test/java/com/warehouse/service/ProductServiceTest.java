package com.warehouse.service;

import com.warehouse.dto.ProductRequest;
import com.warehouse.entity.Product;
import com.warehouse.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ProductService 单元测试
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product testProduct;
    private ProductRequest testProductRequest;

    @BeforeEach
    void setUp() {
        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setProductCode("P001");
        testProduct.setProductName("测试商品");
        testProduct.setDescription("测试描述");
        testProduct.setCurrentStock(100);
        testProduct.setSafeStock(10);
        testProduct.setCreatedAt(LocalDateTime.now());
        testProduct.setUpdatedAt(LocalDateTime.now());

        testProductRequest = new ProductRequest();
        testProductRequest.setProductCode("P002");
        testProductRequest.setProductName("新商品");
        testProductRequest.setDescription("新商品描述");
        testProductRequest.setCurrentStock(50);
        testProductRequest.setSafeStock(5);
    }

    @Test
    void testFindAllProducts() {
        // Given
        List<Product> expectedProducts = Arrays.asList(testProduct);
        when(productRepository.findAll()).thenReturn(expectedProducts);

        // When
        List<Product> actualProducts = productService.findAllProducts();

        // Then
        assertEquals(expectedProducts.size(), actualProducts.size());
        assertEquals(expectedProducts.get(0).getProductName(), actualProducts.get(0).getProductName());
        verify(productRepository, times(1)).findAll();
    }

    @Test
    void testFindById_Success() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        // When
        Optional<Product> result = productService.findById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testProduct.getProductName(), result.get().getProductName());
        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    void testFindById_NotFound() {
        // Given
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        Optional<Product> result = productService.findById(999L);

        // Then
        assertFalse(result.isPresent());
        verify(productRepository, times(1)).findById(999L);
    }

    @Test
    void testFindByProductCode_Success() {
        // Given
        when(productRepository.findByProductCode("P001")).thenReturn(Optional.of(testProduct));

        // When
        Optional<Product> result = productService.findByProductCode("P001");

        // Then
        assertTrue(result.isPresent());
        assertEquals(testProduct.getProductCode(), result.get().getProductCode());
        verify(productRepository, times(1)).findByProductCode("P001");
    }

    @Test
    void testCreateProduct_Success() {
        // Given
        when(productRepository.existsByProductCode(testProductRequest.getProductCode())).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        // When
        Product result = productService.createProduct(testProductRequest);

        // Then
        assertNotNull(result);
        verify(productRepository, times(1)).existsByProductCode(testProductRequest.getProductCode());
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void testCreateProduct_DuplicateName() {
        // Given
        when(productRepository.existsByProductCode(testProductRequest.getProductCode())).thenReturn(true);

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> productService.createProduct(testProductRequest)
        );
        assertEquals("商品编码已存在: " + testProductRequest.getProductCode(), exception.getMessage());
        verify(productRepository, times(1)).existsByProductCode(testProductRequest.getProductCode());
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void testUpdateProduct_Success() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.existsByProductCode(testProductRequest.getProductCode())).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        // When
        Product result = productService.updateProduct(1L, testProductRequest);

        // Then
        assertNotNull(result);
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void testUpdateProduct_NotFound() {
        // Given
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> productService.updateProduct(999L, testProductRequest)
        );
        assertEquals("商品不存在: 999", exception.getMessage());
        verify(productRepository, times(1)).findById(999L);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void testUpdateStock_Success() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        // When
        Product result = productService.updateStock(1L, 20);

        // Then
        assertNotNull(result);
        assertEquals(120, result.getCurrentStock()); // 100 + 20
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void testUpdateStock_InsufficientStock() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        // When & Then
        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> productService.updateStock(1L, -150) // 尝试减少150，但只有100库存
        );
        assertEquals("库存不足，无法完成操作", exception.getMessage());
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void testDeleteProduct_Success() {
        // Given
        testProduct.setCurrentStock(0); // 设置库存为0才能删除
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        doNothing().when(productRepository).deleteById(1L);

        // When
        productService.deleteProduct(1L);

        // Then
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteProduct_NotFound() {
        // Given
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> productService.deleteProduct(999L)
        );
        assertEquals("商品不存在: 999", exception.getMessage());
        verify(productRepository, times(1)).findById(999L);
        verify(productRepository, never()).deleteById(anyLong());
    }

    @Test
    void testSearchProducts() {
        // Given
        List<Product> expectedProducts = Arrays.asList(testProduct);
        when(productRepository.findByKeyword("测试")).thenReturn(expectedProducts);

        // When
        List<Product> result = productService.searchProducts("测试");

        // Then
        assertEquals(expectedProducts.size(), result.size());
        assertEquals(expectedProducts.get(0).getProductName(), result.get(0).getProductName());
        verify(productRepository, times(1)).findByKeyword("测试");
    }

    @Test
    void testGetLowStockProducts() {
        // Given
        Product lowStockProduct = new Product();
        lowStockProduct.setCurrentStock(5);
        lowStockProduct.setSafeStock(10);
        List<Product> expectedProducts = Arrays.asList(lowStockProduct);
        when(productRepository.findLowStockProducts()).thenReturn(expectedProducts);

        // When
        List<Product> result = productService.getLowStockProducts();

        // Then
        assertEquals(expectedProducts.size(), result.size());
        verify(productRepository, times(1)).findLowStockProducts();
    }

    @Test
    void testGetZeroStockProducts() {
        // Given
        Product zeroStockProduct = new Product();
        zeroStockProduct.setCurrentStock(0);
        List<Product> expectedProducts = Arrays.asList(zeroStockProduct);
        when(productRepository.findZeroStockProducts()).thenReturn(expectedProducts);

        // When
        List<Product> result = productService.getZeroStockProducts();

        // Then
        assertEquals(expectedProducts.size(), result.size());
        verify(productRepository, times(1)).findZeroStockProducts();
    }

    @Test
    void testGetStatistics() {
        // Given
        when(productRepository.countTotalProducts()).thenReturn(10L);
        when(productRepository.countLowStockProducts()).thenReturn(2L);
        when(productRepository.getTotalStockQuantity()).thenReturn(1000L);

        // When
        ProductService.ProductStatistics stats = productService.getStatistics();

        // Then
        assertEquals(10L, stats.getTotalProducts());
        assertEquals(2L, stats.getLowStockProducts());
        assertEquals(1000L, stats.getTotalStockQuantity());
        verify(productRepository, times(1)).countTotalProducts();
        verify(productRepository, times(1)).countLowStockProducts();
        verify(productRepository, times(1)).getTotalStockQuantity();
    }
}