package com.warehouse.repository;

import com.warehouse.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

/**
 * 商品数据访问接口
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    /**
     * 根据商品编码查找商品
     * @param productCode 商品编码
     * @return 商品信息
     */
    Optional<Product> findByProductCode(String productCode);
    
    /**
     * 检查商品编码是否存在
     * @param productCode 商品编码
     * @return 是否存在
     */
    boolean existsByProductCode(String productCode);
    
    /**
     * 根据商品名称或编码模糊查询
     * @param keyword 关键字
     * @return 商品列表
     */
    @Query("SELECT p FROM Product p WHERE p.productName LIKE %:keyword% OR p.productCode LIKE %:keyword% ORDER BY p.id DESC")
    List<Product> findByKeyword(@Param("keyword") String keyword);
    
    /**
     * 查找库存预警商品（当前库存低于安全库存）
     * @return 预警商品列表
     */
    @Query("SELECT p FROM Product p WHERE p.currentStock < p.safeStock ORDER BY (p.safeStock - p.currentStock) DESC")
    List<Product> findLowStockProducts();
    
    /**
     * 查找零库存商品
     * @return 零库存商品列表
     */
    @Query("SELECT p FROM Product p WHERE p.currentStock = 0")
    List<Product> findZeroStockProducts();
    
    /**
     * 统计商品总数
     * @return 商品总数
     */
    @Query("SELECT COUNT(p) FROM Product p")
    long countTotalProducts();
    
    /**
     * 统计预警商品数量
     * @return 预警商品数量
     */
    @Query("SELECT COUNT(p) FROM Product p WHERE p.currentStock < p.safeStock")
    long countLowStockProducts();
    
    /**
     * 计算总库存价值（假设每个商品价值为1）
     * @return 总库存数量
     */
    @Query("SELECT SUM(p.currentStock) FROM Product p")
    Long getTotalStockQuantity();
}