package com.warehouse.repository;

import com.warehouse.entity.InventoryRecord;
import com.warehouse.entity.InventoryRecord.OperationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 出入库记录数据访问接口
 */
@Repository
public interface InventoryRecordRepository extends JpaRepository<InventoryRecord, Long> {
    
    /**
     * 根据商品ID查询库存记录
     * @param productId 商品ID
     * @return 库存记录列表
     */
    @Query("SELECT ir FROM InventoryRecord ir JOIN FETCH ir.product JOIN FETCH ir.operator WHERE ir.product.id = :productId ORDER BY ir.operationTime DESC")
    List<InventoryRecord> findByProductId(@Param("productId") Long productId);
    
    /**
     * 根据商品ID分页查询库存记录
     * @param productId 商品ID
     * @param pageable 分页参数
     * @return 库存记录分页
     */
    @Query("SELECT ir FROM InventoryRecord ir JOIN FETCH ir.product JOIN FETCH ir.operator WHERE ir.product.id = :productId ORDER BY ir.operationTime DESC")
    Page<InventoryRecord> findByProductId(@Param("productId") Long productId, Pageable pageable);
    
    /**
     * 根据操作类型查找记录
     * @param operationType 操作类型
     * @return 记录列表
     */
    @Query("SELECT ir FROM InventoryRecord ir JOIN FETCH ir.product JOIN FETCH ir.operator WHERE ir.operationType = :operationType ORDER BY ir.operationTime DESC")
    List<InventoryRecord> findByOperationType(@Param("operationType") OperationType operationType);
    
    /**
     * 根据操作类型分页查找记录
     * @param operationType 操作类型
     * @param pageable 分页参数
     * @return 记录分页
     */
    @Query("SELECT ir FROM InventoryRecord ir JOIN FETCH ir.product JOIN FETCH ir.operator WHERE ir.operationType = :operationType ORDER BY ir.operationTime DESC")
    Page<InventoryRecord> findByOperationType(@Param("operationType") OperationType operationType, Pageable pageable);
    
    /**
     * 根据商品ID和操作类型查找记录
     * @param productId 商品ID
     * @param operationType 操作类型
     * @return 记录列表
     */
    @Query("SELECT ir FROM InventoryRecord ir JOIN FETCH ir.product JOIN FETCH ir.operator WHERE ir.product.id = :productId AND ir.operationType = :operationType ORDER BY ir.operationTime DESC")
    List<InventoryRecord> findByProductIdAndOperationType(@Param("productId") Long productId, @Param("operationType") OperationType operationType);
    
    /**
     * 根据操作员ID查询库存记录
     * @param operatorId 操作员ID
     * @return 库存记录列表
     */
    @Query("SELECT ir FROM InventoryRecord ir JOIN FETCH ir.product JOIN FETCH ir.operator WHERE ir.operator.id = :operatorId ORDER BY ir.operationTime DESC")
    List<InventoryRecord> findByOperatorId(@Param("operatorId") Long operatorId);
    
    /**
     * 根据操作员ID分页查询库存记录
     * @param operatorId 操作员ID
     * @param pageable 分页参数
     * @return 库存记录分页
     */
    @Query("SELECT ir FROM InventoryRecord ir JOIN FETCH ir.product JOIN FETCH ir.operator WHERE ir.operator.id = :operatorId ORDER BY ir.operationTime DESC")
    Page<InventoryRecord> findByOperatorId(@Param("operatorId") Long operatorId, Pageable pageable);
    
    /**
     * 查找指定时间范围内的记录
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 记录列表
     */
    @Query("SELECT ir FROM InventoryRecord ir JOIN FETCH ir.product JOIN FETCH ir.operator WHERE ir.operationTime BETWEEN :startTime AND :endTime ORDER BY ir.operationTime DESC")
    List<InventoryRecord> findByOperationTimeBetween(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    /**
     * 分页查找指定时间范围内的记录
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param pageable 分页参数
     * @return 记录分页
     */
    @Query("SELECT ir FROM InventoryRecord ir JOIN FETCH ir.product JOIN FETCH ir.operator WHERE ir.operationTime BETWEEN :startTime AND :endTime ORDER BY ir.operationTime DESC")
    Page<InventoryRecord> findByOperationTimeBetween(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime, Pageable pageable);
    
    /**
     * 获取所有记录（带关联查询）
     * @return 记录列表
     */
    @Query("SELECT ir FROM InventoryRecord ir JOIN FETCH ir.product JOIN FETCH ir.operator ORDER BY ir.operationTime DESC")
    List<InventoryRecord> findAllWithDetails();
    
    /**
     * 统计指定商品的入库总量
     * @param productId 商品ID
     * @return 入库总量
     */
    @Query("SELECT COALESCE(SUM(ir.quantity), 0) FROM InventoryRecord ir WHERE ir.product.id = :productId AND ir.operationType = 'IN'")
    Long getTotalInQuantityByProductId(@Param("productId") Long productId);
    
    /**
     * 统计指定商品的出库总量
     * @param productId 商品ID
     * @return 出库总量
     */
    @Query("SELECT COALESCE(SUM(ir.quantity), 0) FROM InventoryRecord ir WHERE ir.product.id = :productId AND ir.operationType = 'OUT'")
    Long getTotalOutQuantityByProductId(@Param("productId") Long productId);
    
    /**
     * 统计今日记录数量
     * @param startOfDay 今日开始时间
     * @param endOfDay 今日结束时间
     * @return 记录数量
     */
    @Query("SELECT COUNT(ir) FROM InventoryRecord ir WHERE ir.operationTime BETWEEN :startOfDay AND :endOfDay")
    long countTodayRecords(@Param("startOfDay") LocalDateTime startOfDay, @Param("endOfDay") LocalDateTime endOfDay);
    
    /**
     * 根据操作员ID统计出库总量
     * @param operatorId 操作员ID
     * @return 出库总量
     */
    @Query("SELECT COALESCE(SUM(ir.quantity), 0) FROM InventoryRecord ir WHERE ir.operator.id = :operatorId AND ir.operationType = 'OUT'")
    Long getTotalOutQuantityByOperatorId(@Param("operatorId") Long operatorId);
    
    /**
     * 统计总出库量
     * @return 总出库量
     */
    @Query("SELECT COALESCE(SUM(ir.quantity), 0) FROM InventoryRecord ir WHERE ir.operationType = 'OUT'")
    Long getTotalOutQuantity();
    
    /**
     * 根据操作员ID统计记录数量
     * @param operatorId 操作员ID
     * @return 记录数量
     */
    @Query("SELECT COUNT(ir) FROM InventoryRecord ir WHERE ir.operator.id = :operatorId")
    long countByOperatorId(@Param("operatorId") Long operatorId);
    
    /**
     * 根据操作员ID统计入库总量
     * @param operatorId 操作员ID
     * @return 入库总量
     */
    @Query("SELECT COALESCE(SUM(ir.quantity), 0) FROM InventoryRecord ir WHERE ir.operator.id = :operatorId AND ir.operationType = 'IN'")
    Long getTotalInQuantityByOperatorId(@Param("operatorId") Long operatorId);
    
    /**
     * 统计总入库量
     * @return 总入库量
     */
    @Query("SELECT COALESCE(SUM(ir.quantity), 0) FROM InventoryRecord ir WHERE ir.operationType = 'IN'")
    Long getTotalInQuantity();
}