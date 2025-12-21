package com.mansha.photography.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;
import cn.hutool.core.util.StrUtil;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 店铺信息实体类
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("shops")
public class Shop {

    /**
     * 店铺ID (自增主键)
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 店铺名称
     */
    private String name;

    /**
     * 拍摄标签 (JSON数组)
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> tags;

    /**
     * 店铺地址
     */
    private String address;

    /**
     * 到店指引
     */
    private String guide;

    /**
     * 停车信息
     */
    private String parking;

    /**
     * 纬度
     */
    private BigDecimal latitude;

    /**
     * 经度
     */
    private BigDecimal longitude;

    /**
     * 店铺公告
     */
    private String notice;

    /**
     * 营业时间
     */
    private String businessHours;

    /**
     * 轮播图片URLs (JSON数组)
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> images;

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
     * 检查店铺信息是否完整
     */
    public boolean isComplete() {
        return StrUtil.isNotBlank(name) && 
               StrUtil.isNotBlank(address) && 
               StrUtil.isNotBlank(businessHours);
    }

    /**
     * 获取坐标信息
     */
    public String getCoordinatesText() {
        if (latitude != null && longitude != null) {
            return String.format("%.6f,%.6f", latitude, longitude);
        }
        return "";
    }

    /**
     * 检查是否有轮播图
     */
    public boolean hasImages() {
        return images != null && !images.isEmpty();
    }

    /**
     * 获取标签文本
     */
    public String getTagsText() {
        if (tags != null && !tags.isEmpty()) {
            return String.join("、", tags);
        }
        return "";
    }
}