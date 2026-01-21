package com.mansha.photography.web.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 测试控制器
 */
@RestController
@RequestMapping("/api/v1/test")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Slf4j
public class TestController {

    private final PasswordEncoder passwordEncoder;

    /**
     * 测试密码验证
     */
    @PostMapping("/password")
    public ResponseEntity<Map<String, Object>> testPassword(@RequestBody Map<String, String> data) {
        String rawPassword = data.get("password");
        String hashedPassword = data.get("hash");
        
        boolean matches = passwordEncoder.matches(rawPassword, hashedPassword);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("matches", matches);
        response.put("rawPassword", rawPassword);
        response.put("hashedPassword", hashedPassword);
        response.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 生成密码哈希
     */
    @PostMapping("/hash")
    public ResponseEntity<Map<String, Object>> hashPassword(@RequestBody Map<String, String> data) {
        String rawPassword = data.get("password");
        String hashedPassword = passwordEncoder.encode(rawPassword);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("rawPassword", rawPassword);
        response.put("hashedPassword", hashedPassword);
        response.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.ok(response);
    }
}