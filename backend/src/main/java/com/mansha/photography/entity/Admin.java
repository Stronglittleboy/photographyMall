package com.mansha.photography.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * 管理员实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("admins")
public class Admin {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String username;
    
    private String password;
    
    private String email;
    
    @TableField("real_name")
    private String realName;
    
    private String phone;
    
    private String role = "admin";
    
    @TableField("is_active")
    private Boolean isActive = true;
    
    private String avatar;
    
    @TableField("last_login_time")
    private LocalDateTime lastLoginAt;
    
    /**
     * 软删除时间 - 使用TIMESTAMP类型
     */
    @TableLogic(value = "NULL", delval = "now()")
    @TableField("deleted_at")
    private LocalDateTime deletedAt;
    
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(value = "created_by", fill = FieldFill.INSERT)
    private Long createdBy;
    
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    @TableField(value = "updated_by", fill = FieldFill.INSERT_UPDATE)
    private Long updatedBy;
}