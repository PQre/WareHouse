package com.warehouse.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import com.warehouse.entity.InventoryRecord.OperationType;

/**
 * 库存操作请求DTO
 */
@Data
public class InventoryOperationRequest {
    
    @NotNull(message = "商品ID不能为空")
    private Long productId;
    
    @NotNull(message = "操作类型不能为空")
    private OperationType operationType;
    
    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量必须大于0")
    private Integer quantity;
    
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String notes;
}