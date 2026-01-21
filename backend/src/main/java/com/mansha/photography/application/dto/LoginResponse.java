package com.mansha.photography.application.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 登录响应DTO - L2协调层API文档
 * 
 * @author Kiro
 * @since 2026-01-06
 */
@Data
@Builder
public class LoginResponse {

    /** 用户ID */
    private Long userId;

    /** 用户昵称 */
    private String nickName;

    /** 用户头像URL */
    private String avatarUrl;

    /** 用户手机号 */
    private String phone;

    /** 访问Token */
    private String accessToken;

    /** 刷新Token */
    private String refreshToken;

    /** Token过期时间（毫秒时间戳） */
    private Long expiresAt;

    /** 是否为新用户 */
    private Boolean isNewUser;

    /** 用户角色 */
    private String role;
}