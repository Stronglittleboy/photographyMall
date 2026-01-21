package com.mansha.photography.application.converter;

import com.mansha.photography.application.dto.ShopInfoDTO;
import com.mansha.photography.domain.model.ShopDomain;
import com.mansha.photography.infrastructure.persistence.entity.Shop;
import cn.hutool.core.util.StrUtil;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;

/**
 * 店铺数据转换器 - L2协调层数据转换
 * 负责不同层级之间的数据转换
 * 
 * @author Kiro
 * @since 2025-01-05
 */
public class ShopConverter {

    /**
     * 数据库实体转领域模型
     */
    public static ShopDomain entityToDomain(Shop entity) {
        if (entity == null) {
            return null;
        }

        return ShopDomain.builder()
                .id(entity.getId())
                .name(entity.getName())
                .tags(parseStringToList(entity.getTags()))
                .address(entity.getAddress())
                .guide(entity.getGuide())
                .parking(entity.getParking())
                .latitude(entity.getLatitude())
                .longitude(entity.getLongitude())
                .notice(entity.getNotice())
                .businessHours(entity.getBusinessHours())
                .images(parseStringToList(entity.getImages()))
                .build();
    }

    /**
     * 领域模型转数据库实体
     */
    public static Shop domainToEntity(ShopDomain domain) {
        if (domain == null) {
            return null;
        }

        Shop entity = new Shop();
        entity.setId(domain.getId());
        entity.setName(domain.getName());
        entity.setTags(parseListToString(domain.getTags()));
        entity.setAddress(domain.getAddress());
        entity.setGuide(domain.getGuide());
        entity.setParking(domain.getParking());
        entity.setLatitude(domain.getLatitude());
        entity.setLongitude(domain.getLongitude());
        entity.setNotice(domain.getNotice());
        entity.setBusinessHours(domain.getBusinessHours());
        entity.setImages(parseListToString(domain.getImages()));
        
        return entity;
    }

    /**
     * 领域模型转DTO
     */
    public static ShopInfoDTO domainToDTO(ShopDomain domain) {
        if (domain == null) {
            return null;
        }

        return ShopInfoDTO.builder()
                .id(domain.getId())
                .name(domain.getName())
                .tags(domain.getTags())
                .address(domain.getAddress())
                .guide(domain.getGuide())
                .parking(domain.getParking())
                .latitude(domain.getLatitude())
                .longitude(domain.getLongitude())
                .notice(domain.getNotice())
                .businessHours(domain.getBusinessHours())
                .images(domain.getImages())
                .build();
    }

    /**
     * DTO转领域模型
     */
    public static ShopDomain dtoToDomain(ShopInfoDTO dto) {
        if (dto == null) {
            return null;
        }

        return ShopDomain.builder()
                .id(dto.getId())
                .name(dto.getName())
                .tags(dto.getTags())
                .address(dto.getAddress())
                .guide(dto.getGuide())
                .parking(dto.getParking())
                .latitude(dto.getLatitude())
                .longitude(dto.getLongitude())
                .notice(dto.getNotice())
                .businessHours(dto.getBusinessHours())
                .images(dto.getImages())
                .build();
    }

    /**
     * 数据库实体直接转DTO（用于简单查询）
     */
    public static ShopInfoDTO entityToDTO(Shop entity) {
        return domainToDTO(entityToDomain(entity));
    }

    /**
     * 解析逗号分隔字符串为列表
     */
    private static List<String> parseStringToList(String str) {
        if (StrUtil.isBlank(str)) {
            return new ArrayList<>();
        }
        return Arrays.asList(str.split(","));
    }

    /**
     * 解析列表为逗号分隔字符串
     */
    private static String parseListToString(List<String> list) {
        if (list == null || list.isEmpty()) {
            return null;
        }
        return String.join(",", list);
    }
}