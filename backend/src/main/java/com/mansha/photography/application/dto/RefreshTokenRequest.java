package com.mansha.photography.application.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

/**
 * 刷新Token请求DTO - L2协调层API文档
 * 
 * @author Kiro
 * @since 2026-01-06
 */
@Data
public class RefreshTokenRequest {

    /** 刷新Token */
    @NotBlank(message = "刷新Token不能为空")
    private String refreshToken;
}