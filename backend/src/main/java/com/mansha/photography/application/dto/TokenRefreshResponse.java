package com.mansha.photography.application.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

/**
 * Token刷新响应DTO - L2协调层API文档
 * 定义Token刷新接口的响应数据结构
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TokenRefreshResponse {
    
    /**
     * 新的访问Token
     */
    private String accessToken;
    
    /**
     * 新的刷新Token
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
}