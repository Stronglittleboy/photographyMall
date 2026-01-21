package com.mansha.photography.web.controller;

import com.mansha.photography.application.service.AdminAuthService;
import com.mansha.photography.application.dto.*;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员认证控制器 - L1入口层用户交互入口
 * 处理管理员登录、认证、Token管理等HTTP请求
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/auth/admin")
@RequiredArgsConstructor
public class AdminAuthController {
    
    private final AdminAuthService adminAuthService;
    
    /**
     * 管理员登录接口
     * @param request 登录请求
     * @return 登录响应（包含Token和用户信息）
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AdminLoginResponse>> login(
            @RequestBody AdminLoginRequest request) {
        
        log.info("收到管理员登录请求: 用户名={}", request.getUsername());
        
        try {
            AdminLoginResponse response = adminAuthService.login(request);
            
            return ResponseEntity.ok(ApiResponse.success(response, "登录成功"));
                
        } catch (IllegalArgumentException e) {
            log.warn("管理员登录失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(400, e.getMessage()));
                
        } catch (Exception e) {
            log.error("管理员登录异常: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body(ApiResponse.serverError("登录失败，请稍后重试"));
        }
    }
    
    /**
     * 获取管理员信息接口
     * @param authHeader Authorization请求头
     * @return 管理员信息
     */
    @GetMapping("/info")
    public ResponseEntity<ApiResponse<AdminInfoResponse>> getAdminInfo(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        
        try {
            // 1. 从请求头中提取Token
            String token = extractTokenFromHeader(authHeader);
            if (token == null) {
                return ResponseEntity.status(401).body(ApiResponse.unauthorized("未提供认证Token"));
            }
            
            // 2. 验证Token并获取管理员ID
            Long adminId = adminAuthService.validateToken(token);
            if (adminId == null) {
                return ResponseEntity.status(401).body(ApiResponse.unauthorized("Token无效或已过期"));
            }
            
            // 3. 获取管理员信息
            AdminInfoResponse response = adminAuthService.getAdminInfo(adminId);
            
            return ResponseEntity.ok(ApiResponse.success(response, "获取成功"));
                
        } catch (IllegalArgumentException e) {
            log.warn("获取管理员信息失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(400, e.getMessage()));
                
        } catch (Exception e) {
            log.error("获取管理员信息异常: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body(ApiResponse.serverError("获取失败，请稍后重试"));
        }
    }
    
    /**
     * Token刷新接口
     * @param request Token刷新请求
     * @return 新的Token信息
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<TokenRefreshResponse>> refreshToken(
            @RequestBody TokenRefreshRequest request) {
        
        log.debug("收到Token刷新请求");
        
        try {
            TokenRefreshResponse response = adminAuthService.refreshToken(request);
            
            return ResponseEntity.ok(ApiResponse.success(response, "Token刷新成功"));
                
        } catch (IllegalArgumentException e) {
            log.warn("Token刷新失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(400, e.getMessage()));
                
        } catch (Exception e) {
            log.error("Token刷新异常: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body(ApiResponse.serverError("Token刷新失败，请稍后重试"));
        }
    }
    
    /**
     * 管理员登出接口
     * @param authHeader Authorization请求头
     * @return 登出结果
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Object>> logout(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        
        try {
            // 1. 从请求头中提取Token
            String token = extractTokenFromHeader(authHeader);
            if (token == null) {
                return ResponseEntity.status(401).body(ApiResponse.unauthorized("未提供认证Token"));
            }
            
            // 2. 验证Token并获取管理员ID
            Long adminId = adminAuthService.validateToken(token);
            if (adminId == null) {
                return ResponseEntity.status(401).body(ApiResponse.unauthorized("Token无效或已过期"));
            }
            
            // 3. 执行登出操作
            adminAuthService.logout(adminId, token);
            
            return ResponseEntity.ok(ApiResponse.success("登出成功"));
                
        } catch (Exception e) {
            log.error("管理员登出异常: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body(ApiResponse.serverError("登出失败，请稍后重试"));
        }
    }
    
    /**
     * 检查用户名是否存在接口
     * @param username 用户名
     * @return 检查结果
     */
    @GetMapping("/check-username")
    public ResponseEntity<ApiResponse<Boolean>> checkUsername(@RequestParam String username) {
        
        try {
            boolean exists = adminAuthService.existsByUsername(username);
            
            return ResponseEntity.ok(ApiResponse.success(exists, "检查完成"));
                
        } catch (Exception e) {
            log.error("检查用户名异常: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body(ApiResponse.serverError("检查失败，请稍后重试"));
        }
    }
    
    /**
     * 检查邮箱是否存在接口
     * @param email 邮箱地址
     * @return 检查结果
     */
    @GetMapping("/check-email")
    public ResponseEntity<ApiResponse<Boolean>> checkEmail(@RequestParam String email) {
        
        try {
            boolean exists = adminAuthService.existsByEmail(email);
            
            return ResponseEntity.ok(ApiResponse.success(exists, "检查完成"));
                
        } catch (Exception e) {
            log.error("检查邮箱异常: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body(ApiResponse.serverError("检查失败，请稍后重试"));
        }
    }
    
    /**
     * 从Authorization请求头中提取JWT Token
     * @param authHeader Authorization请求头
     * @return JWT Token，如果不存在返回null
     */
    private String extractTokenFromHeader(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7); // 移除 "Bearer " 前缀
        }
        
        return null;
    }
}