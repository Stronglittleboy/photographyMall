package com.mansha.photography.application.service;

import com.mansha.photography.application.dto.AdminLoginRequest;
import com.mansha.photography.application.dto.AdminLoginResponse;
import com.mansha.photography.application.dto.AdminInfoResponse;
import com.mansha.photography.application.dto.TokenRefreshRequest;
import com.mansha.photography.application.dto.TokenRefreshResponse;

/**
 * 管理员认证服务接口 - L3分子层业务组件组装
 * 提供管理员登录、认证、Token管理等复合功能
 * 
 * @author Kiro
 * @since 2024-12-20
 */
public interface AdminAuthService {
    
    /**
     * 管理员登录
     * @param request 登录请求
     * @return 登录响应（包含Token和用户信息）
     */
    AdminLoginResponse login(AdminLoginRequest request);
    
    /**
     * 获取管理员信息
     * @param adminId 管理员ID
     * @return 管理员信息
     */
    AdminInfoResponse getAdminInfo(Long adminId);
    
    /**
     * 刷新Token
     * @param request Token刷新请求
     * @return 新的Token信息
     */
    TokenRefreshResponse refreshToken(TokenRefreshRequest request);
    
    /**
     * 验证管理员Token
     * @param token JWT Token
     * @return 管理员ID，验证失败返回null
     */
    Long validateToken(String token);
    
    /**
     * 管理员登出
     * @param adminId 管理员ID
     * @param token 当前Token
     */
    void logout(Long adminId, String token);
    
    /**
     * 检查管理员是否存在
     * @param username 用户名
     * @return 是否存在
     */
    boolean existsByUsername(String username);
    
    /**
     * 检查邮箱是否存在
     * @param email 邮箱地址
     * @return 是否存在
     */
    boolean existsByEmail(String email);
}