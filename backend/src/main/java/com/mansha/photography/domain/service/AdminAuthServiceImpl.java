package com.mansha.photography.domain.service;

import com.mansha.photography.application.service.AdminAuthService;
import com.mansha.photography.infrastructure.persistence.entity.Admin;
import com.mansha.photography.infrastructure.persistence.mapper.AdminMapper;
import com.mansha.photography.shared.util.JwtUtil;
import com.mansha.photography.application.dto.*;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 管理员认证服务实现 - L3分子层复合功能实现
 * 实现管理员登录、认证、Token管理等业务逻辑
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminAuthServiceImpl implements AdminAuthService {
    
    private final AdminMapper adminMapper;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    
    @Value("${app.jwt.expiration}")
    private Long expiration;
    
    /**
     * 管理员登录
     * @param request 登录请求
     * @return 登录响应（包含Token和用户信息）
     */
    @Override
    @Transactional
    public AdminLoginResponse login(AdminLoginRequest request) {
        log.info("管理员登录请求: 用户名={}", request.getUsername());
        
        // 1. 验证用户名和密码
        Admin admin = adminMapper.selectByUsername(request.getUsername());
        if (admin == null) {
            log.warn("管理员登录失败: 用户名不存在 - {}", request.getUsername());
            throw new IllegalArgumentException("用户名或密码错误");
        }
        
        if (!admin.getIsActive()) {
            log.warn("管理员登录失败: 账户已被禁用 - {}", request.getUsername());
            throw new IllegalArgumentException("账户已被禁用，请联系系统管理员");
        }
        
        if (!passwordEncoder.matches(request.getPassword(), admin.getPassword())) {
            log.warn("管理员登录失败: 密码错误 - {}", request.getUsername());
            throw new IllegalArgumentException("用户名或密码错误");
        }
        
        // 2. 生成Token
        String accessToken = jwtUtil.generateAccessToken(
            admin.getUsername(), 
            admin.getId(), 
            admin.getRole()
        );
        String refreshToken = jwtUtil.generateRefreshToken(
            admin.getUsername(), 
            admin.getId()
        );
        
        // 3. 更新最后登录时间
        LocalDateTime now = LocalDateTime.now();
        adminMapper.updateLastLoginTime(admin.getId(), now);
        admin.setLastLoginAt(now);
        
        // 4. 构建响应
        AdminLoginResponse.AdminUserInfo userInfo = AdminLoginResponse.AdminUserInfo.builder()
            .id(admin.getId())
            .username(admin.getUsername())
            .email(admin.getEmail())
            .realName(admin.getRealName())
            .phone(admin.getPhone())
            .role(admin.getRole())
            .avatar(admin.getAvatar())
            .lastLoginAt(admin.getLastLoginAt())
            .build();
        
        AdminLoginResponse response = AdminLoginResponse.builder()
            .accessToken(accessToken)
            .refreshToken(refreshToken)
            .tokenType("Bearer")
            .expiresIn(expiration / 1000) // 转换为秒
            .user(userInfo)
            .build();
        
        log.info("管理员登录成功: 用户名={}, ID={}", admin.getUsername(), admin.getId());
        return response;
    }
    
    /**
     * 获取管理员信息
     * @param adminId 管理员ID
     * @return 管理员信息
     */
    @Override
    public AdminInfoResponse getAdminInfo(Long adminId) {
        log.debug("获取管理员信息: ID={}", adminId);
        
        Admin admin = adminMapper.selectById(adminId);
        if (admin == null) {
            log.warn("获取管理员信息失败: 管理员不存在 - ID={}", adminId);
            throw new IllegalArgumentException("管理员不存在");
        }
        
        if (!admin.getIsActive()) {
            log.warn("获取管理员信息失败: 账户已被禁用 - ID={}", adminId);
            throw new IllegalArgumentException("账户已被禁用");
        }
        
        AdminInfoResponse response = AdminInfoResponse.builder()
            .id(admin.getId())
            .username(admin.getUsername())
            .email(admin.getEmail())
            .realName(admin.getRealName())
            .phone(admin.getPhone())
            .role(admin.getRole())
            .isActive(admin.getIsActive())
            .avatar(admin.getAvatar())
            .lastLoginAt(admin.getLastLoginAt())
            .createdAt(admin.getCreatedAt())
            .updatedAt(admin.getUpdatedAt())
            .build();
        
        log.debug("获取管理员信息成功: 用户名={}", admin.getUsername());
        return response;
    }
    
    /**
     * 刷新Token
     * @param request Token刷新请求
     * @return 新的Token信息
     */
    @Override
    public TokenRefreshResponse refreshToken(TokenRefreshRequest request) {
        log.debug("刷新Token请求");
        
        try {
            // 1. 验证刷新Token
            if (!jwtUtil.validateToken(request.getRefreshToken(), jwtUtil.getUsernameFromToken(request.getRefreshToken()))) {
                log.warn("刷新Token失败: Token无效");
                throw new IllegalArgumentException("刷新Token无效");
            }
            
            // 2. 从Token中提取用户信息
            String username = jwtUtil.getUsernameFromToken(request.getRefreshToken());
            Long userId = jwtUtil.getUserIdFromToken(request.getRefreshToken());
            String role = jwtUtil.getRoleFromToken(request.getRefreshToken());
            
            // 3. 验证用户是否仍然有效
            Admin admin = adminMapper.selectById(userId);
            if (admin == null || !admin.getIsActive()) {
                log.warn("刷新Token失败: 用户无效或已被禁用 - ID={}", userId);
                throw new IllegalArgumentException("用户无效或已被禁用");
            }
            
            // 4. 生成新的Token
            String newAccessToken = jwtUtil.generateAccessToken(username, userId, role);
            String newRefreshToken = jwtUtil.generateRefreshToken(username, userId);
            
            TokenRefreshResponse response = TokenRefreshResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(expiration / 1000) // 转换为秒
                .build();
            
            log.debug("刷新Token成功: 用户名={}", username);
            return response;
            
        } catch (Exception e) {
            log.error("刷新Token失败: {}", e.getMessage());
            throw new IllegalArgumentException("刷新Token失败: " + e.getMessage());
        }
    }
    
    /**
     * 验证管理员Token
     * @param token JWT Token
     * @return 管理员ID，验证失败返回null
     */
    @Override
    public Long validateToken(String token) {
        try {
            // 先获取用户名来验证Token
            String username = jwtUtil.getUsernameFromToken(token);
            if (jwtUtil.validateToken(token, username)) {
                Long userId = jwtUtil.getUserIdFromToken(token);
                
                // 验证用户是否仍然有效
                Admin admin = adminMapper.selectById(userId);
                if (admin != null && admin.getIsActive()) {
                    return userId;
                }
            }
        } catch (Exception e) {
            log.debug("Token验证失败: {}", e.getMessage());
        }
        
        return null;
    }
    
    /**
     * 管理员登出
     * @param adminId 管理员ID
     * @param token 当前Token
     */
    @Override
    public void logout(Long adminId, String token) {
        log.info("管理员登出: ID={}", adminId);
        
        // 注意: 由于JWT是无状态的，这里只记录登出日志
        // 实际的Token失效需要通过客户端删除Token或使用Token黑名单机制
        // 在简单实现中，我们只记录登出操作
        
        Admin admin = adminMapper.selectById(adminId);
        if (admin != null) {
            log.info("管理员登出成功: 用户名={}, ID={}", admin.getUsername(), adminId);
        }
    }
    
    /**
     * 检查管理员是否存在
     * @param username 用户名
     * @return 是否存在
     */
    @Override
    public boolean existsByUsername(String username) {
        return adminMapper.existsByUsername(username);
    }
    
    /**
     * 检查邮箱是否存在
     * @param email 邮箱地址
     * @return 是否存在
     */
    @Override
    public boolean existsByEmail(String email) {
        return adminMapper.existsByEmail(email);
    }
}