package com.mansha.photography.application.service;

import com.mansha.photography.application.dto.LoginResponse;
import com.mansha.photography.application.dto.XhsLoginRequest;

/**
 * 认证服务接口
 * 
 * 提供用户认证相关的核心业务逻辑
 * 
 * @author Kiro
 * @since 2024-12-20
 */
public interface AuthService {
    
    /**
     * 小红书登录
     * 
     * 处理小红书小程序用户登录，包括用户信息验证、创建或更新用户、生成Token等
     * 
     * @param loginRequest 登录请求信息
     * @return 登录响应信息（包含Token和用户信息）
     */
    LoginResponse xhsLogin(XhsLoginRequest loginRequest);
    
    /**
     * 刷新访问Token
     * 
     * 使用刷新Token获取新的访问Token，延长用户登录状态
     * 
     * @param refreshToken 刷新Token
     * @return 新的登录响应信息
     */
    LoginResponse refreshAccessToken(String refreshToken);
    
    /**
     * 验证小红书授权码
     * 
     * 调用小红书API验证授权码的有效性（模拟实现）
     * 
     * @param authCode 授权码
     * @param openId OpenID
     * @return 验证结果
     */
    boolean validateXhsAuthCode(String authCode, String openId);
    
    /**
     * 登出
     * 
     * 处理用户登出逻辑，清理相关缓存
     * 
     * @param userId 用户ID
     * @return 登出结果
     */
    boolean logout(Long userId);
}