package com.warehouse.service;

import com.warehouse.dto.InventoryOperationRequest;
import com.warehouse.entity.InventoryRecord;
import com.warehouse.entity.Product;
import com.warehouse.entity.User;
import com.warehouse.repository.InventoryRecordRepository;
import com.warehouse.repository.ProductRepository;
import com.warehouse.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 库存记录业务逻辑服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class InventoryRecordService {
    
    private final InventoryRecordRepository inventoryRecordRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final ProductService productService;
    
    /**
     * 执行库存操作（入库或出库）
     * @param request 操作请求
     * @param operatorId 操作员ID
     * @return 创建的库存记录
     */
    public InventoryRecord performInventoryOperation(InventoryOperationRequest request, Long operatorId) {
        log.info("执行库存操作: 商品ID={}, 操作类型={}, 数量={}, 操作员ID={}", 
                request.getProductId(), request.getOperationType(), request.getQuantity(), operatorId);
        
        // 验证商品存在
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new IllegalArgumentException("商品不存在: " + request.getProductId()));
        
        // 验证操作员存在
        User operator = userRepository.findById(operatorId)
                .orElseThrow(() -> new IllegalArgumentException("操作员不存在: " + operatorId));
        
        // 验证数量
        if (request.getQuantity() <= 0) {
            throw new IllegalArgumentException("操作数量必须大于0");
        }
        
        // 出库时检查库存是否充足
        if (request.getOperationType() == InventoryRecord.OperationType.OUT && 
            product.getCurrentStock() < request.getQuantity()) {
            throw new IllegalStateException("库存不足，当前库存: " + product.getCurrentStock() + 
                    ", 需要出库: " + request.getQuantity());
        }
        
        // 更新商品库存
        int stockChange = request.getOperationType() == InventoryRecord.OperationType.IN ? 
                request.getQuantity() : -request.getQuantity();
        productService.updateStock(request.getProductId(), stockChange);
        
        // 创建库存记录
        InventoryRecord record = new InventoryRecord();
        record.setProduct(product);
        record.setOperationType(request.getOperationType());
        record.setQuantity(request.getQuantity());
        record.setNotes(request.getNotes());
        record.setOperator(operator);
        record.setOperationTime(LocalDateTime.now());
        
        InventoryRecord savedRecord = inventoryRecordRepository.save(record);
        log.info("库存操作完成: 记录ID={}, 商品={}, 操作={}, 数量={}", 
                savedRecord.getId(), product.getProductName(), 
                request.getOperationType(), request.getQuantity());
        
        return savedRecord;
    }
    
    /**
     * 根据ID查找库存记录
     * @param id 记录ID
     * @return 库存记录
     */
    @Transactional(readOnly = true)
    public Optional<InventoryRecord> findById(Long id) {
        return inventoryRecordRepository.findById(id);
    }
    
    /**
     * 获取所有库存记录（分页）
     * @param pageable 分页参数
     * @return 库存记录分页
     */
    @Transactional(readOnly = true)
    public Page<InventoryRecord> findAllRecords(Pageable pageable) {
        return inventoryRecordRepository.findAll(pageable);
    }
    
    /**
     * 根据商品ID查找库存记录
     * @param productId 商品ID
     * @param pageable 分页参数
     * @return 库存记录分页
     */
    @Transactional(readOnly = true)
    public Page<InventoryRecord> findByProductId(Long productId, Pageable pageable) {
        return inventoryRecordRepository.findByProductId(productId, pageable);
    }
    
    /**
     * 根据操作类型查找库存记录
     * @param operationType 操作类型
     * @param pageable 分页参数
     * @return 库存记录分页
     */
    @Transactional(readOnly = true)
    public Page<InventoryRecord> findByOperationType(InventoryRecord.OperationType operationType, Pageable pageable) {
        return inventoryRecordRepository.findByOperationType(operationType, pageable);
    }
    
    /**
     * 根据操作员ID查找库存记录
     * @param operatorId 操作员ID
     * @param pageable 分页参数
     * @return 库存记录分页
     */
    @Transactional(readOnly = true)
    public Page<InventoryRecord> findByOperatorId(Long operatorId, Pageable pageable) {
        return inventoryRecordRepository.findByOperatorId(operatorId, pageable);
    }
    
    /**
     * 根据时间范围查找库存记录
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param pageable 分页参数
     * @return 库存记录分页
     */
    @Transactional(readOnly = true)
    public Page<InventoryRecord> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable) {
        return inventoryRecordRepository.findByOperationTimeBetween(startTime, endTime, pageable);
    }
    
    /**
     * 获取今日库存记录
     * @param pageable 分页参数
     * @return 库存记录分页
     */
    @Transactional(readOnly = true)
    public Page<InventoryRecord> getTodayRecords(Pageable pageable) {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();
        return findByTimeRange(startOfDay, endOfDay, pageable);
    }
    
    /**
     * 统计商品的入库总量
     * @param productId 商品ID
     * @return 入库总量
     */
    @Transactional(readOnly = true)
    public Long getTotalInQuantity(Long productId) {
        Long total = inventoryRecordRepository.getTotalInQuantityByProductId(productId);
        return total != null ? total : 0L;
    }
    
    /**
     * 统计商品的出库总量
     * @param productId 商品ID
     * @return 出库总量
     */
    @Transactional(readOnly = true)
    public Long getTotalOutQuantity(Long productId) {
        Long total = inventoryRecordRepository.getTotalOutQuantityByProductId(productId);
        return total != null ? total : 0L;
    }
    
    /**
     * 获取今日记录数
     * @return 今日记录数
     */
    @Transactional(readOnly = true)
    public long getTodayRecordCount() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(23, 59, 59);
        return inventoryRecordRepository.countTodayRecords(startOfDay, endOfDay);
    }
    
    /**
     * 获取库存操作统计信息
     * @return 统计信息
     */
    @Transactional(readOnly = true)
    public InventoryStatistics getStatistics() {
        long totalRecords = inventoryRecordRepository.count();
        long todayRecords = getTodayRecordCount();
        Long totalInQuantity = inventoryRecordRepository.getTotalInQuantity();
        Long totalOutQuantity = inventoryRecordRepository.getTotalOutQuantity();
        
        return new InventoryStatistics(
                totalRecords,
                todayRecords,
                totalInQuantity != null ? totalInQuantity : 0L,
                totalOutQuantity != null ? totalOutQuantity : 0L
        );
    }
    
    /**
     * 获取操作员的操作统计
     * @param operatorId 操作员ID
     * @return 操作统计
     */
    @Transactional(readOnly = true)
    public OperatorStatistics getOperatorStatistics(Long operatorId) {
        long totalOperations = inventoryRecordRepository.countByOperatorId(operatorId);
        Long totalInQuantity = inventoryRecordRepository.getTotalInQuantityByOperatorId(operatorId);
        Long totalOutQuantity = inventoryRecordRepository.getTotalOutQuantityByOperatorId(operatorId);
        
        return new OperatorStatistics(
                totalOperations,
                totalInQuantity != null ? totalInQuantity : 0L,
                totalOutQuantity != null ? totalOutQuantity : 0L
        );
    }
    
    /**
     * 库存统计信息内部类
     */
    public static class InventoryStatistics {
        private final long totalRecords;
        private final long todayRecords;
        private final long totalInQuantity;
        private final long totalOutQuantity;
        
        public InventoryStatistics(long totalRecords, long todayRecords, 
                                 long totalInQuantity, long totalOutQuantity) {
            this.totalRecords = totalRecords;
            this.todayRecords = todayRecords;
            this.totalInQuantity = totalInQuantity;
            this.totalOutQuantity = totalOutQuantity;
        }
        
        public long getTotalRecords() { return totalRecords; }
        public long getTodayRecords() { return todayRecords; }
        public long getTotalInQuantity() { return totalInQuantity; }
        public long getTotalOutQuantity() { return totalOutQuantity; }
    }
    
    /**
     * 操作员统计信息内部类
     */
    public static class OperatorStatistics {
        private final long totalOperations;
        private final long totalInQuantity;
        private final long totalOutQuantity;
        
        public OperatorStatistics(long totalOperations, long totalInQuantity, long totalOutQuantity) {
            this.totalOperations = totalOperations;
            this.totalInQuantity = totalInQuantity;
            this.totalOutQuantity = totalOutQuantity;
        }
        
        public long getTotalOperations() { return totalOperations; }
        public long getTotalInQuantity() { return totalInQuantity; }
        public long getTotalOutQuantity() { return totalOutQuantity; }
    }
}