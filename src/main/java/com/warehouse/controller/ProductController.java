package com.warehouse.controller;

import com.warehouse.dto.ApiResponse;
import com.warehouse.dto.ProductRequest;
import com.warehouse.entity.Product;
import com.warehouse.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * 商品管理控制器
 */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Slf4j
@Validated
public class ProductController {
    
    private final ProductService productService;
    
    /**
     * 获取所有商品
     * @return 商品列表
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<Product>>> getAllProducts() {
        try {
            List<Product> products = productService.findAllProducts();
            return ResponseEntity.ok(ApiResponse.success("获取商品列表成功", products));
        } catch (Exception e) {
            log.error("获取商品列表失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * 根据ID获取商品
     * @param id 商品ID
     * @return 商品信息
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Product>> getProductById(@PathVariable Long id) {
        try {
            Product product = productService.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("商品不存在"));
            return ResponseEntity.ok(ApiResponse.success("获取商品信息成功", product));
        } catch (Exception e) {
            log.error("获取商品信息失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * 根据商品编码获取商品
     * @param productCode 商品编码
     * @return 商品信息
     */
    @GetMapping("/code/{productCode}")
    public ResponseEntity<ApiResponse<Product>> getProductByCode(@PathVariable String productCode) {
        try {
            Product product = productService.findByProductCode(productCode)
                    .orElseThrow(() -> new IllegalArgumentException("商品不存在"));
            return ResponseEntity.ok(ApiResponse.success("获取商品信息成功", product));
        } catch (Exception e) {
            log.error("获取商品信息失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * 搜索商品
     * @param keyword 搜索关键字
     * @return 商品列表
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Product>>> searchProducts(@RequestParam String keyword) {
        try {
            List<Product> products = productService.searchProducts(keyword);
            return ResponseEntity.ok(ApiResponse.success("搜索商品成功", products));
        } catch (Exception e) {
            log.error("搜索商品失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * 获取库存预警商品
     * @return 预警商品列表
     */
    @GetMapping("/low-stock")
    public ResponseEntity<ApiResponse<List<Product>>> getLowStockProducts() {
        try {
            List<Product> products = productService.getLowStockProducts();
            return ResponseEntity.ok(ApiResponse.success("获取预警商品成功", products));
        } catch (Exception e) {
            log.error("获取预警商品失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * 获取零库存商品
     * @return 零库存商品列表
     */
    @GetMapping("/zero-stock")
    public ResponseEntity<ApiResponse<List<Product>>> getZeroStockProducts() {
        try {
            List<Product> products = productService.getZeroStockProducts();
            return ResponseEntity.ok(ApiResponse.success("获取零库存商品成功", products));
        } catch (Exception e) {
            log.error("获取零库存商品失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * 创建新商品
     * @param request 商品请求
     * @return 创建的商品
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<Product>> createProduct(@Valid @RequestBody ProductRequest request) {
        try {
            Product product = productService.createProduct(request);
            return ResponseEntity.ok(ApiResponse.success("商品创建成功", product));
        } catch (Exception e) {
            log.error("创建商品失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * 更新商品信息
     * @param id 商品ID
     * @param request 更新请求
     * @return 更新后的商品
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<Product>> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        try {
            Product product = productService.updateProduct(id, request);
            return ResponseEntity.ok(ApiResponse.success("商品信息更新成功", product));
        } catch (Exception e) {
            log.error("更新商品信息失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * 更新商品库存
     * @param id 商品ID
     * @param request 库存更新请求
     * @return 更新后的商品
     */
    @PatchMapping("/{id}/stock")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('OPERATOR')")
    public ResponseEntity<ApiResponse<Product>> updateStock(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStockRequest request) {
        try {
            Product product = productService.updateStock(id, request.getQuantity());
            return ResponseEntity.ok(ApiResponse.success("库存更新成功", product));
        } catch (Exception e) {
            log.error("更新库存失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * 删除商品
     * @param id 商品ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
        try {
            productService.deleteProduct(id);
            return ResponseEntity.ok(ApiResponse.success("商品删除成功", null));
        } catch (Exception e) {
            log.error("删除商品失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * 获取商品统计信息
     * @return 统计信息
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<ProductService.ProductStatistics>> getProductStatistics() {
        try {
            ProductService.ProductStatistics statistics = productService.getStatistics();
            return ResponseEntity.ok(ApiResponse.success("获取商品统计成功", statistics));
        } catch (Exception e) {
            log.error("获取商品统计失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * 库存更新请求DTO
     */
    public static class UpdateStockRequest {
        @NotNull(message = "数量不能为空")
        private Integer quantity;
        
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
    }
}