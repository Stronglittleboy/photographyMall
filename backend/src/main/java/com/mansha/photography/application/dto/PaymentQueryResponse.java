package com.mansha.photography.application.dto;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付查询响应DTO - L2协调层原子API文档
 * 
 * @author Kiro
 * @since 2025-01-03
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentQueryResponse {

    /**
     * 支付记录ID
     */
    private Long paymentId;

    /**
     * 支付流水号
     */
    private String paymentNo;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 第三方支付订单号
     */
    private String thirdPartyOrderNo;

    /**
     * 支付金额
     */
    private BigDecimal amount;

    /**
     * 支付方式
     */
    private String paymentMethod;

    /**
     * 支付方式描述
     */
    private String paymentMethodDesc;

    /**
     * 支付状态
     */
    private String status;

    /**
     * 支付状态描述
     */
    private String statusDesc;

    /**
     * 支付完成时间
     */
    private LocalDateTime paidAt;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 支付过期时间
     */
    private LocalDateTime expireTime;

    /**
     * 剩余支付时间(分钟)
     */
    private Long remainingMinutes;

    /**
     * 是否已过期
     */
    private Boolean expired;

    /**
     * 是否支付成功
     */
    private Boolean success;

    /**
     * 可以退款
     */
    private Boolean canRefund;

    /**
     * 状态颜色
     */
    private String statusColor;
}