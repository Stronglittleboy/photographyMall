package com.mansha.photography.application.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.mansha.photography.infrastructure.persistence.entity.Admin;
import com.mansha.photography.infrastructure.persistence.mapper.AdminMapper;
import com.mansha.photography.shared.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 管理员服务层
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {
    
    private final AdminMapper adminMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    
    /**
     * 管理员登录
     */
    @Transactional
    public Map<String, Object> login(String username, String password) {
        log.debug("管理员登录尝试: {}", username);
        
        // 查找管理员
        QueryWrapper<Admin> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username).eq("is_active", true);
        Admin admin = adminMapper.selectOne(queryWrapper);
        
        if (admin == null) {
            log.warn("管理员不存在或已禁用: {}", username);
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 验证密码
        if (!passwordEncoder.matches(password, admin.getPassword())) {
            log.warn("管理员密码错误: {}", username);
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 更新最后登录时间
        admin.setLastLoginAt(LocalDateTime.now());
        adminMapper.updateById(admin);
        
        // 生成Token
        String accessToken = jwtUtil.generateAccessToken(admin.getUsername(), admin.getId(), admin.getRole());
        String refreshToken = jwtUtil.generateRefreshToken(admin.getUsername(), admin.getId());
        
        Map<String, Object> result = new HashMap<>();
        result.put("accessToken", accessToken);
        result.put("refreshToken", refreshToken);
        result.put("user", buildUserInfo(admin));
        
        log.info("管理员登录成功: {}", username);
        return result;
    }
    
    /**
     * 刷新Token
     */
    public Map<String, Object> refreshToken(String refreshToken) {
        try {
            // 验证Refresh Token
            if (jwtUtil.isTokenExpired(refreshToken)) {
                throw new RuntimeException("Refresh Token已过期");
            }
            
            String tokenType = jwtUtil.getTokenTypeFromToken(refreshToken);
            if (!"refresh".equals(tokenType)) {
                throw new RuntimeException("无效的Refresh Token");
            }
            
            String username = jwtUtil.getUsernameFromToken(refreshToken);
            Long userId = jwtUtil.getUserIdFromToken(refreshToken);
            
            // 查找管理员
            QueryWrapper<Admin> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("username", username).eq("is_active", true);
            Admin admin = adminMapper.selectOne(queryWrapper);
            
            if (admin == null) {
                throw new RuntimeException("管理员不存在或已禁用");
            }
            
            // 生成新的Token
            String newAccessToken = jwtUtil.generateAccessToken(admin.getUsername(), admin.getId(), admin.getRole());
            String newRefreshToken = jwtUtil.generateRefreshToken(admin.getUsername(), admin.getId());
            
            Map<String, Object> result = new HashMap<>();
            result.put("accessToken", newAccessToken);
            result.put("refreshToken", newRefreshToken);
            result.put("user", buildUserInfo(admin));
            
            log.info("Token刷新成功: {}", username);
            return result;
            
        } catch (Exception e) {
            log.error("Token刷新失败: {}", e.getMessage());
            throw new RuntimeException("Token刷新失败");
        }
    }
    
    /**
     * 获取管理员信息
     */
    public Admin getAdminInfo(String username) {
        QueryWrapper<Admin> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username).eq("is_active", true);
        Admin admin = adminMapper.selectOne(queryWrapper);
        
        if (admin == null) {
            throw new RuntimeException("管理员不存在");
        }
        
        return admin;
    }
    
    /**
     * 验证Token并获取管理员信息
     */
    public Admin validateTokenAndGetAdmin(String token) {
        try {
            if (jwtUtil.isTokenExpired(token)) {
                throw new RuntimeException("Token已过期");
            }
            
            String username = jwtUtil.getUsernameFromToken(token);
            return getAdminInfo(username);
            
        } catch (Exception e) {
            log.error("Token验证失败: {}", e.getMessage());
            throw new RuntimeException("Token验证失败");
        }
    }
    
    /**
     * 构建用户信息
     */
    private Map<String, Object> buildUserInfo(Admin admin) {
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", admin.getId());
        userInfo.put("username", admin.getUsername());
        userInfo.put("email", admin.getEmail());
        userInfo.put("realName", admin.getRealName());
        userInfo.put("phone", admin.getPhone());
        userInfo.put("role", admin.getRole());
        userInfo.put("avatar", admin.getAvatar());
        userInfo.put("lastLoginAt", admin.getLastLoginAt());
        return userInfo;
    }
}