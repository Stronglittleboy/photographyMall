package com.mansha.photography.web.controller;

import com.mansha.photography.application.dto.ApiResponse;
import com.mansha.photography.application.dto.LoginResponse;
import com.mansha.photography.application.dto.RefreshTokenRequest;
import com.mansha.photography.application.dto.XhsLoginRequest;
import com.mansha.photography.application.service.AuthService;
import com.mansha.photography.shared.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

/**
 * 认证控制器
 * 
 * 处理用户认证相关的HTTP请求，包括小红书登录、Token刷新、登出等功能
 * 
 * 技术要点：
 * 1. 集成小红书OpenID认证机制
 * 2. JWT Token生成和验证（Access Token 24小时，Refresh Token 7天）
 * 3. 用户自动注册和信息更新
 * 4. Token刷新机制防止频繁登录
 * 5. 统一的API响应格式和错误处理
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Validated
public class AuthController {
    
    private final AuthService authService;
    private final JwtUtil jwtUtil;
    
    /**
     * 小红书登录接口
     * 
     * 处理小红书小程序用户登录请求：
     * 1. 接收小红书OpenID和用户基本信息
     * 2. 验证授权码（可选）
     * 3. 创建或更新用户信息
     * 4. 生成JWT Access Token（24小时有效）和Refresh Token（7天有效）
     * 5. 返回用户信息和Token
     * 
     * @param loginRequest 登录请求参数
     * @return 登录响应（包含用户信息和Token）
     */
    @PostMapping("/xiaohongshu/login")
    public ApiResponse<LoginResponse> xhsLogin(@Valid @RequestBody XhsLoginRequest loginRequest) {
        log.info("接收小红书登录请求: openId={}, nickName={}", 
                loginRequest.getOpenId(), loginRequest.getNickName());
        
        try {
            // 调用认证服务处理登录逻辑
            LoginResponse loginResponse = authService.xhsLogin(loginRequest);
            
            log.info("小红书登录成功: userId={}, isNewUser={}", 
                    loginResponse.getUserId(), loginResponse.getIsNewUser());
            
            return ApiResponse.success(loginResponse, "登录成功");
            
        } catch (Exception e) {
            log.error("小红书登录失败: openId={}", loginRequest.getOpenId(), e);
            return ApiResponse.error("登录失败: " + e.getMessage());
        }
    }
    
    /**
     * 刷新访问Token接口
     * 
     * 使用Refresh Token获取新的Access Token：
     * 1. 验证Refresh Token的有效性和类型
     * 2. 从Token中提取用户信息
     * 3. 验证用户是否仍然存在
     * 4. 生成新的Access Token
     * 5. 返回新的Token信息
     * 
     * @param refreshRequest 刷新Token请求
     * @return 新的登录响应（包含新的Access Token）
     */
    @PostMapping("/refresh")
    public ApiResponse<LoginResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest refreshRequest) {
        log.info("接收Token刷新请求");
        
        try {
            // 调用认证服务处理Token刷新
            LoginResponse loginResponse = authService.refreshAccessToken(refreshRequest.getRefreshToken());
            
            log.info("Token刷新成功: userId={}", loginResponse.getUserId());
            
            return ApiResponse.success(loginResponse, "Token刷新成功");
            
        } catch (Exception e) {
            log.error("Token刷新失败", e);
            return ApiResponse.unauthorized("Token刷新失败: " + e.getMessage());
        }
    }
    
    /**
     * 用户登出接口
     * 
     * 处理用户登出请求：
     * 1. 从请求头中提取Access Token
     * 2. 验证Token有效性
     * 3. 获取用户ID
     * 4. 执行登出逻辑（清理缓存等）
     * 5. 返回登出结果
     * 
     * @param request HTTP请求对象
     * @return 登出结果
     */
    @PostMapping("/logout")
    public ApiResponse<Object> logout(HttpServletRequest request) {
        log.info("接收用户登出请求");
        
        try {
            // 从请求头中获取Token
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ApiResponse.unauthorized("未提供有效的认证Token");
            }
            
            String token = authHeader.substring(7);
            
            // 验证Token并获取用户ID
            if (jwtUtil.isTokenExpired(token)) {
                return ApiResponse.unauthorized("Token已过期");
            }
            
            Long userId = jwtUtil.getUserIdFromToken(token);
            
            // 执行登出逻辑
            boolean logoutSuccess = authService.logout(userId);
            
            if (logoutSuccess) {
                log.info("用户登出成功: userId={}", userId);
                return ApiResponse.success("登出成功");
            } else {
                return ApiResponse.error("登出失败");
            }
            
        } catch (Exception e) {
            log.error("用户登出失败", e);
            return ApiResponse.error("登出失败: " + e.getMessage());
        }
    }
    
    /**
     * 验证Token接口
     * 
     * 验证当前Token的有效性：
     * 1. 从请求头中提取Token
     * 2. 验证Token格式和有效性
     * 3. 检查Token是否即将过期
     * 4. 返回验证结果和用户信息
     * 
     * @param request HTTP请求对象
     * @return Token验证结果
     */
    @GetMapping("/validate")
    public ApiResponse<Object> validateToken(HttpServletRequest request) {
        log.debug("接收Token验证请求");
        
        try {
            // 从请求头中获取Token
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ApiResponse.unauthorized("未提供有效的认证Token");
            }
            
            String token = authHeader.substring(7);
            
            // 验证Token
            if (jwtUtil.isTokenExpired(token)) {
                return ApiResponse.unauthorized("Token已过期");
            }
            
            // 获取Token信息
            Long userId = jwtUtil.getUserIdFromToken(token);
            String username = jwtUtil.getUsernameFromToken(token);
            String role = jwtUtil.getRoleFromToken(token);
            boolean shouldRefresh = jwtUtil.shouldRefreshToken(token);
            
            // 构建验证结果
            var tokenInfo = new Object() {
                public final Long userId = AuthController.this.jwtUtil.getUserIdFromToken(token);
                public final String username = AuthController.this.jwtUtil.getUsernameFromToken(token);
                public final String role = AuthController.this.jwtUtil.getRoleFromToken(token);
                public final boolean shouldRefresh = AuthController.this.jwtUtil.shouldRefreshToken(token);
                public final boolean valid = true;
            };
            
            log.debug("Token验证成功: userId={}, shouldRefresh={}", userId, shouldRefresh);
            
            return ApiResponse.success(tokenInfo, "Token验证成功");
            
        } catch (Exception e) {
            log.error("Token验证失败", e);
            return ApiResponse.unauthorized("Token验证失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取当前用户信息接口
     * 
     * 根据Token获取当前登录用户的详细信息：
     * 1. 验证Token有效性
     * 2. 获取用户ID
     * 3. 查询用户详细信息
     * 4. 返回用户信息
     * 
     * @param request HTTP请求对象
     * @return 当前用户信息
     */
    @GetMapping("/me")
    public ApiResponse<Object> getCurrentUser(HttpServletRequest request) {
        log.debug("接收获取当前用户信息请求");
        
        try {
            // 从请求头中获取Token
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ApiResponse.unauthorized("未提供有效的认证Token");
            }
            
            String token = authHeader.substring(7);
            
            // 验证Token
            if (jwtUtil.isTokenExpired(token)) {
                return ApiResponse.unauthorized("Token已过期");
            }
            
            // 获取用户ID并查询用户信息
            Long userId = jwtUtil.getUserIdFromToken(token);
            // 这里可以调用UserService获取完整的用户信息
            // User user = userService.getById(userId);
            
            // 暂时返回Token中的基本信息
            var userInfo = new Object() {
                public final Long userId = AuthController.this.jwtUtil.getUserIdFromToken(token);
                public final String username = AuthController.this.jwtUtil.getUsernameFromToken(token);
                public final String role = AuthController.this.jwtUtil.getRoleFromToken(token);
            };
            
            log.debug("获取当前用户信息成功: userId={}", userId);
            
            return ApiResponse.success(userInfo, "获取用户信息成功");
            
        } catch (Exception e) {
            log.error("获取当前用户信息失败", e);
            return ApiResponse.unauthorized("获取用户信息失败: " + e.getMessage());
        }
    }
}