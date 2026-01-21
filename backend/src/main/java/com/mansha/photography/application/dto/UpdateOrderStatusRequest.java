package com.mansha.photography.application.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;

/**
 * 更新订单状态请求DTO - L2协调层原子API文档
 * 
 * @author Kiro
 * @since 2025-01-03
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class UpdateOrderStatusRequest {

    /**
     * 新状态
     * 可选值: pending, paid, confirmed, completed, cancelled
     */
    @NotBlank(message = "订单状态不能为空")
    private String status;

    /**
     * 状态变更备注
     */
    private String notes;
}