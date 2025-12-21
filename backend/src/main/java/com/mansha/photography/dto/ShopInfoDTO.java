package com.mansha.photography.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 店铺信息DTO
 */
@Data
public class ShopInfoDTO {
    private String id;
    private String name;
    private List<String> tags;
    private String address;
    private String guide;
    private String parking;
    private CoordinatesDTO coordinates;
    private String notice;
    private String businessHours;
    private List<String> images;

    @Data
    public static class CoordinatesDTO {
        private BigDecimal latitude;
        private BigDecimal longitude;
    }
}