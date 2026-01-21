package com.mansha.photography.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import cn.hutool.core.util.NumberUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * 优惠活动实体类 - L4原子层数据原子
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("discounts")
public class Discount {

    /**
     * 优惠活动ID (自增主键)
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 活动标题
     */
    private String title;

    /**
     * 活动描述
     */
    private String description;

    /**
     * 优惠类型
     */
    @TableField(typeHandler = com.mansha.photography.web.config.DiscountTypeHandler.class)
    private DiscountType discountType;

    /**
     * 优惠值
     */
    private BigDecimal discountValue;

    /**
     * 最低消费金额
     */
    private BigDecimal minAmount = BigDecimal.ZERO;

    /**
     * 生效时间
     */
    private LocalDateTime validFrom;

    /**
     * 失效时间
     */
    private LocalDateTime validTo;

    /**
     * 使用次数限制(0为无限制)
     */
    private Integer usageLimit = 0;

    /**
     * 已使用次数
     */
    private Integer usedCount = 0;

    /**
     * 是否启用
     */
    private Boolean isActive = true;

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
     * 优惠类型枚举
     */
    public enum DiscountType {
        percentage("percentage", "百分比折扣"),
        fixed("fixed", "固定金额减免"),
        gift("gift", "赠品");

        private final String code;
        private final String description;

        DiscountType(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }

        /**
         * 根据代码获取枚举值
         */
        public static DiscountType fromCode(String code) {
            for (DiscountType type : values()) {
                if (type.code.equals(code)) {
                    return type;
                }
            }
            return null;
        }
    }

    /**
     * 检查优惠是否有效
     */
    public boolean isValid() {
        LocalDateTime now = LocalDateTime.now();
        return Boolean.TRUE.equals(isActive) && 
               (validFrom == null || !now.isBefore(validFrom)) &&
               (validTo == null || !now.isAfter(validTo));
    }

    /**
     * 检查是否已过期
     */
    public boolean isExpired() {
        return validTo != null && LocalDateTime.now().isAfter(validTo);
    }

    /**
     * 检查是否还有使用次数
     */
    public boolean hasUsageLeft() {
        return usageLimit == 0 || (usedCount != null && usedCount < usageLimit);
    }

    /**
     * 检查金额是否满足最低消费要求
     */
    public boolean meetsMinAmount(BigDecimal amount) {
        if (amount == null || minAmount == null) {
            return true;
        }
        return amount.compareTo(minAmount) >= 0;
    }

    /**
     * 计算优惠金额
     */
    public BigDecimal calculateDiscountAmount(BigDecimal originalAmount) {
        if (originalAmount == null || discountValue == null || !isValid()) {
            return BigDecimal.ZERO;
        }

        if (!meetsMinAmount(originalAmount)) {
            return BigDecimal.ZERO;
        }

        switch (discountType) {
            case percentage:
                // 百分比折扣
                return originalAmount.multiply(discountValue)
                                   .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            case fixed:
                // 固定金额减免
                BigDecimal discount = discountValue;
                return discount.compareTo(originalAmount) > 0 ? originalAmount : discount;
            case gift:
                // 赠品类型不计算金额折扣
                return BigDecimal.ZERO;
            default:
                return BigDecimal.ZERO;
        }
    }

    /**
     * 获取优惠显示文本
     */
    public String getDiscountText() {
        if (discountValue == null) {
            return "";
        }

        switch (discountType) {
            case percentage:
                return NumberUtil.round(discountValue, 1) + "折";
            case fixed:
                return "减¥" + NumberUtil.round(discountValue, 2);
            case gift:
                return "赠品";
            default:
                return "";
        }
    }

    /**
     * 获取剩余使用次数
     */
    public Integer getRemainingUsage() {
        if (usageLimit == 0) {
            return null; // 无限制
        }
        int remaining = usageLimit - (usedCount != null ? usedCount : 0);
        return Math.max(0, remaining);
    }

    /**
     * 获取状态颜色
     */
    public String getStatusColor() {
        if (!Boolean.TRUE.equals(isActive)) {
            return "gray";
        }
        if (isExpired()) {
            return "red";
        }
        if (!hasUsageLeft()) {
            return "orange";
        }
        return "green";
    }

    /**
     * 获取状态文本
     */
    public String getStatusText() {
        if (!Boolean.TRUE.equals(isActive)) {
            return "已停用";
        }
        if (isExpired()) {
            return "已过期";
        }
        if (!hasUsageLeft()) {
            return "已用完";
        }
        return "进行中";
    }
}