package com.mansha.photography.application.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 店铺信息传输对象 - L2协调层API文档
 * 
 * @author Kiro
 * @since 2025-01-05
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShopInfoDTO {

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
}