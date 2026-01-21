package com.mansha.photography.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import cn.hutool.core.util.NumberUtil;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 服务项目实体类 - L4原子层数据原子
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("service_items")
public class ServiceItem {

    /**
     * 服务项目ID (自增主键)
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 服务名称
     */
    private String name;

    /**
     * 服务描述
     */
    private String description;

    /**
     * 价格
     */
    private BigDecimal price;

    /**
     * 原价
     */
    private BigDecimal originalPrice;

    /**
     * 服务时长(分钟)
     */
    private Integer duration;

    /**
     * 服务图片URL
     */
    private String imageUrl;

    /**
     * 有效时间
     */
    private String validTime;

    /**
     * 排序
     */
    private Integer sortOrder = 0;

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
     * 检查服务是否启用
     */
    public boolean isEnabled() {
        return Boolean.TRUE.equals(isActive);
    }

    /**
     * 检查是否有优惠
     */
    public boolean hasDiscount() {
        return originalPrice != null && price != null && 
               originalPrice.compareTo(price) > 0;
    }

    /**
     * 获取折扣率
     */
    public BigDecimal getDiscountRate() {
        if (!hasDiscount()) {
            return BigDecimal.ZERO;
        }
        BigDecimal discount = originalPrice.subtract(price);
        return discount.divide(originalPrice, 4, BigDecimal.ROUND_HALF_UP)
                      .multiply(new BigDecimal("100"));
    }

    /**
     * 获取价格显示文本
     */
    public String getPriceText() {
        if (price == null) {
            return "¥0.00";
        }
        return "¥" + NumberUtil.round(price, 2).toString();
    }

    /**
     * 获取原价显示文本
     */
    public String getOriginalPriceText() {
        if (originalPrice == null) {
            return "";
        }
        return "¥" + NumberUtil.round(originalPrice, 2).toString();
    }

    /**
     * 获取时长显示文本
     */
    public String getDurationText() {
        if (duration == null) {
            return "";
        }
        
        if (duration >= 60) {
            int hours = duration / 60;
            int minutes = duration % 60;
            if (minutes == 0) {
                return hours + "小时";
            } else {
                return hours + "小时" + minutes + "分钟";
            }
        } else {
            return duration + "分钟";
        }
    }

    /**
     * 获取显示名称
     */
    public String getDisplayName() {
        return name != null ? name : "未命名服务";
    }
}