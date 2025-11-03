package com.warehouse.controller;

import com.warehouse.dto.ApiResponse;
import com.warehouse.dto.InventoryOperationRequest;
import com.warehouse.entity.InventoryRecord;
import com.warehouse.entity.User;
import com.warehouse.service.InventoryRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;

/**
 * 库存管理控制器
 */
@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Slf4j
@Validated
public class InventoryController {
    
    private final InventoryRecordService inventoryRecordService;
    
    /**
     * 执行库存操作（入库或出库）
     * @param request 操作请求
     * @param authentication 认证信息
     * @return 操作记录
     */
    @PostMapping("/operation")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('OPERATOR')")
    public ResponseEntity<ApiResponse<InventoryRecord>> performOperation(
            @Valid @RequestBody InventoryOperationRequest request,
            Authentication authentication) {
        try {
            // 从认证信息中获取操作员ID
            User operator = (User) authentication.getPrincipal();
            Long operatorId = operator.getId();
            
            InventoryRecord record = inventoryRecordService.performInventoryOperation(request, operatorId);
            return ResponseEntity.ok(ApiResponse.success("库存操作成功", record));
        } catch (Exception e) {
            log.error("库存操作失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * 获取所有库存记录（分页）
     * @param page 页码
     * @param size 每页大小
     * @param sort 排序字段
     * @return 库存记录分页
     */
    @GetMapping("/records")
    public ResponseEntity<ApiResponse<Page<InventoryRecord>>> getAllRecords(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "operationTime") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        try {
            Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? 
                    Sort.Direction.DESC : Sort.Direction.ASC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
            
            Page<InventoryRecord> records = inventoryRecordService.findAllRecords(pageable);
            return ResponseEntity.ok(ApiResponse.success("获取库存记录成功", records));
        } catch (Exception e) {
            log.error("获取库存记录失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * 根据ID获取库存记录
     * @param id 记录ID
     * @return 库存记录
     */
    @GetMapping("/records/{id}")
    public ResponseEntity<ApiResponse<InventoryRecord>> getRecordById(@PathVariable Long id) {
        try {
            InventoryRecord record = inventoryRecordService.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("库存记录不存在"));
            return ResponseEntity.ok(ApiResponse.success("获取库存记录成功", record));
        } catch (Exception e) {
            log.error("获取库存记录失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * 根据商品ID获取库存记录
     * @param productId 商品ID
     * @param page 页码
     * @param size 每页大小
     * @return 库存记录分页
     */
    @GetMapping("/records/product/{productId}")
    public ResponseEntity<ApiResponse<Page<InventoryRecord>>> getRecordsByProductId(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size, 
                    Sort.by(Sort.Direction.DESC, "operationTime"));
            
            Page<InventoryRecord> records = inventoryRecordService.findByProductId(productId, pageable);
            return ResponseEntity.ok(ApiResponse.success("获取商品库存记录成功", records));
        } catch (Exception e) {
            log.error("获取商品库存记录失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * 根据操作类型获取库存记录
     * @param operationType 操作类型
     * @param page 页码
     * @param size 每页大小
     * @return 库存记录分页
     */
    @GetMapping("/records/type/{operationType}")
    public ResponseEntity<ApiResponse<Page<InventoryRecord>>> getRecordsByOperationType(
            @PathVariable String operationType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            InventoryRecord.OperationType type = InventoryRecord.OperationType.valueOf(operationType.toUpperCase());
            Pageable pageable = PageRequest.of(page, size, 
                    Sort.by(Sort.Direction.DESC, "operationTime"));
            
            Page<InventoryRecord> records = inventoryRecordService.findByOperationType(type, pageable);
            return ResponseEntity.ok(ApiResponse.success("获取操作类型记录成功", records));
        } catch (Exception e) {
            log.error("获取操作类型记录失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * 根据操作员ID获取库存记录
     * @param operatorId 操作员ID
     * @param page 页码
     * @param size 每页大小
     * @return 库存记录分页
     */
    @GetMapping("/records/operator/{operatorId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or #operatorId == authentication.principal.id")
    public ResponseEntity<ApiResponse<Page<InventoryRecord>>> getRecordsByOperatorId(
            @PathVariable Long operatorId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size, 
                    Sort.by(Sort.Direction.DESC, "operationTime"));
            
            Page<InventoryRecord> records = inventoryRecordService.findByOperatorId(operatorId, pageable);
            return ResponseEntity.ok(ApiResponse.success("获取操作员记录成功", records));
        } catch (Exception e) {
            log.error("获取操作员记录失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * 根据时间范围获取库存记录
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param page 页码
     * @param size 每页大小
     * @return 库存记录分页
     */
    @GetMapping("/records/time-range")
    public ResponseEntity<ApiResponse<Page<InventoryRecord>>> getRecordsByTimeRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size, 
                    Sort.by(Sort.Direction.DESC, "operationTime"));
            
            Page<InventoryRecord> records = inventoryRecordService.findByTimeRange(startTime, endTime, pageable);
            return ResponseEntity.ok(ApiResponse.success("获取时间范围记录成功", records));
        } catch (Exception e) {
            log.error("获取时间范围记录失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * 获取今日库存记录
     * @param page 页码
     * @param size 每页大小
     * @return 库存记录分页
     */
    @GetMapping("/records/today")
    public ResponseEntity<ApiResponse<Page<InventoryRecord>>> getTodayRecords(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size, 
                    Sort.by(Sort.Direction.DESC, "operationTime"));
            
            Page<InventoryRecord> records = inventoryRecordService.getTodayRecords(pageable);
            return ResponseEntity.ok(ApiResponse.success("获取今日记录成功", records));
        } catch (Exception e) {
            log.error("获取今日记录失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * 获取商品入库总量
     * @param productId 商品ID
     * @return 入库总量
     */
    @GetMapping("/statistics/in/{productId}")
    public ResponseEntity<ApiResponse<Long>> getTotalInQuantity(@PathVariable Long productId) {
        try {
            Long totalIn = inventoryRecordService.getTotalInQuantity(productId);
            return ResponseEntity.ok(ApiResponse.success("获取入库总量成功", totalIn));
        } catch (Exception e) {
            log.error("获取入库总量失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * 获取商品出库总量
     * @param productId 商品ID
     * @return 出库总量
     */
    @GetMapping("/statistics/out/{productId}")
    public ResponseEntity<ApiResponse<Long>> getTotalOutQuantity(@PathVariable Long productId) {
        try {
            Long totalOut = inventoryRecordService.getTotalOutQuantity(productId);
            return ResponseEntity.ok(ApiResponse.success("获取出库总量成功", totalOut));
        } catch (Exception e) {
            log.error("获取出库总量失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * 获取库存操作统计信息
     * @return 统计信息
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<InventoryRecordService.InventoryStatistics>> getInventoryStatistics() {
        try {
            InventoryRecordService.InventoryStatistics statistics = inventoryRecordService.getStatistics();
            return ResponseEntity.ok(ApiResponse.success("获取库存统计成功", statistics));
        } catch (Exception e) {
            log.error("获取库存统计失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * 获取操作员统计信息
     * @param operatorId 操作员ID
     * @return 操作员统计
     */
    @GetMapping("/statistics/operator/{operatorId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or #operatorId == authentication.principal.id")
    public ResponseEntity<ApiResponse<InventoryRecordService.OperatorStatistics>> getOperatorStatistics(
            @PathVariable Long operatorId) {
        try {
            InventoryRecordService.OperatorStatistics statistics = 
                    inventoryRecordService.getOperatorStatistics(operatorId);
            return ResponseEntity.ok(ApiResponse.success("获取操作员统计成功", statistics));
        } catch (Exception e) {
            log.error("获取操作员统计失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}