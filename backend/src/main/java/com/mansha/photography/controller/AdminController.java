package com.mansha.photography.controller;

import com.mansha.photography.entity.Admin;
import com.mansha.photography.service.AdminService;
import com.mansha.photography.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 管理员控制器
 */
@RestController
@RequestMapping("/api/v1/auth/admin")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Slf4j
public class AdminController {

    private final AdminService adminService;
    private final JwtUtil jwtUtil;

    /**
     * 管理员登录
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> loginData) {
        try {
            String username = loginData.get("username");
            String password = loginData.get("password");
            
            log.info("管理员登录请求: {}", username);
            
            if (username == null || password == null) {
                return ResponseEntity.badRequest().body(createErrorResponse("用户名和密码不能为空"));
            }
            
            Map<String, Object> loginResult = adminService.login(username, password);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", loginResult);
            response.put("message", "登录成功");
            response.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("管理员登录失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    /**
     * 获取管理员信息
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getUserInfo(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body(createErrorResponse("未提供有效的认证信息"));
            }
            
            String token = authHeader.substring(7);
            Admin admin = adminService.validateTokenAndGetAdmin(token);
            
            Map<String, Object> data = new HashMap<>();
            data.put("id", admin.getId());
            data.put("username", admin.getUsername());
            data.put("email", admin.getEmail());
            data.put("realName", admin.getRealName());
            data.put("phone", admin.getPhone());
            data.put("role", admin.getRole());
            data.put("avatar", admin.getAvatar());
            data.put("lastLoginAt", admin.getLastLoginAt());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", data);
            response.put("message", "获取成功");
            response.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("获取管理员信息失败: {}", e.getMessage());
            return ResponseEntity.status(401).body(createErrorResponse(e.getMessage()));
        }
    }

    /**
     * 刷新Token
     */
    @PostMapping("/refresh")
    public ResponseEntity<Map<String, Object>> refreshToken(@RequestBody Map<String, String> requestData) {
        try {
            String refreshToken = requestData.get("refreshToken");
            
            if (refreshToken == null) {
                return ResponseEntity.badRequest().body(createErrorResponse("Refresh Token不能为空"));
            }
            
            Map<String, Object> refreshResult = adminService.refreshToken(refreshToken);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", refreshResult);
            response.put("message", "Token刷新成功");
            response.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Token刷新失败: {}", e.getMessage());
            return ResponseEntity.status(401).body(createErrorResponse(e.getMessage()));
        }
    }

    /**
     * 管理员退出登录
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "退出成功");
        response.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 创建错误响应
     */
    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        response.put("timestamp", LocalDateTime.now());
        return response;
    }
}