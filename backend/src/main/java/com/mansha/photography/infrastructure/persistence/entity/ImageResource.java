package com.mansha.photography.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import cn.hutool.core.util.StrUtil;

import java.time.LocalDateTime;

/**
 * 图片资源实体类 - L4原子层数据原子
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("image_resources")
public class ImageResource {

    /**
     * 图片资源ID (自增主键)
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 图片类别
     */
    @TableField(typeHandler = com.mansha.photography.web.config.ImageCategoryTypeHandler.class)
    private ImageCategory category;

    /**
     * 小程序中的相对路径
     */
    private String relativePath;

    /**
     * 原始文件名
     */
    private String originalName;

    /**
     * 文件大小(字节)
     */
    private Long fileSize;

    /**
     * 文件类型
     */
    private String mimeType;

    /**
     * 图片描述
     */
    private String description;

    /**
     * 上传时间
     */
    private LocalDateTime uploadTime;

    /**
     * 同步状态
     */
    private SyncStatus syncStatus = SyncStatus.PENDING;

    /**
     * 同步时间
     */
    private LocalDateTime syncTime;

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
     * 图片类别枚举
     */
    public enum ImageCategory {

        SHOP_CAROUSEL("shop_carousel", "店铺轮播图"),
        SHOP_LOGO("shop_logo", "店铺Logo"),
        SERVICE_ICON("service_icon", "服务图标"),
        SERVICE_IMAGE("service_image", "服务图片"),
        USER_AVATAR("user_avatar", "用户头像");

        @EnumValue   // ⭐⭐⭐ 就是这行
        private final String code;

        private final String description;

        ImageCategory(String code, String description) {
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
     * 同步状态枚举
     */
    public enum SyncStatus {
        PENDING("pending", "待同步"),
        SYNCED("synced", "已同步"),
        FAILED("failed", "同步失败");
        @EnumValue   // ⭐⭐⭐ 就是这行
        private final String code;
        private final String description;

        SyncStatus(String code, String description) {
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
     * 检查是否已同步
     */
    public boolean isSynced() {
        return syncStatus == SyncStatus.SYNCED;
    }

    /**
     * 检查是否同步失败
     */
    public boolean isSyncFailed() {
        return syncStatus == SyncStatus.FAILED;
    }

    /**
     * 检查是否启用
     */
    public boolean isEnabled() {
        return Boolean.TRUE.equals(isActive);
    }

    /**
     * 获取文件扩展名
     */
    public String getFileExtension() {
        if (StrUtil.isBlank(originalName)) {
            return "";
        }
        int lastDot = originalName.lastIndexOf('.');
        return lastDot > 0 ? originalName.substring(lastDot + 1).toLowerCase() : "";
    }

    /**
     * 获取文件大小显示文本
     */
    public String getFileSizeText() {
        if (fileSize == null || fileSize == 0) {
            return "0 B";
        }

        String[] units = {"B", "KB", "MB", "GB"};
        double size = fileSize.doubleValue();
        int unitIndex = 0;

        while (size >= 1024 && unitIndex < units.length - 1) {
            size /= 1024;
            unitIndex++;
        }

        return String.format("%.1f %s", size, units[unitIndex]);
    }

    /**
     * 获取同步状态颜色
     */
    public String getSyncStatusColor() {
        switch (syncStatus) {
            case PENDING:
                return "orange";
            case SYNCED:
                return "green";
            case FAILED:
                return "red";
            default:
                return "gray";
        }
    }

    /**
     * 检查是否为图片文件
     */
    public boolean isImageFile() {
        if (StrUtil.isBlank(mimeType)) {
            return false;
        }
        return mimeType.startsWith("image/");
    }

    /**
     * 获取完整的小程序路径
     */
    public String getFullPath() {
        return relativePath != null ? relativePath : "";
    }

    /**
     * 获取显示名称
     */
    public String getDisplayName() {
        return StrUtil.isNotBlank(originalName) ? originalName : "未命名文件";
    }
}