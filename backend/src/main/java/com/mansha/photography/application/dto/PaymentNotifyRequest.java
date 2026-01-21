package com.mansha.photography.application.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 支付回调通知请求DTO - L2协调层原子API文档
 * 
 * @author Kiro
 * @since 2025-01-03
 */
@Data
public class PaymentNotifyRequest {

    /**
     * 第三方支付订单号
     */
    private String thirdPartyOrderNo;

    /**
     * 商户订单号 (我们的支付流水号)
     */
    private String merchantOrderNo;

    /**
     * 支付金额
     */
    private BigDecimal amount;

    /**
     * 支付状态
     */
    private String status;

    /**
     * 支付完成时间
     */
    private LocalDateTime paidAt;

    /**
     * 支付方式
     */
    private String paymentMethod;

    /**
     * 第三方交易流水号
     */
    private String transactionId;

    /**
     * 签名
     */
    private String signature;

    /**
     * 原始通知数据
     */
    private Map<String, Object> rawData;

    /**
     * 通知时间
     */
    private LocalDateTime notifyTime;

    /**
     * 通知类型
     */
    private String notifyType;

    /**
     * 错误码
     */
    private String errorCode;

    /**
     * 错误信息
     */
    private String errorMessage;
}