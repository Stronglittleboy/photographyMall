package com.mansha.photography.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import cn.hutool.core.util.NumberUtil;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付记录实体类 - L4原子层数据原子
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("payment_records")
public class PaymentRecord {

    /**
     * 支付记录ID (自增主键)
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 支付流水号
     */
    private String paymentNo;

    /**
     * 第三方支付流水号
     */
    private String thirdPartyNo;

    /**
     * 支付方式
     */
    private PaymentMethod paymentMethod;

    /**
     * 支付金额
     */
    private BigDecimal amount;

    /**
     * 支付状态
     */
    private PaymentStatus status = PaymentStatus.PENDING;

    /**
     * 支付完成时间
     */
    private LocalDateTime paidAt;

    /**
     * 是否删除
     */
    @TableLogic
    private Integer isDeleted;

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
     * 支付方式枚举
     */
    public enum PaymentMethod {
        WECHAT("wechat", "微信支付"),
        ALIPAY("alipay", "支付宝");

        private final String code;
        private final String description;

        PaymentMethod(String code, String description) {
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
     * 支付状态枚举
     */
    public enum PaymentStatus {
        PENDING("pending", "待支付"),
        SUCCESS("success", "支付成功"),
        FAILED("failed", "支付失败"),
        REFUNDED("refunded", "已退款");

        private final String code;
        private final String description;

        PaymentStatus(String code, String description) {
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
     * 检查是否支付成功
     */
    public boolean isSuccess() {
        return status == PaymentStatus.SUCCESS;
    }

    /**
     * 检查是否支付失败
     */
    public boolean isFailed() {
        return status == PaymentStatus.FAILED;
    }

    /**
     * 检查是否已退款
     */
    public boolean isRefunded() {
        return status == PaymentStatus.REFUNDED;
    }

    /**
     * 检查是否可以退款
     */
    public boolean canRefund() {
        return status == PaymentStatus.SUCCESS && !isRefunded();
    }

    /**
     * 获取状态颜色
     */
    public String getStatusColor() {
        switch (status) {
            case PENDING:
                return "orange";
            case SUCCESS:
                return "green";
            case FAILED:
                return "red";
            case REFUNDED:
                return "blue";
            default:
                return "gray";
        }
    }

    /**
     * 获取支付金额显示文本
     */
    public String getAmountText() {
        if (amount == null) {
            return "¥0.00";
        }
        return "¥" + NumberUtil.round(amount, 2).toString();
    }

    /**
     * 获取支付方式图标
     */
    public String getPaymentMethodIcon() {
        switch (paymentMethod) {
            case WECHAT:
                return "wechat";
            case ALIPAY:
                return "alipay";
            default:
                return "payment";
        }
    }

    /**
     * 检查支付是否超时
     */
    public boolean isTimeout() {
        if (status != PaymentStatus.PENDING || createdAt == null) {
            return false;
        }
        // 支付超时时间为30分钟
        return createdAt.plusMinutes(30).isBefore(LocalDateTime.now());
    }

    /**
     * 获取剩余支付时间(分钟)
     */
    public long getRemainingMinutes() {
        if (status != PaymentStatus.PENDING || createdAt == null) {
            return 0;
        }
        LocalDateTime expireTime = createdAt.plusMinutes(30);
        LocalDateTime now = LocalDateTime.now();
        if (now.isAfter(expireTime)) {
            return 0;
        }
        return java.time.Duration.between(now, expireTime).toMinutes();
    }

    /**
     * 脱敏显示第三方流水号
     */
    public String getMaskedThirdPartyNo() {
        if (thirdPartyNo == null || thirdPartyNo.length() < 8) {
            return thirdPartyNo;
        }
        return thirdPartyNo.substring(0, 4) + "****" + 
               thirdPartyNo.substring(thirdPartyNo.length() - 4);
    }
}