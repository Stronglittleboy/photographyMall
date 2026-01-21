package com.mansha.photography.application.dto;

import com.mansha.photography.application.service.OrderService;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 订单统计响应DTO - L2协调层原子API文档
 * 
 * @author Kiro
 * @since 2025-01-03
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class OrderStatsResponse {

    /**
     * 订单总数
     */
    private Long totalCount;

    /**
     * 订单总金额
     */
    private BigDecimal totalAmount;

    /**
     * 已支付订单数
     */
    private Long paidCount;

    /**
     * 已支付金额
     */
    private BigDecimal paidAmount;

    /**
     * 平均订单金额
     */
    private BigDecimal averageAmount;

    /**
     * 支付率
     */
    private Double paymentRate;

    /**
     * 从OrderStats转换为OrderStatsResponse
     */
    public static OrderStatsResponse fromStats(OrderService.OrderStats stats) {
        if (stats == null) {
            return null;
        }

        OrderStatsResponse response = new OrderStatsResponse();
        response.setTotalCount(stats.getTotalCount());
        response.setTotalAmount(stats.getTotalAmount());
        response.setPaidCount(stats.getPaidCount());
        response.setPaidAmount(stats.getPaidAmount());

        // 计算平均订单金额
        if (stats.getTotalCount() != null && stats.getTotalCount() > 0 && stats.getTotalAmount() != null) {
            response.setAverageAmount(stats.getTotalAmount().divide(
                    BigDecimal.valueOf(stats.getTotalCount()), 2, BigDecimal.ROUND_HALF_UP));
        } else {
            response.setAverageAmount(BigDecimal.ZERO);
        }

        // 计算支付率
        if (stats.getTotalCount() != null && stats.getTotalCount() > 0 && stats.getPaidCount() != null) {
            response.setPaymentRate(stats.getPaidCount().doubleValue() / stats.getTotalCount().doubleValue() * 100);
        } else {
            response.setPaymentRate(0.0);
        }

        return response;
    }
}