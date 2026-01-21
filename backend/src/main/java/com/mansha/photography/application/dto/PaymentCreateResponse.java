package com.mansha.photography.application.dto;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 创建支付订单响应DTO - L2协调层原子API文档
 * 
 * @author Kiro
 * @since 2025-01-03
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentCreateResponse {

    /**
     * 支付记录ID
     */
    private Long paymentId;

    /**
     * 支付流水号
     */
    private String paymentNo;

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
     * 支付状态
     */
    private String status;

    /**
     * 支付链接或二维码
     */
    private String paymentUrl;

    /**
     * 支付参数 (用于客户端调起支付)
     */
    private Object paymentParams;

    /**
     * 支付过期时间
     */
    private LocalDateTime expireTime;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 是否成功
     */
    private Boolean success;
}