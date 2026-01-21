package com.mansha.photography.application.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

/**
 * 创建支付订单请求DTO - L2协调层原子API文档
 * 
 * @author Kiro
 * @since 2025-01-03
 */
@Data
public class PaymentCreateRequest {

    /**
     * 订单ID
     */
    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    /**
     * 支付金额
     */
    @NotNull(message = "支付金额不能为空")
    @Positive(message = "支付金额必须大于0")
    private BigDecimal amount;

    /**
     * 支付方式 (wechat/alipay)
     */
    @NotBlank(message = "支付方式不能为空")
    private String paymentMethod;

    /**
     * 客户端IP地址
     */
    private String clientIp;

    /**
     * 支付成功回调地址
     */
    private String returnUrl;

    /**
     * 支付通知回调地址
     */
    private String notifyUrl;

    /**
     * 订单描述
     */
    private String description;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 附加数据
     */
    private String extra;
}