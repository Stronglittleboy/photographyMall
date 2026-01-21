package com.mansha.photography.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 店铺信息实体类 - L4原子层数据原子
 * 纯粹的数据库实体，只负责数据持久化，不包含业务逻辑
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
     * 拍摄标签 (逗号分隔的字符串)
     */
    private String tags;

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
     * 轮播图片URLs (逗号分隔的字符串)
     */
    private String images;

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
}