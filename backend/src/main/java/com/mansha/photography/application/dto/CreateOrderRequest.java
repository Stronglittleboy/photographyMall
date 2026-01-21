package com.mansha.photography.application.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * 创建订单请求DTO - L2协调层原子API文档
 * 
 * @author Kiro
 * @since 2025-01-03
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class CreateOrderRequest {

    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /**
     * 店铺ID
     */
    @NotNull(message = "店铺ID不能为空")
    private Long shopId;

    /**
     * 服务项目列表
     */
    @NotEmpty(message = "服务项目不能为空")
    private List<OrderItemRequest> serviceItems;

    /**
     * 订单总金额
     */
    @NotNull(message = "订单总金额不能为空")
    @DecimalMin(value = "0.01", message = "订单金额必须大于0")
    private BigDecimal totalAmount;

    /**
     * 支付方式
     */
    private String paymentMethod;

    /**
     * 订单备注
     */
    private String notes;

    /**
     * 订单项请求DTO
     */
    @Data
    public static class OrderItemRequest {
        
        /**
         * 服务ID
         */
        @NotBlank(message = "服务ID不能为空")
        private String serviceId;

        /**
         * 服务名称
         */
        @NotBlank(message = "服务名称不能为空")
        private String serviceName;

        /**
         * 服务价格
         */
        @NotNull(message = "服务价格不能为空")
        @DecimalMin(value = "0.01", message = "服务价格必须大于0")
        private BigDecimal price;

        /**
         * 数量
         */
        @NotNull(message = "数量不能为空")
        @Min(value = 1, message = "数量必须大于0")
        private Integer quantity;

        /**
         * 小计金额
         */
        @NotNull(message = "小计金额不能为空")
        @DecimalMin(value = "0.01", message = "小计金额必须大于0")
        private BigDecimal subtotal;
    }
}