package com.mansha.photography.web.controller;

import com.mansha.photography.infrastructure.persistence.entity.Admin;
import com.mansha.photography.infrastructure.persistence.mapper.AdminMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 管理员注册控制器 - 用于生成正确的密码哈希
 */
@RestController
@RequestMapping("/api/v1/admin-registration")
@RequiredArgsConstructor
@Slf4j
public class AdminRegistrationController {
    
    private final AdminMapper adminMapper;
    private final PasswordEncoder passwordEncoder;
    
    /**
     * 注册管理员接口
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerAdmin(@RequestBody Map<String, String> request) {
        try {
            String username = request.get("username");
            String password = request.get("password");
            String realName = request.get("realName");
            String email = request.get("email");
            
            // 使用PasswordEncoder Bean加密密码
            String encodedPassword = passwordEncoder.encode(password);
            log.info("生成密码哈希 - 用户: {}, 哈希: {}", username, encodedPassword);
            
            // 创建Admin对象
            Admin admin = new Admin();
            admin.setUsername(username);
            admin.setPassword(encodedPassword);
            admin.setRealName(realName != null ? realName : "系统管理员");
            admin.setEmail(email != null ? email : "admin@mansha.com");
            admin.setPhone("13800138000");
            admin.setRole("admin");
            admin.setIsActive(true);
            admin.setAvatar("/avatar.png");
            admin.setCreatedAt(LocalDateTime.now());
            admin.setUpdatedAt(LocalDateTime.now());
            
            // 插入数据库
            adminMapper.insert(admin);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "管理员注册成功");
            response.put("username", username);
            response.put("encodedPassword", encodedPassword);
            response.put("id", admin.getId());
            
            log.info("管理员注册成功 - ID: {}, 用户名: {}", admin.getId(), username);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("管理员注册失败: {}", e.getMessage(), e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "注册失败: " + e.getMessage());
            
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 获取管理员信息（包括加密密码）
     */
    @GetMapping("/get-admin/{username}")
    public ResponseEntity<Map<String, Object>> getAdmin(@PathVariable String username) {
        try {
            Admin admin = adminMapper.selectByUsername(username);
            
            if (admin == null) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "管理员不存在");
                return ResponseEntity.notFound().build();
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("id", admin.getId());
            response.put("username", admin.getUsername());
            response.put("encodedPassword", admin.getPassword());
            response.put("realName", admin.getRealName());
            response.put("email", admin.getEmail());
            response.put("role", admin.getRole());
            response.put("enabled", admin.getIsActive());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("获取管理员信息失败: {}", e.getMessage(), e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取失败: " + e.getMessage());
            
            return ResponseEntity.badRequest().body(response);
        }
    }
}