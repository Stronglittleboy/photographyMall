package com.mansha.photography.web.controller;

import com.mansha.photography.application.service.PaymentService;
import com.mansha.photography.application.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * 支付控制器 - L1入口层用户交互入口
 * 
 * 提供支付相关的API接口，包括：
 * - 创建支付订单
 * - 处理支付回调通知
 * - 查询支付状态
 * - 取消支付
 * - 申请退款
 * - 同步支付状态
 * 
 * @author Kiro
 * @since 2025-01-03
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/payment")
@RequiredArgsConstructor
@Validated
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * 创建支付订单
     * 
     * 用户选择支付方式后，调用此接口创建支付订单，获取支付链接或支付参数
     * 
     * @param request 支付创建请求
     * @return 支付创建响应，包含支付链接和参数
     */
    @PostMapping("/create")
    public ResponseEntity<ApiResponse<PaymentCreateResponse>> createPayment(
            @Valid @RequestBody PaymentCreateRequest request,
            HttpServletRequest httpRequest) {
        
        log.info("创建支付订单请求: orderId={}, amount={}, paymentMethod={}", 
                request.getOrderId(), request.getAmount(), request.getPaymentMethod());

        try {
            // 设置客户端IP
            request.setClientIp(getClientIp(httpRequest));
            
            // 设置回调地址 (实际项目中应从配置文件读取)
            request.setNotifyUrl("http://localhost:8080/api/v1/payment/notify");
            request.setReturnUrl("http://localhost:3000/payment/result");

            PaymentCreateResponse response = paymentService.createPayment(request);
            
            if (response.getSuccess()) {
                log.info("创建支付订单成功: paymentNo={}", response.getPaymentNo());
                return ResponseEntity.ok(ApiResponse.success(response, "创建支付订单成功"));
            } else {
                log.error("创建支付订单失败: {}", response.getErrorMessage());
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error(400, response.getErrorMessage()));
            }

        } catch (Exception e) {
            log.error("创建支付订单异常: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(500, "创建支付订单失败"));
        }
    }

    /**
     * 处理支付回调通知
     * 
     * 第三方支付平台在支付完成后会调用此接口通知支付结果
     * 此接口需要验证签名并更新订单状态
     * 
     * @param requestBody 支付回调原始数据
     * @return 处理结果 (返回"SUCCESS"表示处理成功)
     */
    @PostMapping("/notify")
    public ResponseEntity<String> handlePaymentNotify(@RequestBody Map<String, Object> requestBody) {
        
        log.info("收到支付回调通知: {}", requestBody);

        try {
            // 构建支付回调请求对象
            PaymentNotifyRequest request = buildPaymentNotifyRequest(requestBody);
            
            boolean success = paymentService.handlePaymentNotify(request);
            
            if (success) {
                log.info("支付回调处理成功: merchantOrderNo={}", request.getMerchantOrderNo());
                return ResponseEntity.ok("SUCCESS");
            } else {
                log.error("支付回调处理失败: merchantOrderNo={}", request.getMerchantOrderNo());
                return ResponseEntity.badRequest().body("FAIL");
            }

        } catch (Exception e) {
            log.error("支付回调处理异常: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body("ERROR");
        }
    }

    /**
     * 查询支付状态
     * 
     * 根据支付流水号查询支付状态，用于前端轮询支付结果
     * 
     * @param paymentNo 支付流水号
     * @return 支付状态信息
     */
    @GetMapping("/query/{paymentNo}")
    public ResponseEntity<ApiResponse<PaymentQueryResponse>> queryPayment(
            @PathVariable String paymentNo) {
        
        log.info("查询支付状态: {}", paymentNo);

        try {
            PaymentQueryResponse response = paymentService.queryPayment(paymentNo);
            
            if (response != null) {
                return ResponseEntity.ok(ApiResponse.success(response, "查询支付状态成功"));
            } else {
                return ResponseEntity.notFound()
                        .build();
            }

        } catch (Exception e) {
            log.error("查询支付状态异常: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(500, "查询支付状态失败"));
        }
    }

    /**
     * 根据订单ID查询支付记录
     * 
     * 查询指定订单的所有支付记录，用于订单详情页面显示
     * 
     * @param orderId 订单ID
     * @return 支付记录列表
     */
    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<List<PaymentQueryResponse>>> queryPaymentsByOrderId(
            @PathVariable Long orderId) {
        
        log.info("根据订单ID查询支付记录: {}", orderId);

        try {
            List<PaymentQueryResponse> responses = paymentService.queryPaymentsByOrderId(orderId);
            return ResponseEntity.ok(ApiResponse.success(responses, "查询支付记录成功"));

        } catch (Exception e) {
            log.error("查询支付记录异常: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(500, "查询支付记录失败"));
        }
    }

    /**
     * 取消支付
     * 
     * 用户可以取消未支付的订单，调用此接口取消支付
     * 
     * @param paymentNo 支付流水号
     * @return 取消结果
     */
    @PostMapping("/cancel/{paymentNo}")
    public ResponseEntity<ApiResponse<Boolean>> cancelPayment(@PathVariable String paymentNo) {
        
        log.info("取消支付请求: {}", paymentNo);

        try {
            boolean success = paymentService.cancelPayment(paymentNo);
            
            if (success) {
                return ResponseEntity.ok(ApiResponse.success(true, "取消支付成功"));
            } else {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error(400, "取消支付失败"));
            }

        } catch (Exception e) {
            log.error("取消支付异常: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(500, "取消支付失败"));
        }
    }

    /**
     * 申请退款
     * 
     * 管理员可以为已支付的订单申请退款
     * 
     * @param paymentNo 支付流水号
     * @param requestBody 退款请求参数
     * @return 退款结果
     */
    @PostMapping("/refund/{paymentNo}")
    public ResponseEntity<ApiResponse<Boolean>> refundPayment(
            @PathVariable String paymentNo,
            @RequestBody Map<String, Object> requestBody) {
        
        log.info("申请退款请求: paymentNo={}, params={}", paymentNo, requestBody);

        try {
            BigDecimal refundAmount = new BigDecimal(requestBody.get("refundAmount").toString());
            String reason = (String) requestBody.getOrDefault("reason", "用户申请退款");
            
            boolean success = paymentService.refundPayment(paymentNo, refundAmount, reason);
            
            if (success) {
                return ResponseEntity.ok(ApiResponse.success(true, "申请退款成功"));
            } else {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error(400, "申请退款失败"));
            }

        } catch (Exception e) {
            log.error("申请退款异常: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(500, "申请退款失败"));
        }
    }

    /**
     * 同步支付状态
     * 
     * 主动向第三方支付平台查询支付状态并同步到本地
     * 
     * @param paymentNo 支付流水号
     * @return 同步后的支付状态
     */
    @PostMapping("/sync/{paymentNo}")
    public ResponseEntity<ApiResponse<PaymentQueryResponse>> syncPaymentStatus(
            @PathVariable String paymentNo) {
        
        log.info("同步支付状态请求: {}", paymentNo);

        try {
            PaymentQueryResponse response = paymentService.syncPaymentStatus(paymentNo);
            
            if (response != null) {
                return ResponseEntity.ok(ApiResponse.success(response, "同步支付状态成功"));
            } else {
                return ResponseEntity.notFound()
                        .build();
            }

        } catch (Exception e) {
            log.error("同步支付状态异常: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(500, "同步支付状态失败"));
        }
    }

    /**
     * 处理超时支付订单 (定时任务调用)
     * 
     * 系统定时调用此接口处理超时未支付的订单
     * 
     * @return 处理的订单数量
     */
    @PostMapping("/timeout/handle")
    public ResponseEntity<ApiResponse<Integer>> handleTimeoutPayments() {
        
        log.info("处理超时支付订单请求");

        try {
            int count = paymentService.handleTimeoutPayments();
            return ResponseEntity.ok(ApiResponse.success(count, "处理超时支付订单成功"));

        } catch (Exception e) {
            log.error("处理超时支付订单异常: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(500, "处理超时支付订单失败"));
        }
    }

    /**
     * 获取客户端IP地址
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    /**
     * 构建支付回调请求对象
     */
    private PaymentNotifyRequest buildPaymentNotifyRequest(Map<String, Object> requestBody) {
        PaymentNotifyRequest request = new PaymentNotifyRequest();
        
        request.setMerchantOrderNo((String) requestBody.get("merchantOrderNo"));
        request.setThirdPartyOrderNo((String) requestBody.get("thirdPartyOrderNo"));
        request.setStatus((String) requestBody.get("status"));
        request.setSignature((String) requestBody.get("signature"));
        request.setRawData(requestBody);
        request.setNotifyTime(java.time.LocalDateTime.now());
        
        // 解析金额
        if (requestBody.containsKey("amount")) {
            request.setAmount(new BigDecimal(requestBody.get("amount").toString()));
        }
        
        // 解析支付时间
        if (requestBody.containsKey("paidAt")) {
            // 实际项目中需要根据第三方支付的时间格式进行解析
            request.setPaidAt(java.time.LocalDateTime.now());
        }
        
        return request;
    }
}