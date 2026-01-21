package com.mansha.photography.application.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

// 注意: 当前项目未包含Jakarta Validation依赖，暂时移除验证注解
// import jakarta.validation.constraints.NotBlank;

/**
 * Token刷新请求DTO - L2协调层API文档
 * 定义Token刷新接口的请求数据结构
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TokenRefreshRequest {
    
    /**
     * 刷新Token
     */
    // @NotBlank(message = "刷新Token不能为空")
    private String refreshToken;
}