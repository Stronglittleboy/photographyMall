package com.mansha.photography.application.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

/**
 * 小红书登录请求DTO - L2协调层API文档
 * 
 * @author Kiro
 * @since 2026-01-06
 */
@Data
public class XhsLoginRequest {

    /** 小红书授权码 */
    @NotBlank(message = "授权码不能为空")
    private String code;

    /** 小红书OpenID（可选，开发阶段可以为空） */
    private String openId;

    /** 用户昵称 */
    private String nickName;

    /** 用户头像URL */
    private String avatarUrl;

    /** 用户性别：0-未知，1-男，2-女 */
    private Integer gender;

    /** 用户所在城市 */
    private String city;

    /** 用户所在省份 */
    private String province;

    /** 用户所在国家 */
    private String country;
}