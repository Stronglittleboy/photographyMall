package com.mansha.photography.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 用户反馈实体类 - L4原子层数据原子
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("user_feedback")
public class UserFeedback {

    /**
     * 反馈ID (自增主键)
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 反馈类型
     */
    private FeedbackType type;

    /**
     * 反馈内容
     */
    private String content;

    /**
     * 联系方式
     */
    private String contactInfo;

    /**
     * 处理状态
     */
    private FeedbackStatus status = FeedbackStatus.PENDING;

    /**
     * 管理员回复
     */
    private String adminReply;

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
     * 反馈类型枚举
     */
    public enum FeedbackType {
        COMPLAINT("complaint", "投诉"),
        SUGGESTION("suggestion", "建议"),
        PRAISE("praise", "表扬"),
        OTHER("other", "其他");

        private final String code;
        private final String description;

        FeedbackType(String code, String description) {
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
     * 处理状态枚举
     */
    public enum FeedbackStatus {
        PENDING("pending", "待处理"),
        PROCESSING("processing", "处理中"),
        RESOLVED("resolved", "已解决"),
        CLOSED("closed", "已关闭");

        private final String code;
        private final String description;

        FeedbackStatus(String code, String description) {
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
     * 检查是否已处理
     */
    public boolean isProcessed() {
        return status == FeedbackStatus.RESOLVED || status == FeedbackStatus.CLOSED;
    }

    /**
     * 检查是否可以回复
     */
    public boolean canReply() {
        return status == FeedbackStatus.PENDING || status == FeedbackStatus.PROCESSING;
    }

    /**
     * 检查是否有管理员回复
     */
    public boolean hasAdminReply() {
        return adminReply != null && !adminReply.trim().isEmpty();
    }

    /**
     * 获取状态颜色
     */
    public String getStatusColor() {
        switch (status) {
            case PENDING:
                return "orange";
            case PROCESSING:
                return "blue";
            case RESOLVED:
                return "green";
            case CLOSED:
                return "gray";
            default:
                return "gray";
        }
    }

    /**
     * 获取类型颜色
     */
    public String getTypeColor() {
        switch (type) {
            case COMPLAINT:
                return "red";
            case SUGGESTION:
                return "blue";
            case PRAISE:
                return "green";
            case OTHER:
                return "gray";
            default:
                return "gray";
        }
    }

    /**
     * 获取优先级
     */
    public int getPriority() {
        switch (type) {
            case COMPLAINT:
                return 1; // 最高优先级
            case SUGGESTION:
                return 2;
            case OTHER:
                return 3;
            case PRAISE:
                return 4; // 最低优先级
            default:
                return 3;
        }
    }

    /**
     * 脱敏显示联系方式
     */
    public String getMaskedContactInfo() {
        if (contactInfo == null || contactInfo.length() < 7) {
            return contactInfo;
        }
        
        // 如果是手机号格式
        if (contactInfo.matches("\\d{11}")) {
            return contactInfo.substring(0, 3) + "****" + contactInfo.substring(7);
        }
        
        // 如果是邮箱格式
        if (contactInfo.contains("@")) {
            String[] parts = contactInfo.split("@");
            if (parts[0].length() > 2) {
                return parts[0].substring(0, 2) + "***@" + parts[1];
            }
        }
        
        return contactInfo;
    }
}