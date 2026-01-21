package com.mansha.photography.application.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * 管理员登录响应DTO - L2协调层API文档
 * 定义管理员登录接口的响应数据结构
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminLoginResponse {
    
    /**
     * 访问Token
     */
    private String accessToken;
    
    /**
     * 刷新Token
     */
    private String refreshToken;
    
    /**
     * Token类型
     */
    private String tokenType = "Bearer";
    
    /**
     * 访问Token过期时间（秒）
     */
    private Long expiresIn;
    
    /**
     * 管理员用户信息
     */
    private AdminUserInfo user;
    
    /**
     * 管理员用户信息内部类
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AdminUserInfo {
        
        /**
         * 管理员ID
         */
        private Long id;
        
        /**
         * 用户名
         */
        private String username;
        
        /**
         * 邮箱
         */
        private String email;
        
        /**
         * 真实姓名
         */
        private String realName;
        
        /**
         * 手机号
         */
        private String phone;
        
        /**
         * 角色
         */
        private String role;
        
        /**
         * 头像
         */
        private String avatar;
        
        /**
         * 最后登录时间
         */
        private LocalDateTime lastLoginAt;
    }
}