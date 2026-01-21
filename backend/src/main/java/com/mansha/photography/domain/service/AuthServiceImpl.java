package com.mansha.photography.domain.service;

import com.mansha.photography.application.dto.LoginResponse;
import com.mansha.photography.application.dto.XhsLoginRequest;
import com.mansha.photography.infrastructure.persistence.entity.User;
import com.mansha.photography.application.service.AuthService;
import com.mansha.photography.application.service.UserService;
import com.mansha.photography.shared.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证服务实现类
 * 
 * 实现用户认证的核心业务逻辑，包括小红书登录集成、JWT Token管理等
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {
    
    private final UserService userService;
    private final JwtUtil jwtUtil;
    
    @Value("${app.xhs.app-id}")
    private String xhsAppId;
    
    @Value("${app.xhs.app-secret}")
    private String xhsAppSecret;
    
    @Value("${app.jwt.expiration}")
    private Long jwtExpiration;
    
    /**
     * 小红书登录
     * 
     * 处理小红书小程序用户登录流程：
     * 1. 验证授权码（如果提供）
     * 2. 查找或创建用户
     * 3. 生成JWT Token
     * 4. 返回登录响应
     */
    @Override
    @Transactional
    public LoginResponse xhsLogin(XhsLoginRequest loginRequest) {
        log.info("处理小红书登录请求: openId={}, nickName={}", 
                loginRequest.getOpenId(), loginRequest.getNickName());
        
        try {
            // 1. 验证授权码（如果提供）
            if (StrUtil.isNotBlank(loginRequest.getCode())) {
                boolean isValidAuthCode = validateXhsAuthCode(
                    loginRequest.getCode(), 
                    loginRequest.getOpenId()
                );
                if (!isValidAuthCode) {
                    throw new RuntimeException("小红书授权验证失败");
                }
            }
            
            // 2. 查找现有用户或根据code获取openId
            String openId = loginRequest.getOpenId();
            if (StrUtil.isBlank(openId) && StrUtil.isNotBlank(loginRequest.getCode())) {
                // 如果没有openId但有code，可以通过code获取openId（模拟）
                openId = "xhs_" + loginRequest.getCode().hashCode();
                log.debug("根据code生成openId: {}", openId);
            }
            
            if (StrUtil.isBlank(openId)) {
                throw new RuntimeException("缺少用户标识信息");
            }
            
            User existingUser = userService.getUserByOpenId(openId);
            boolean isNewUser = (existingUser == null);
            
            // 3. 创建或更新用户信息
            User user;
            if (isNewUser) {
                user = new User();
                user.setXhsOpenId(openId);
                user.setNickName(loginRequest.getNickName());
                user.setAvatarUrl(loginRequest.getAvatarUrl());
                user.setGender(loginRequest.getGender());
                user.setCity(loginRequest.getCity());
                user.setProvince(loginRequest.getProvince());
                user.setCountry(loginRequest.getCountry());
            } else {
                user = existingUser;
                // 更新用户信息
                if (StrUtil.isNotBlank(loginRequest.getNickName())) {
                    user.setNickName(loginRequest.getNickName());
                }
                if (StrUtil.isNotBlank(loginRequest.getAvatarUrl())) {
                    user.setAvatarUrl(loginRequest.getAvatarUrl());
                }
            }
            
            User savedUser = userService.createOrUpdateUser(user);
            
            // 4. 生成JWT Token
            String accessToken = jwtUtil.generateAccessToken(
                savedUser.getXhsOpenId(), 
                savedUser.getId(), 
                "USER"
            );
            
            String refreshToken = jwtUtil.generateRefreshToken(
                savedUser.getXhsOpenId(), 
                savedUser.getId()
            );
            
            // 5. 构建登录响应
            LoginResponse response = LoginResponse.builder()
                    .userId(savedUser.getId())
                    .nickName(savedUser.getNickName())
                    .avatarUrl(savedUser.getAvatarUrl())
                    .phone(savedUser.getPhone())
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .expiresAt(System.currentTimeMillis() + jwtExpiration)
                    .isNewUser(isNewUser)
                    .role("USER")
                    .build();
            
            log.info("小红书登录成功: userId={}, isNewUser={}", 
                    savedUser.getId(), isNewUser);
            
            return response;
            
        } catch (Exception e) {
            log.error("小红书登录失败: code={}", loginRequest.getCode(), e);
            throw new RuntimeException("登录失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 刷新访问Token
     * 
     * 使用刷新Token生成新的访问Token：
     * 1. 验证刷新Token有效性
     * 2. 获取用户信息
     * 3. 生成新的访问Token
     * 4. 返回新的登录响应
     */
    @Override
    @Transactional
    public LoginResponse refreshAccessToken(String refreshToken) {
        log.info("处理Token刷新请求");
        
        try {
            // 1. 验证刷新Token
            if (jwtUtil.isTokenExpired(refreshToken)) {
                throw new RuntimeException("刷新Token已过期，请重新登录");
            }
            
            String tokenType = jwtUtil.getTokenTypeFromToken(refreshToken);
            if (!"refresh".equals(tokenType)) {
                throw new RuntimeException("无效的刷新Token类型");
            }
            
            // 2. 从Token中获取用户信息
            Long userId = jwtUtil.getUserIdFromToken(refreshToken);
            String openId = jwtUtil.getUsernameFromToken(refreshToken);
            
            // 3. 验证用户是否存在
            User user = userService.getById(userId);
            if (user == null || !openId.equals(user.getXhsOpenId())) {
                throw new RuntimeException("用户信息不匹配，请重新登录");
            }
            
            // 4. 生成新的访问Token
            String newAccessToken = jwtUtil.generateAccessToken(
                user.getXhsOpenId(), 
                user.getId(), 
                "USER"
            );
            
            // 5. 构建刷新响应
            LoginResponse response = LoginResponse.builder()
                    .userId(user.getId())
                    .nickName(user.getNickName())
                    .avatarUrl(user.getAvatarUrl())
                    .phone(user.getPhone())
                    .accessToken(newAccessToken)
                    .refreshToken(refreshToken) // 保持原刷新Token
                    .expiresAt(System.currentTimeMillis() + jwtExpiration)
                    .isNewUser(false)
                    .role("USER")
                    .build();
            
            log.info("Token刷新成功: userId={}", userId);
            return response;
            
        } catch (Exception e) {
            log.error("Token刷新失败", e);
            throw new RuntimeException("Token刷新失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 验证小红书授权码
     * 
     * 模拟调用小红书API验证授权码的有效性
     * 在实际项目中，这里应该调用小红书的官方API
     */
    @Override
    public boolean validateXhsAuthCode(String authCode, String openId) {
        log.debug("验证小红书授权码: authCode={}, openId={}", authCode, openId);
        
        try {
            // 模拟验证逻辑
            // 在实际项目中，这里应该调用小红书API进行验证
            // 例如：POST https://api.xiaohongshu.com/oauth/token
            
            if (StrUtil.isBlank(authCode) || StrUtil.isBlank(openId)) {
                return false;
            }
            
            // 模拟API调用（实际项目中替换为真实API）
            Map<String, Object> params = new HashMap<>();
            params.put("app_id", xhsAppId);
            params.put("app_secret", xhsAppSecret);
            params.put("auth_code", authCode);
            params.put("open_id", openId);
            
            // 这里应该是真实的小红书API调用
            // String response = HttpUtil.post("https://api.xiaohongshu.com/oauth/validate", params);
            // 目前返回true表示验证通过（开发阶段）
            
            log.debug("小红书授权码验证通过: openId={}", openId);
            return true;
            
        } catch (Exception e) {
            log.error("小红书授权码验证失败: authCode={}, openId={}", authCode, openId, e);
            return false;
        }
    }
    
    /**
     * 用户登出
     * 
     * 处理用户登出逻辑，清理相关缓存
     */
    @Override
    @Transactional
    @CacheEvict(value = "users", key = "'openid:' + #user.xhsOpenId")
    public boolean logout(Long userId) {
        log.info("处理用户登出: userId={}", userId);
        
        try {
            // 在实际项目中，可以在这里：
            // 1. 将Token加入黑名单
            // 2. 清理用户相关缓存
            // 3. 记录登出日志
            
            User user = userService.getById(userId);
            if (user != null) {
                log.info("用户登出成功: userId={}, nickName={}", userId, user.getNickName());
                return true;
            }
            
            return false;
            
        } catch (Exception e) {
            log.error("用户登出失败: userId={}", userId, e);
            return false;
        }
    }
}