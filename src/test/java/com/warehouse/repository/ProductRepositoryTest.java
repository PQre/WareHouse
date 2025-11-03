package com.warehouse.repository;

import com.warehouse.entity.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ProductRepository 数据访问层测试
 */
@DataJpaTest
class ProductRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ProductRepository productRepository;

    private Product testProduct1;
    private Product testProduct2;
    private Product lowStockProduct;
    private Product zeroStockProduct;

    @BeforeEach
    void setUp() {
        testProduct1 = new Product();
        testProduct1.setProductCode("P001");
        testProduct1.setProductName("测试商品1");
        testProduct1.setDescription("测试商品1描述");
        testProduct1.setCurrentStock(100);
        testProduct1.setSafeStock(10);
        testProduct1.setCreatedAt(LocalDateTime.now());
        testProduct1.setUpdatedAt(LocalDateTime.now());

        testProduct2 = new Product();
        testProduct2.setProductCode("P002");
        testProduct2.setProductName("测试商品2");
        testProduct2.setDescription("测试商品2描述");
        testProduct2.setCurrentStock(50);
        testProduct2.setSafeStock(25); // 修改为25，使50 > 25，不是低库存
        testProduct2.setCreatedAt(LocalDateTime.now());
        testProduct2.setUpdatedAt(LocalDateTime.now());

        lowStockProduct = new Product();
        lowStockProduct.setProductCode("P003");
        lowStockProduct.setProductName("低库存商品");
        lowStockProduct.setDescription("低库存商品描述");
        lowStockProduct.setCurrentStock(5);
        lowStockProduct.setSafeStock(10);
        lowStockProduct.setCreatedAt(LocalDateTime.now());
        lowStockProduct.setUpdatedAt(LocalDateTime.now());

        zeroStockProduct = new Product();
        zeroStockProduct.setProductCode("P004");
        zeroStockProduct.setProductName("零库存商品");
        zeroStockProduct.setDescription("零库存商品描述");
        zeroStockProduct.setCurrentStock(0);
        zeroStockProduct.setSafeStock(5);
        zeroStockProduct.setCreatedAt(LocalDateTime.now());
        zeroStockProduct.setUpdatedAt(LocalDateTime.now());

        // 保存测试数据
        entityManager.persistAndFlush(testProduct1);
        entityManager.persistAndFlush(testProduct2);
        entityManager.persistAndFlush(lowStockProduct);
        entityManager.persistAndFlush(zeroStockProduct);
    }

    @Test
    void testFindByProductCode_Success() {
        // When
        Optional<Product> result = productRepository.findByProductCode("P001");

        // Then
        assertTrue(result.isPresent());
        assertEquals("测试商品1", result.get().getProductName());
        assertEquals("P001", result.get().getProductCode());
    }

    @Test
    void testFindByProductCode_NotFound() {
        // When
        Optional<Product> result = productRepository.findByProductCode("P999");

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    void testExistsByProductCode_True() {
        // When
        boolean exists = productRepository.existsByProductCode("P001");

        // Then
        assertTrue(exists);
    }

    @Test
    void testExistsByProductCode_False() {
        // When
        boolean exists = productRepository.existsByProductCode("P999");

        // Then
        assertFalse(exists);
    }

    @Test
    void testFindByKeyword() {
        // When
        List<Product> results = productRepository.findByKeyword("测试");

        // Then
        assertEquals(2, results.size());
        assertTrue(results.stream().anyMatch(p -> p.getProductName().equals("测试商品1")));
        assertTrue(results.stream().anyMatch(p -> p.getProductName().equals("测试商品2")));
    }

    @Test
    void testFindByKeyword_CaseInsensitive() {
        // When
        List<Product> results = productRepository.findByKeyword("测试");

        // Then
        assertEquals(2, results.size());
    }

    @Test
    void testFindLowStockProducts() {
        // When
        List<Product> results = productRepository.findLowStockProducts();

        // Then
        assertEquals(2, results.size()); // lowStockProduct 和 zeroStockProduct 都是低库存
        // 验证包含低库存商品和零库存商品
        assertTrue(results.stream().anyMatch(p -> p.getProductName().equals("低库存商品")));
        assertTrue(results.stream().anyMatch(p -> p.getProductName().equals("零库存商品")));
        // 验证所有结果都是低库存
        assertTrue(results.stream().allMatch(p -> p.getCurrentStock() < p.getSafeStock()));
    }

    @Test
    void testFindZeroStockProducts() {
        // When
        List<Product> results = productRepository.findZeroStockProducts();

        // Then
        assertEquals(1, results.size());
        assertEquals("零库存商品", results.get(0).getProductName());
        assertEquals(0, results.get(0).getCurrentStock());
    }

    @Test
    void testCountLowStockProducts() {
        // When
        Long count = productRepository.countLowStockProducts();

        // Then
        assertEquals(2L, count); // lowStockProduct 和 zeroStockProduct 都是低库存
    }



    @Test
    void testSaveAndFindById() {
        // Given
        Product newProduct = new Product();
        newProduct.setProductCode("P005");
        newProduct.setProductName("新商品");
        newProduct.setDescription("新商品描述");
        newProduct.setCurrentStock(30);
        newProduct.setSafeStock(5);
        newProduct.setCreatedAt(LocalDateTime.now());
        newProduct.setUpdatedAt(LocalDateTime.now());

        // When
        Product saved = productRepository.save(newProduct);
        Optional<Product> found = productRepository.findById(saved.getId());

        // Then
        assertTrue(found.isPresent());
        assertEquals("新商品", found.get().getProductName());
        assertEquals("P005", found.get().getProductCode());
        assertEquals(30, found.get().getCurrentStock());
    }

    @Test
    void testUpdateProduct() {
        // Given
        Product product = productRepository.findByProductCode("P001").orElseThrow();
        
        // When
        product.setProductName("更新后的商品名");
        product.setCurrentStock(200);
        product.setUpdatedAt(LocalDateTime.now());
        Product updated = productRepository.save(product);

        // Then
        assertEquals("更新后的商品名", updated.getProductName());
        assertEquals(200, updated.getCurrentStock());
        assertNotNull(updated.getUpdatedAt());
    }

    @Test
    void testDeleteProduct() {
        // Given
        Product product = productRepository.findByProductCode("P001").orElseThrow();
        Long productId = product.getId();

        // When
        productRepository.delete(product);
        Optional<Product> deleted = productRepository.findById(productId);

        // Then
        assertFalse(deleted.isPresent());
    }

    @Test
    void testFindAll() {
        // When
        List<Product> allProducts = productRepository.findAll();

        // Then
        assertEquals(4, allProducts.size());
    }

    @Test
    void testCount() {
        // When
        long count = productRepository.count();

        // Then
        assertEquals(4L, count);
    }

    @Test
    void testProductCodeUniqueness() {
        // Given
        Product duplicateCodeProduct = new Product();
        duplicateCodeProduct.setProductCode("P001"); // 重复的产品代码
        duplicateCodeProduct.setProductName("重复代码商品");
        duplicateCodeProduct.setDescription("重复代码商品描述");
        duplicateCodeProduct.setCurrentStock(10);
        duplicateCodeProduct.setSafeStock(5);
        duplicateCodeProduct.setCreatedAt(LocalDateTime.now());
        duplicateCodeProduct.setUpdatedAt(LocalDateTime.now());

        // When & Then
        assertThrows(Exception.class, () -> {
            entityManager.persistAndFlush(duplicateCodeProduct);
        });
    }

    @Test
    void testFindByKeyword_EmptyResult() {
        // When
        List<Product> results = productRepository.findByKeyword("不存在的商品");

        // Then
        assertTrue(results.isEmpty());
    }

    @Test
    void testStockLevels() {
        // When
        List<Product> allProducts = productRepository.findAll();

        // Then
        // 验证不同库存水平的商品
        long normalStock = allProducts.stream()
                .filter(p -> p.getCurrentStock() >= p.getSafeStock() && p.getCurrentStock() > 0)
                .count();
        long lowStock = allProducts.stream()
                .filter(p -> p.getCurrentStock() < p.getSafeStock() && p.getCurrentStock() > 0)
                .count();
        long zeroStock = allProducts.stream()
                .filter(p -> p.getCurrentStock() == 0)
                .count();

        assertEquals(2L, normalStock); // testProduct1, testProduct2
        assertEquals(1L, lowStock);    // lowStockProduct
        assertEquals(1L, zeroStock);   // zeroStockProduct
    }
}