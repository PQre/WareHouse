package com.warehouse.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * 商品实体类
 * 对应数据库中的products表
 */
@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "product_code", unique = true, nullable = false, length = 20)
    private String productCode;
    
    @Column(name = "product_name", nullable = false, length = 100)
    private String productName;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "current_stock", nullable = false)
    private Integer currentStock = 0;
    
    @Column(name = "safe_stock", nullable = false)
    private Integer safeStock = 0;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    /**
     * 检查是否需要库存预警
     * @return true如果当前库存低于安全库存
     */
    public boolean isLowStock() {
        return currentStock < safeStock;
    }
    
    /**
     * 获取库存缺口
     * @return 安全库存与当前库存的差值
     */
    public int getStockGap() {
        return Math.max(0, safeStock - currentStock);
    }
    
    /**
     * 更新库存
     * @param quantity 变更数量（正数为入库，负数为出库）
     * @return 更新后的库存数量
     */
    public int updateStock(int quantity) {
        this.currentStock = Math.max(0, this.currentStock + quantity);
        return this.currentStock;
    }
}