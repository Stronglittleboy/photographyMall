package com.mansha.photography.application.dto;

import com.mansha.photography.infrastructure.persistence.entity.Order;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单响应DTO - L2协调层原子API文档
 * 
 * @author Kiro
 * @since 2025-01-03
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class OrderResponse {

    /**
     * 订单ID
     */
    private Long id;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 店铺ID
     */
    private Long shopId;

    /**
     * 服务项目列表
     */
    private List<OrderItemResponse> serviceItems;

    /**
     * 订单总金额
     */
    private BigDecimal totalAmount;

    /**
     * 已支付金额
     */
    private BigDecimal paidAmount;

    /**
     * 订单状态
     */
    private String status;

    /**
     * 订单状态描述
     */
    private String statusDescription;

    /**
     * 支付方式
     */
    private String paymentMethod;

    /**
     * 支付时间
     */
    private LocalDateTime paymentTime;

    /**
     * 订单备注
     */
    private String notes;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 未支付金额
     */
    private BigDecimal unpaidAmount;

    /**
     * 是否已支付
     */
    private Boolean isPaid;

    /**
     * 是否可以取消
     */
    private Boolean canCancel;

    /**
     * 是否可以确认
     */
    private Boolean canConfirm;

    /**
     * 订单项响应DTO
     */
    @Data
    public static class OrderItemResponse {
        
        /**
         * 服务ID
         */
        private String serviceId;

        /**
         * 服务名称
         */
        private String serviceName;

        /**
         * 服务价格
         */
        private BigDecimal price;

        /**
         * 数量
         */
        private Integer quantity;

        /**
         * 小计金额
         */
        private BigDecimal subtotal;
    }

    /**
     * 从Order实体转换为OrderResponse
     */
    public static OrderResponse fromEntity(Order order) {
        if (order == null) {
            return null;
        }

        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setOrderNo(order.getOrderNo());
        response.setUserId(order.getUserId());
        response.setShopId(order.getShopId());
        response.setTotalAmount(order.getTotalAmount());
        response.setPaidAmount(order.getPaidAmount());
        response.setStatus(order.getStatus() != null ? order.getStatus().getCode() : null);
        response.setStatusDescription(order.getStatus() != null ? order.getStatus().getDescription() : null);
        response.setPaymentMethod(order.getPaymentMethod());
        response.setPaymentTime(order.getPaymentTime());
        response.setNotes(order.getNotes());
        response.setCreatedAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());
        response.setUnpaidAmount(order.getUnpaidAmount());
        response.setIsPaid(order.isPaid());
        response.setCanCancel(order.canCancel());
        response.setCanConfirm(order.canConfirm());

        // 转换服务项目列表
        if (order.getServiceItems() != null) {
            List<OrderItemResponse> itemResponses = order.getServiceItems().stream()
                    .map(item -> {
                        OrderItemResponse itemResponse = new OrderItemResponse();
                        itemResponse.setServiceId(item.getServiceId());
                        itemResponse.setServiceName(item.getServiceName());
                        itemResponse.setPrice(item.getPrice());
                        itemResponse.setQuantity(item.getQuantity());
                        itemResponse.setSubtotal(item.getSubtotal());
                        return itemResponse;
                    })
                    .collect(java.util.stream.Collectors.toList());
            response.setServiceItems(itemResponses);
        }

        return response;
    }
}