package com.mansha.photography.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import cn.hutool.core.date.DateUtil;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 预约实体类 - L4原子层数据原子
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("appointments")
public class Appointment {

    /**
     * 预约ID (自增主键)
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 预约号
     */
    private String appointmentNo;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 店铺ID
     */
    private Long shopId;

    /**
     * 关联订单ID
     */
    private Long orderId;

    /**
     * 服务类型
     */
    private String serviceType;

    /**
     * 预约时间
     */
    private LocalDateTime appointmentTime;

    /**
     * 预约时长(分钟)
     */
    private Integer duration = 60;

    /**
     * 预约状态
     */
    private AppointmentStatus status = AppointmentStatus.PENDING;

    /**
     * 客户姓名
     */
    private String customerName;

    /**
     * 客户手机
     */
    private String customerPhone;

    /**
     * 预约备注
     */
    private String notes;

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
     * 预约状态枚举
     */
    public enum AppointmentStatus {
        PENDING("pending", "待确认"),
        CONFIRMED("confirmed", "已确认"),
        COMPLETED("completed", "已完成"),
        CANCELLED("cancelled", "已取消");

        private final String code;
        private final String description;

        AppointmentStatus(String code, String description) {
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
     * 检查预约是否可以确认
     */
    public boolean canConfirm() {
        return status == AppointmentStatus.PENDING;
    }

    /**
     * 检查预约是否可以取消
     */
    public boolean canCancel() {
        return status == AppointmentStatus.PENDING || status == AppointmentStatus.CONFIRMED;
    }

    /**
     * 检查预约是否可以完成
     */
    public boolean canComplete() {
        return status == AppointmentStatus.CONFIRMED;
    }

    /**
     * 检查预约是否已过期
     */
    public boolean isExpired() {
        if (appointmentTime == null) {
            return false;
        }
        return appointmentTime.isBefore(LocalDateTime.now()) && 
               status == AppointmentStatus.PENDING;
    }

    /**
     * 获取预约时间显示文本
     */
    public String getAppointmentTimeText() {
        if (appointmentTime == null) {
            return "";
        }
        return appointmentTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    /**
     * 获取预约日期
     */
    public String getAppointmentDate() {
        if (appointmentTime == null) {
            return "";
        }
        return appointmentTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    /**
     * 获取预约时间
     */
    public String getAppointmentTimeOnly() {
        if (appointmentTime == null) {
            return "";
        }
        return appointmentTime.format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    /**
     * 获取结束时间
     */
    public LocalDateTime getEndTime() {
        if (appointmentTime == null || duration == null) {
            return appointmentTime;
        }
        return appointmentTime.plusMinutes(duration);
    }

    /**
     * 获取状态颜色
     */
    public String getStatusColor() {
        switch (status) {
            case PENDING:
                return "orange";
            case CONFIRMED:
                return "blue";
            case COMPLETED:
                return "green";
            case CANCELLED:
                return "gray";
            default:
                return "gray";
        }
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
     * 脱敏显示手机号
     */
    public String getMaskedPhone() {
        if (customerPhone == null || customerPhone.length() < 7) {
            return customerPhone;
        }
        return customerPhone.substring(0, 3) + "****" + customerPhone.substring(customerPhone.length() - 4);
    }
}