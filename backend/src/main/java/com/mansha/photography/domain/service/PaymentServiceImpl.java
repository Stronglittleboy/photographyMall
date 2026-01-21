package com.mansha.photography.domain.service;

import com.mansha.photography.application.service.PaymentService;
import com.mansha.photography.application.service.OrderService;
import com.mansha.photography.application.dto.*;
import com.mansha.photography.infrastructure.persistence.entity.PaymentRecord;
import com.mansha.photography.infrastructure.persistence.entity.Order;
import com.mansha.photography.infrastructure.persistence.mapper.PaymentRecordMapper;
import com.mansha.photography.infrastructure.persistence.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.json.JSONUtil;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.HashMap;

/**
 * 支付服务实现类 - L3分子层复合功能实现
 * 
 * @author Kiro
 * @since 2025-01-03
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRecordMapper paymentRecordMapper;
    private final OrderMapper orderMapper;
    private final OrderService orderService;

    // 模拟聚合支付配置 (实际项目中应从配置文件读取)
    private static final String PAYMENT_SECRET_KEY = "your_payment_secret_key";
    private static final String PAYMENT_GATEWAY_URL = "https://api.payment-gateway.com";
    private static final int PAYMENT_TIMEOUT_MINUTES = 30;

    @Override
    @Transactional
    public PaymentCreateResponse createPayment(PaymentCreateRequest request) {
        log.info("创建支付订单: {}", JSONUtil.toJsonStr(request));

        try {
            // 1. 验证订单是否存在且可支付
            Order order = orderMapper.selectById(request.getOrderId());
            if (order == null) {
                return PaymentCreateResponse.builder()
                        .success(false)
                        .errorMessage("订单不存在")
                        .build();
            }

            if (order.isPaid()) {
                return PaymentCreateResponse.builder()
                        .success(false)
                        .errorMessage("订单已支付")
                        .build();
            }

            // 2. 验证支付金额
            if (request.getAmount().compareTo(order.getUnpaidAmount()) > 0) {
                return PaymentCreateResponse.builder()
                        .success(false)
                        .errorMessage("支付金额超过订单未支付金额")
                        .build();
            }

            // 3. 生成支付流水号
            String paymentNo = generatePaymentNo();

            // 4. 创建支付记录
            PaymentRecord paymentRecord = new PaymentRecord();
            paymentRecord.setOrderId(request.getOrderId());
            paymentRecord.setPaymentNo(paymentNo);
            paymentRecord.setPaymentMethod(PaymentRecord.PaymentMethod.valueOf(request.getPaymentMethod().toUpperCase()));
            paymentRecord.setAmount(request.getAmount());
            paymentRecord.setStatus(PaymentRecord.PaymentStatus.PENDING);
            paymentRecord.setCreatedBy(request.getUserId());
            paymentRecord.setUpdatedBy(request.getUserId());

            paymentRecordMapper.insert(paymentRecord);

            // 5. 调用第三方支付接口 (模拟)
            Map<String, Object> thirdPartyResponse = callThirdPartyPayment(request, paymentNo);

            // 6. 更新支付记录的第三方订单号
            if (thirdPartyResponse.containsKey("thirdPartyOrderNo")) {
                paymentRecord.setThirdPartyNo((String) thirdPartyResponse.get("thirdPartyOrderNo"));
                paymentRecordMapper.updateById(paymentRecord);
            }

            // 7. 构建响应
            return PaymentCreateResponse.builder()
                    .success(true)
                    .paymentId(paymentRecord.getId())
                    .paymentNo(paymentNo)
                    .thirdPartyOrderNo((String) thirdPartyResponse.get("thirdPartyOrderNo"))
                    .amount(request.getAmount())
                    .paymentMethod(request.getPaymentMethod())
                    .status("pending")
                    .paymentUrl((String) thirdPartyResponse.get("paymentUrl"))
                    .paymentParams(thirdPartyResponse.get("paymentParams"))
                    .expireTime(LocalDateTime.now().plusMinutes(PAYMENT_TIMEOUT_MINUTES))
                    .createdAt(paymentRecord.getCreatedAt())
                    .build();

        } catch (Exception e) {
            log.error("创建支付订单失败: {}", e.getMessage(), e);
            return PaymentCreateResponse.builder()
                    .success(false)
                    .errorMessage("创建支付订单失败: " + e.getMessage())
                    .build();
        }
    }

    @Override
    @Transactional
    public boolean handlePaymentNotify(PaymentNotifyRequest request) {
        log.info("处理支付回调通知: {}", JSONUtil.toJsonStr(request));

        try {
            // 1. 验证签名
            if (!verifyNotifySignature(request)) {
                log.error("支付回调签名验证失败");
                return false;
            }

            // 2. 查找支付记录
            PaymentRecord paymentRecord = paymentRecordMapper.selectByPaymentNo(request.getMerchantOrderNo());
            if (paymentRecord == null) {
                log.error("支付记录不存在: {}", request.getMerchantOrderNo());
                return false;
            }

            // 3. 检查支付记录状态
            if (paymentRecord.getStatus() != PaymentRecord.PaymentStatus.PENDING) {
                log.warn("支付记录状态不是待支付: {}", paymentRecord.getStatus());
                return true; // 已处理过，返回成功
            }

            // 4. 更新支付记录状态
            PaymentRecord.PaymentStatus newStatus = "success".equals(request.getStatus()) 
                    ? PaymentRecord.PaymentStatus.SUCCESS 
                    : PaymentRecord.PaymentStatus.FAILED;

            paymentRecord.setStatus(newStatus);
            paymentRecord.setThirdPartyNo(request.getThirdPartyOrderNo());
            paymentRecord.setPaidAt(request.getPaidAt());
            paymentRecord.setUpdatedAt(LocalDateTime.now());

            paymentRecordMapper.updateById(paymentRecord);

            // 5. 如果支付成功，更新订单状态
            if (newStatus == PaymentRecord.PaymentStatus.SUCCESS) {
                updateOrderPaymentStatus(paymentRecord.getOrderId(), paymentRecord.getAmount());
            }

            log.info("支付回调处理成功: paymentNo={}, status={}", request.getMerchantOrderNo(), newStatus);
            return true;

        } catch (Exception e) {
            log.error("处理支付回调失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public PaymentQueryResponse queryPayment(String paymentNo) {
        log.info("查询支付状态: {}", paymentNo);

        PaymentRecord paymentRecord = paymentRecordMapper.selectByPaymentNo(paymentNo);
        if (paymentRecord == null) {
            return null;
        }

        return buildPaymentQueryResponse(paymentRecord);
    }

    @Override
    public List<PaymentQueryResponse> queryPaymentsByOrderId(Long orderId) {
        log.info("根据订单ID查询支付记录: {}", orderId);

        List<PaymentRecord> paymentRecords = paymentRecordMapper.selectByOrderId(orderId);
        return paymentRecords.stream()
                .map(this::buildPaymentQueryResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public boolean cancelPayment(String paymentNo) {
        log.info("取消支付: {}", paymentNo);

        try {
            PaymentRecord paymentRecord = paymentRecordMapper.selectByPaymentNo(paymentNo);
            if (paymentRecord == null) {
                log.error("支付记录不存在: {}", paymentNo);
                return false;
            }

            if (paymentRecord.getStatus() != PaymentRecord.PaymentStatus.PENDING) {
                log.error("支付记录状态不允许取消: {}", paymentRecord.getStatus());
                return false;
            }

            // 调用第三方支付取消接口 (模拟)
            boolean thirdPartyResult = callThirdPartyCancelPayment(paymentRecord.getThirdPartyNo());
            if (!thirdPartyResult) {
                log.error("第三方支付取消失败");
                return false;
            }

            // 更新支付记录状态
            paymentRecord.setStatus(PaymentRecord.PaymentStatus.FAILED);
            paymentRecord.setUpdatedAt(LocalDateTime.now());
            paymentRecordMapper.updateById(paymentRecord);

            log.info("支付取消成功: {}", paymentNo);
            return true;

        } catch (Exception e) {
            log.error("取消支付失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    @Transactional
    public boolean refundPayment(String paymentNo, BigDecimal refundAmount, String reason) {
        log.info("申请退款: paymentNo={}, amount={}, reason={}", paymentNo, refundAmount, reason);

        try {
            PaymentRecord paymentRecord = paymentRecordMapper.selectByPaymentNo(paymentNo);
            if (paymentRecord == null || !paymentRecord.canRefund()) {
                log.error("支付记录不存在或不允许退款: {}", paymentNo);
                return false;
            }

            // 调用第三方退款接口 (模拟)
            boolean thirdPartyResult = callThirdPartyRefund(paymentRecord.getThirdPartyNo(), refundAmount, reason);
            if (!thirdPartyResult) {
                log.error("第三方退款失败");
                return false;
            }

            // 更新支付记录状态
            paymentRecord.setStatus(PaymentRecord.PaymentStatus.REFUNDED);
            paymentRecord.setUpdatedAt(LocalDateTime.now());
            paymentRecordMapper.updateById(paymentRecord);

            // 更新订单状态
            updateOrderRefundStatus(paymentRecord.getOrderId(), refundAmount);

            log.info("退款成功: {}", paymentNo);
            return true;

        } catch (Exception e) {
            log.error("申请退款失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    @Transactional
    public int handleTimeoutPayments() {
        log.info("处理超时支付订单");

        try {
            List<PaymentRecord> timeoutPayments = paymentRecordMapper.selectTimeoutPayments();
            if (timeoutPayments.isEmpty()) {
                return 0;
            }

            List<Long> paymentIds = timeoutPayments.stream()
                    .map(PaymentRecord::getId)
                    .collect(Collectors.toList());

            int updatedCount = paymentRecordMapper.batchUpdateTimeoutPayments(paymentIds);
            log.info("处理超时支付订单完成: {}", updatedCount);

            return updatedCount;

        } catch (Exception e) {
            log.error("处理超时支付订单失败: {}", e.getMessage(), e);
            return 0;
        }
    }

    @Override
    public PaymentQueryResponse syncPaymentStatus(String paymentNo) {
        log.info("同步支付状态: {}", paymentNo);

        try {
            PaymentRecord paymentRecord = paymentRecordMapper.selectByPaymentNo(paymentNo);
            if (paymentRecord == null) {
                return null;
            }

            // 调用第三方查询接口同步状态 (模拟)
            Map<String, Object> thirdPartyStatus = queryThirdPartyPaymentStatus(paymentRecord.getThirdPartyNo());
            
            if (thirdPartyStatus != null && thirdPartyStatus.containsKey("status")) {
                String status = (String) thirdPartyStatus.get("status");
                PaymentRecord.PaymentStatus newStatus = "success".equals(status) 
                        ? PaymentRecord.PaymentStatus.SUCCESS 
                        : PaymentRecord.PaymentStatus.FAILED;

                if (newStatus != paymentRecord.getStatus()) {
                    paymentRecord.setStatus(newStatus);
                    if (newStatus == PaymentRecord.PaymentStatus.SUCCESS) {
                        paymentRecord.setPaidAt(LocalDateTime.now());
                        updateOrderPaymentStatus(paymentRecord.getOrderId(), paymentRecord.getAmount());
                    }
                    paymentRecord.setUpdatedAt(LocalDateTime.now());
                    paymentRecordMapper.updateById(paymentRecord);
                }
            }

            return buildPaymentQueryResponse(paymentRecord);

        } catch (Exception e) {
            log.error("同步支付状态失败: {}", e.getMessage(), e);
            return null;
        }
    }

    @Override
    public boolean verifyNotifySignature(PaymentNotifyRequest request) {
        if (StrUtil.isBlank(request.getSignature())) {
            return false;
        }

        // 构建签名字符串 (实际项目中根据第三方支付的签名规则)
        StringBuilder signStr = new StringBuilder();
        signStr.append("merchantOrderNo=").append(request.getMerchantOrderNo());
        signStr.append("&thirdPartyOrderNo=").append(request.getThirdPartyOrderNo());
        signStr.append("&amount=").append(request.getAmount());
        signStr.append("&status=").append(request.getStatus());
        signStr.append("&key=").append(PAYMENT_SECRET_KEY);

        String expectedSignature = DigestUtil.md5Hex(signStr.toString()).toUpperCase();
        return expectedSignature.equals(request.getSignature());
    }

    /**
     * 生成支付流水号
     */
    private String generatePaymentNo() {
        return "PAY" + System.currentTimeMillis() + (1000 + (int)(Math.random() * 9000));
    }

    /**
     * 调用第三方支付接口 (模拟)
     */
    private Map<String, Object> callThirdPartyPayment(PaymentCreateRequest request, String paymentNo) {
        // 模拟第三方支付接口调用
        Map<String, Object> response = new HashMap<>();
        response.put("thirdPartyOrderNo", "TP" + System.currentTimeMillis());
        response.put("paymentUrl", PAYMENT_GATEWAY_URL + "/pay?orderNo=" + paymentNo);
        
        Map<String, Object> paymentParams = new HashMap<>();
        paymentParams.put("orderNo", paymentNo);
        paymentParams.put("amount", request.getAmount());
        paymentParams.put("paymentMethod", request.getPaymentMethod());
        response.put("paymentParams", paymentParams);

        return response;
    }

    /**
     * 调用第三方支付取消接口 (模拟)
     */
    private boolean callThirdPartyCancelPayment(String thirdPartyOrderNo) {
        // 模拟第三方支付取消接口调用
        log.info("调用第三方支付取消接口: {}", thirdPartyOrderNo);
        return true;
    }

    /**
     * 调用第三方退款接口 (模拟)
     */
    private boolean callThirdPartyRefund(String thirdPartyOrderNo, BigDecimal refundAmount, String reason) {
        // 模拟第三方退款接口调用
        log.info("调用第三方退款接口: orderNo={}, amount={}, reason={}", thirdPartyOrderNo, refundAmount, reason);
        return true;
    }

    /**
     * 查询第三方支付状态 (模拟)
     */
    private Map<String, Object> queryThirdPartyPaymentStatus(String thirdPartyOrderNo) {
        // 模拟第三方支付状态查询
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("paidAt", LocalDateTime.now());
        return response;
    }

    /**
     * 更新订单支付状态
     */
    private void updateOrderPaymentStatus(Long orderId, BigDecimal paidAmount) {
        try {
            Order order = orderMapper.selectById(orderId);
            if (order != null) {
                BigDecimal newPaidAmount = order.getPaidAmount().add(paidAmount);
                order.setPaidAmount(newPaidAmount);
                
                // 如果已支付金额 >= 总金额，更新订单状态为已支付
                if (newPaidAmount.compareTo(order.getTotalAmount()) >= 0) {
                    order.setStatus(Order.OrderStatus.PAID);
                    order.setPaymentTime(LocalDateTime.now());
                }
                
                orderMapper.updateById(order);
                log.info("更新订单支付状态成功: orderId={}, paidAmount={}", orderId, paidAmount);
            }
        } catch (Exception e) {
            log.error("更新订单支付状态失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 更新订单退款状态
     */
    private void updateOrderRefundStatus(Long orderId, BigDecimal refundAmount) {
        try {
            Order order = orderMapper.selectById(orderId);
            if (order != null) {
                BigDecimal newPaidAmount = order.getPaidAmount().subtract(refundAmount);
                order.setPaidAmount(newPaidAmount.compareTo(BigDecimal.ZERO) > 0 ? newPaidAmount : BigDecimal.ZERO);
                
                // 如果已支付金额为0，更新订单状态为已取消
                if (order.getPaidAmount().compareTo(BigDecimal.ZERO) == 0) {
                    order.setStatus(Order.OrderStatus.CANCELLED);
                }
                
                orderMapper.updateById(order);
                log.info("更新订单退款状态成功: orderId={}, refundAmount={}", orderId, refundAmount);
            }
        } catch (Exception e) {
            log.error("更新订单退款状态失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 构建支付查询响应
     */
    private PaymentQueryResponse buildPaymentQueryResponse(PaymentRecord paymentRecord) {
        Order order = orderMapper.selectById(paymentRecord.getOrderId());
        
        return PaymentQueryResponse.builder()
                .paymentId(paymentRecord.getId())
                .paymentNo(paymentRecord.getPaymentNo())
                .orderId(paymentRecord.getOrderId())
                .orderNo(order != null ? order.getOrderNo() : null)
                .thirdPartyOrderNo(paymentRecord.getThirdPartyNo())
                .amount(paymentRecord.getAmount())
                .paymentMethod(paymentRecord.getPaymentMethod().getCode())
                .paymentMethodDesc(paymentRecord.getPaymentMethod().getDescription())
                .status(paymentRecord.getStatus().getCode())
                .statusDesc(paymentRecord.getStatus().getDescription())
                .paidAt(paymentRecord.getPaidAt())
                .createdAt(paymentRecord.getCreatedAt())
                .expireTime(paymentRecord.getCreatedAt().plusMinutes(PAYMENT_TIMEOUT_MINUTES))
                .remainingMinutes(paymentRecord.getRemainingMinutes())
                .expired(paymentRecord.isTimeout())
                .success(paymentRecord.isSuccess())
                .canRefund(paymentRecord.canRefund())
                .statusColor(paymentRecord.getStatusColor())
                .build();
    }
}