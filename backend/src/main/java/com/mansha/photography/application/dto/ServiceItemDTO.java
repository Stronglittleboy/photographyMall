package com.mansha.photography.application.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 服务项目DTO
 */
@Data
public class ServiceItemDTO {
    private String id;
    private String name;
    private String description;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private String discountRate;
    private Integer duration;
    private String imageUrl;
    private String validTime;
    private String categoryId;
    private String categoryName;
}