package com.warehouse.service;

import com.warehouse.dto.ProductRequest;
import com.warehouse.entity.Product;
import com.warehouse.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;

/**
 * 商品业务逻辑服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProductService {
    
    private final ProductRepository productRepository;
    
    /**
     * 创建新商品
     * @param request 商品请求信息
     * @return 创建的商品
     */
    public Product createProduct(ProductRequest request) {
        log.info("创建商品: {}", request.getProductCode());
        
        if (productRepository.existsByProductCode(request.getProductCode())) {
            throw new IllegalArgumentException("商品编码已存在: " + request.getProductCode());
        }
        
        Product product = new Product();
        product.setProductCode(request.getProductCode());
        product.setProductName(request.getProductName());
        product.setDescription(request.getDescription());
        product.setCurrentStock(request.getCurrentStock());
        product.setSafeStock(request.getSafeStock());
        
        Product savedProduct = productRepository.save(product);
        log.info("商品创建成功: ID={}, 编码={}", savedProduct.getId(), savedProduct.getProductCode());
        
        return savedProduct;
    }
    
    /**
     * 更新商品信息
     * @param id 商品ID
     * @param request 更新请求
     * @return 更新后的商品
     */
    public Product updateProduct(Long id, ProductRequest request) {
        log.info("更新商品: ID={}", id);
        
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("商品不存在: " + id));
        
        // 检查商品编码是否被其他商品使用
        if (!product.getProductCode().equals(request.getProductCode()) && 
            productRepository.existsByProductCode(request.getProductCode())) {
            throw new IllegalArgumentException("商品编码已存在: " + request.getProductCode());
        }
        
        product.setProductCode(request.getProductCode());
        product.setProductName(request.getProductName());
        product.setDescription(request.getDescription());
        product.setCurrentStock(request.getCurrentStock());
        product.setSafeStock(request.getSafeStock());
        
        Product updatedProduct = productRepository.save(product);
        log.info("商品更新成功: ID={}, 编码={}", updatedProduct.getId(), updatedProduct.getProductCode());
        
        return updatedProduct;
    }
    
    /**
     * 根据ID查找商品
     * @param id 商品ID
     * @return 商品信息
     */
    @Transactional(readOnly = true)
    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }
    
    /**
     * 根据商品编码查找商品
     * @param productCode 商品编码
     * @return 商品信息
     */
    @Transactional(readOnly = true)
    public Optional<Product> findByProductCode(String productCode) {
        return productRepository.findByProductCode(productCode);
    }
    
    /**
     * 获取所有商品
     * @return 商品列表
     */
    @Transactional(readOnly = true)
    public List<Product> findAllProducts() {
        return productRepository.findAll();
    }
    
    /**
     * 根据关键字搜索商品
     * @param keyword 搜索关键字
     * @return 商品列表
     */
    @Transactional(readOnly = true)
    public List<Product> searchProducts(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return productRepository.findAll();
        }
        return productRepository.findByKeyword(keyword);
    }
    
    /**
     * 获取库存预警商品
     * @return 预警商品列表
     */
    @Transactional(readOnly = true)
    public List<Product> getLowStockProducts() {
        return productRepository.findLowStockProducts();
    }
    
    /**
     * 获取零库存商品
     * @return 零库存商品列表
     */
    @Transactional(readOnly = true)
    public List<Product> getZeroStockProducts() {
        return productRepository.findZeroStockProducts();
    }
    
    /**
     * 更新商品库存
     * @param productId 商品ID
     * @param quantity 变更数量（正数为增加，负数为减少）
     * @return 更新后的商品
     */
    public Product updateStock(Long productId, int quantity) {
        log.info("更新商品库存: ID={}, 变更数量={}", productId, quantity);
        
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("商品不存在: " + productId));
        
        // 检查是否会导致负库存
        if (product.getCurrentStock() + quantity < 0) {
            throw new IllegalStateException("库存不足，无法完成操作");
        }
        
        int newStock = product.updateStock(quantity);
        
        Product updatedProduct = productRepository.save(product);
        log.info("商品库存更新成功: ID={}, 新库存={}", productId, newStock);
        
        return updatedProduct;
    }
    
    /**
     * 删除商品
     * @param id 商品ID
     */
    public void deleteProduct(Long id) {
        log.info("删除商品: ID={}", id);
        
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("商品不存在: " + id));
        
        // 检查是否有库存
        if (product.getCurrentStock() > 0) {
            throw new IllegalStateException("商品仍有库存，无法删除");
        }
        
        productRepository.deleteById(id);
        log.info("商品删除成功: ID={}", id);
    }
    
    /**
     * 获取商品统计信息
     * @return 统计信息
     */
    @Transactional(readOnly = true)
    public ProductStatistics getStatistics() {
        long totalProducts = productRepository.countTotalProducts();
        long lowStockProducts = productRepository.countLowStockProducts();
        Long totalStock = productRepository.getTotalStockQuantity();
        
        return new ProductStatistics(
                totalProducts,
                lowStockProducts,
                totalStock != null ? totalStock : 0L
        );
    }
    
    /**
     * 商品统计信息内部类
     */
    public static class ProductStatistics {
        private final long totalProducts;
        private final long lowStockProducts;
        private final long totalStockQuantity;
        
        public ProductStatistics(long totalProducts, long lowStockProducts, long totalStockQuantity) {
            this.totalProducts = totalProducts;
            this.lowStockProducts = lowStockProducts;
            this.totalStockQuantity = totalStockQuantity;
        }
        
        public long getTotalProducts() { return totalProducts; }
        public long getLowStockProducts() { return lowStockProducts; }
        public long getTotalStockQuantity() { return totalStockQuantity; }
    }
}