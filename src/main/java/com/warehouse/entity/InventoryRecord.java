package com.warehouse.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;

/**
 * 出入库记录实体类
 * 对应数据库中的inventory_records表
 */
@Entity
@Table(name = "inventory_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryRecord {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Product product;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "operation_type", nullable = false)
    private OperationType operationType;
    
    @Column(nullable = false)
    private Integer quantity;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "operator_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password"})
    private User operator;
    
    @Column(name = "operation_time")
    private LocalDateTime operationTime;
    
    @Column(columnDefinition = "TEXT")
    private String notes;
    
    @PrePersist
    protected void onCreate() {
        if (operationTime == null) {
            operationTime = LocalDateTime.now();
        }
    }
    
    /**
     * 操作类型枚举
     */
    public enum OperationType {
        IN("入库", 1),
        OUT("出库", -1);
        
        private final String description;
        private final int multiplier;
        
        OperationType(String description, int multiplier) {
            this.description = description;
            this.multiplier = multiplier;
        }
        
        public String getDescription() {
            return description;
        }
        
        /**
         * 获取库存变更乘数
         * @return 入库返回1，出库返回-1
         */
        public int getMultiplier() {
            return multiplier;
        }
    }
    
    /**
     * 获取实际库存变更数量
     * @return 考虑操作类型的实际变更数量
     */
    public int getActualQuantityChange() {
        return quantity * operationType.getMultiplier();
    }
    
    /**
     * 创建入库记录
     */
    public static InventoryRecord createInRecord(Product product, Integer quantity, User operator, String notes) {
        InventoryRecord record = new InventoryRecord();
        record.setProduct(product);
        record.setOperationType(OperationType.IN);
        record.setQuantity(quantity);
        record.setOperator(operator);
        record.setNotes(notes);
        return record;
    }
    
    /**
     * 创建出库记录
     */
    public static InventoryRecord createOutRecord(Product product, Integer quantity, User operator, String notes) {
        InventoryRecord record = new InventoryRecord();
        record.setProduct(product);
        record.setOperationType(OperationType.OUT);
        record.setQuantity(quantity);
        record.setOperator(operator);
        record.setNotes(notes);
        return record;
    }
}