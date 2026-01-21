package com.mansha.photography.application.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

// 注意: 当前项目未包含Jakarta Validation依赖，暂时移除验证注解
// import jakarta.validation.constraints.NotBlank;
// import jakarta.validation.constraints.Size;

/**
 * 管理员登录请求DTO - L2协调层API文档
 * 定义管理员登录接口的请求数据结构
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminLoginRequest {
    
    /**
     * 用户名
     */
    // @NotBlank(message = "用户名不能为空")
    // @Size(min = 3, max = 50, message = "用户名长度必须在3-50个字符之间")
    private String username;
    
    /**
     * 密码
     */
    // @NotBlank(message = "密码不能为空")
    // @Size(min = 6, max = 100, message = "密码长度必须在6-100个字符之间")
    private String password;
    
    /**
     * 记住我（可选）
     */
    private Boolean rememberMe = false;
}