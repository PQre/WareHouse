package com.warehouse.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * 商品请求DTO
 */
@Data
public class ProductRequest {
    
    @NotBlank(message = "商品编码不能为空")
    @Size(max = 20, message = "商品编码长度不能超过20个字符")
    private String productCode;
    
    @NotBlank(message = "商品名称不能为空")
    @Size(max = 100, message = "商品名称长度不能超过100个字符")
    private String productName;
    
    @Size(max = 500, message = "商品描述长度不能超过500个字符")
    private String description;
    
    @NotNull(message = "当前库存不能为空")
    @Min(value = 0, message = "当前库存不能为负数")
    private Integer currentStock;
    
    @NotNull(message = "安全库存不能为空")
    @Min(value = 0, message = "安全库存不能为负数")
    private Integer safeStock;
}