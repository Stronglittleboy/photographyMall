package com.mansha.photography.domain.model;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import cn.hutool.core.util.StrUtil;

import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;

/**
 * 店铺领域模型 - L3分子层业务实体
 * 包含业务逻辑和验证规则
 * 
 * @author Kiro
 * @since 2025-01-05
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShopDomain {

    /**
     * 店铺ID
     */
    private Long id;

    /**
     * 店铺名称
     */
    private String name;

    /**
     * 拍摄标签列表
     */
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
     * 轮播图片URLs列表
     */
    private List<String> images;

    /**
     * 业务逻辑：检查店铺信息是否完整
     */
    public boolean isComplete() {
        return StrUtil.isNotBlank(name) && 
               StrUtil.isNotBlank(address) && 
               StrUtil.isNotBlank(businessHours);
    }

    /**
     * 业务逻辑：获取坐标信息
     */
    public String getCoordinatesText() {
        if (latitude != null && longitude != null) {
            return String.format("%.6f,%.6f", latitude, longitude);
        }
        return "";
    }

    /**
     * 业务逻辑：检查是否有轮播图
     */
    public boolean hasImages() {
        return images != null && !images.isEmpty();
    }

    /**
     * 业务逻辑：获取标签文本
     */
    public String getTagsText() {
        if (tags != null && !tags.isEmpty()) {
            return String.join("、", tags);
        }
        return "";
    }

    /**
     * 业务逻辑：验证坐标范围
     */
    public boolean isValidCoordinates() {
        if (latitude == null || longitude == null) {
            return true; // 允许为空
        }
        
        return latitude.compareTo(new BigDecimal("-90")) >= 0 && 
               latitude.compareTo(new BigDecimal("90")) <= 0 &&
               longitude.compareTo(new BigDecimal("-180")) >= 0 && 
               longitude.compareTo(new BigDecimal("180")) <= 0;
    }

    /**
     * 业务逻辑：验证营业时间格式
     */
    public boolean isValidBusinessHours() {
        if (StrUtil.isBlank(businessHours)) {
            return false;
        }
        
        String trimmed = businessHours.trim();
        
        // 支持"全天营业"、"24小时营业"等特殊格式
        if ("全天营业".equals(trimmed) || "24小时营业".equals(trimmed) || "24小时".equals(trimmed)) {
            return true;
        }
        
        // 支持标准格式：HH:mm-HH:mm
        if (trimmed.matches("^\\d{2}:\\d{2}-\\d{2}:\\d{2}$")) {
            return true;
        }
        
        // 支持更灵活的格式：H:mm-H:mm 或 HH:mm - HH:mm
        return trimmed.matches("^\\d{1,2}:\\d{2}\\s*-\\s*\\d{1,2}:\\d{2}$");
    }

    /**
     * 业务逻辑：验证轮播图数量
     */
    public boolean isValidImageCount() {
        return images == null || images.size() <= 10;
    }
}