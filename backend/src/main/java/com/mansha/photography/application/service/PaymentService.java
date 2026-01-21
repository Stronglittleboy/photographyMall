package com.mansha.photography.application.service;

import com.mansha.photography.application.dto.*;
import com.mansha.photography.infrastructure.persistence.entity.PaymentRecord;

import java.util.List;

/**
 * 支付服务接口 - L3分子层业务组件组装
 * 
 * @author Kiro
 * @since 2025-01-03
 */
public interface PaymentService {

    /**
     * 创建支付订单
     * 
     * @param request 支付创建请求
     * @return 支付创建响应
     */
    PaymentCreateResponse createPayment(PaymentCreateRequest request);

    /**
     * 处理支付回调通知
     * 
     * @param request 支付回调请求
     * @return 处理结果
     */
    boolean handlePaymentNotify(PaymentNotifyRequest request);

    /**
     * 查询支付状态
     * 
     * @param paymentNo 支付流水号
     * @return 支付查询响应
     */
    PaymentQueryResponse queryPayment(String paymentNo);

    /**
     * 根据订单ID查询支付记录
     * 
     * @param orderId 订单ID
     * @return 支付记录列表
     */
    List<PaymentQueryResponse> queryPaymentsByOrderId(Long orderId);

    /**
     * 取消支付
     * 
     * @param paymentNo 支付流水号
     * @return 是否成功
     */
    boolean cancelPayment(String paymentNo);

    /**
     * 申请退款
     * 
     * @param paymentNo 支付流水号
     * @param refundAmount 退款金额
     * @param reason 退款原因
     * @return 是否成功
     */
    boolean refundPayment(String paymentNo, java.math.BigDecimal refundAmount, String reason);

    /**
     * 处理超时支付订单
     * 
     * @return 处理的订单数量
     */
    int handleTimeoutPayments();

    /**
     * 同步支付状态
     * 
     * @param paymentNo 支付流水号
     * @return 同步后的支付状态
     */
    PaymentQueryResponse syncPaymentStatus(String paymentNo);

    /**
     * 验证支付回调签名
     * 
     * @param request 支付回调请求
     * @return 签名是否有效
     */
    boolean verifyNotifySignature(PaymentNotifyRequest request);
}