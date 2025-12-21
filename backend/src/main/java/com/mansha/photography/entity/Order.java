package com.mansha.photography.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.NumberUtil;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单实体类
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName(value = "orders", autoResultMap = true)
public class Order {

    /**
     * 订单ID (自增主键)
     */
    @TableId(type = IdType.AUTO)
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
     * 客户姓名
     */
    private String customerName;

    /**
     * 客户电话
     */
    private String customerPhone;

    /**
     * 服务项目详情 (JSON格式)
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<OrderItem> serviceItems;

    /**
     * 订单总金额
     */
    private BigDecimal totalAmount;

    /**
     * 已支付金额
     */
    private BigDecimal paidAmount = BigDecimal.ZERO;

    /**
     * 订单状态
     */
    private OrderStatus status = OrderStatus.PENDING;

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
     * 软删除时间
     */
    @TableLogic
    private LocalDateTime deletedAt;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 创建人ID
     */
    @TableField(fill = FieldFill.INSERT)
    private Long createdBy;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    /**
     * 更新人ID
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Long updatedBy;

    /**
     * 订单状态枚举
     */
    public enum OrderStatus {
        PENDING("pending", "待付款"),
        PAID("paid", "已付款"),
        CONFIRMED("confirmed", "已确认"),
        COMPLETED("completed", "已完成"),
        CANCELLED("cancelled", "已取消");

        private final String code;
        private final String description;

        OrderStatus(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 订单项内部类
     */
    @Data
    public static class OrderItem {
        private String serviceId;
        private String serviceName;
        private BigDecimal price;
        private Integer quantity;
        private BigDecimal subtotal;
    }

    /**
     * 检查订单是否已支付
     */
    public boolean isPaid() {
        return status == OrderStatus.PAID || 
               status == OrderStatus.CONFIRMED || 
               status == OrderStatus.COMPLETED;
    }

    /**
     * 检查订单是否可以取消
     */
    public boolean canCancel() {
        return status == OrderStatus.PENDING || status == OrderStatus.PAID;
    }

    /**
     * 检查订单是否可以确认
     */
    public boolean canConfirm() {
        return status == OrderStatus.PAID;
    }

    /**
     * 获取未支付金额
     */
    public BigDecimal getUnpaidAmount() {
        if (totalAmount == null || paidAmount == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal unpaid = totalAmount.subtract(paidAmount);
        return unpaid.compareTo(BigDecimal.ZERO) > 0 ? unpaid : BigDecimal.ZERO;
    }

    /**
     * 获取状态颜色
     */
    public String getStatusColor() {
        switch (status) {
            case PENDING:
                return "orange";
            case PAID:
                return "blue";
            case CONFIRMED:
                return "green";
            case COMPLETED:
                return "success";
            case CANCELLED:
                return "gray";
            default:
                return "gray";
        }
    }

    /**
     * 获取创建时间的友好显示
     */
    public String getCreatedAtText() {
        if (createdAt == null) {
            return "";
        }
        return DateUtil.formatDateTime(DateUtil.date(createdAt));
    }

    /**
     * 获取总金额显示文本
     */
    public String getTotalAmountText() {
        if (totalAmount == null) {
            return "¥0.00";
        }
        return "¥" + NumberUtil.round(totalAmount, 2).toString();
    }

    /**
     * 计算服务项目总数量
     */
    public int getTotalQuantity() {
        if (serviceItems == null || serviceItems.isEmpty()) {
            return 0;
        }
        return serviceItems.stream()
                          .mapToInt(item -> item.getQuantity() != null ? item.getQuantity() : 0)
                          .sum();
    }
}