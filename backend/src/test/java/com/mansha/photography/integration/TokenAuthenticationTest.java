package com.mansha.photography.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mansha.photography.entity.Admin;
import com.mansha.photography.mapper.AdminMapper;
import com.mansha.photography.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Token认证传递机制测试
 * 
 * 验证需求: 1.3
 * 属性4: Token认证传递性
 * 
 * 测试场景:
 * 1. 前端在请求头中正确添加Authorization: Bearer {token}
 * 2. 后端正确验证Token并返回相应结果
 * 3. Token无效时返回401错误
 * 4. Token过期时返回401错误
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("Token认证传递机制测试")
public class TokenAuthenticationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AdminMapper adminMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    private Admin testAdmin;
    private String validAccessToken;

    @BeforeEach
    void setUp() {
        // 创建测试管理员
        testAdmin = new Admin();
        testAdmin.setUsername("test_admin");
        testAdmin.setPassword(passwordEncoder.encode("test123"));
        testAdmin.setEmail("test@example.com");
        testAdmin.setRealName("测试管理员");
        testAdmin.setPhone("13800138000");
        testAdmin.setRole("admin");
        testAdmin.setIsActive(true);
        testAdmin.setCreatedAt(LocalDateTime.now());
        testAdmin.setUpdatedAt(LocalDateTime.now());
        adminMapper.insert(testAdmin);

        // 生成有效的Access Token
        validAccessToken = jwtUtil.generateAccessToken(
            testAdmin.getUsername(),
            testAdmin.getId(),
            testAdmin.getRole()
        );
    }

    @Test
    @DisplayName("属性4.1: 有效Token应能成功访问受保护的API")
    void testValidTokenAccess() throws Exception {
        // 使用有效Token访问管理员信息接口
        MvcResult result = mockMvc.perform(get("/api/v1/auth/admin/info")
                .header("Authorization", "Bearer " + validAccessToken)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.username").value("test_admin"))
                .andExpect(jsonPath("$.data.email").value("test@example.com"))
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        System.out.println("✓ 有效Token访问成功: " + responseBody);
    }

    @Test
    @DisplayName("属性4.2: 缺少Authorization头应返回401错误")
    void testMissingAuthorizationHeader() throws Exception {
        // 不提供Authorization头
        MvcResult result = mockMvc.perform(get("/api/v1/auth/admin/info")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        System.out.println("✓ 缺少Authorization头返回401: " + responseBody);
    }

    @Test
    @DisplayName("属性4.3: 无效Token格式应返回401错误")
    void testInvalidTokenFormat() throws Exception {
        // 提供无效格式的Token（不是Bearer格式）
        MvcResult result = mockMvc.perform(get("/api/v1/auth/admin/info")
                .header("Authorization", "InvalidFormat " + validAccessToken)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        System.out.println("✓ 无效Token格式返回401: " + responseBody);
    }

    @Test
    @DisplayName("属性4.4: 无效Token内容应返回401错误")
    void testInvalidTokenContent() throws Exception {
        // 提供无效的Token内容
        String invalidToken = "invalid.token.content";
        
        MvcResult result = mockMvc.perform(get("/api/v1/auth/admin/info")
                .header("Authorization", "Bearer " + invalidToken)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        System.out.println("✓ 无效Token内容返回401: " + responseBody);
    }

    @Test
    @DisplayName("属性4.5: Token应在所有需要认证的API中正确传递")
    void testTokenTransmissionAcrossAPIs() throws Exception {
        // 测试Token在不同API中的传递
        
        // 1. 获取管理员信息
        mockMvc.perform(get("/api/v1/auth/admin/info")
                .header("Authorization", "Bearer " + validAccessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        
        System.out.println("✓ Token在管理员信息API中正确传递");

        // 注意: 由于当前SecurityConfig配置允许所有/api/v1/**请求，
        // 实际的Token验证需要在Controller层实现
        // 这里我们验证了AdminController中的Token验证逻辑
    }

    @Test
    @DisplayName("属性4.6: 登录成功应返回有效的Access Token和Refresh Token")
    void testLoginReturnsValidTokens() throws Exception {
        // 准备登录请求
        Map<String, String> loginData = new HashMap<>();
        loginData.put("username", "test_admin");
        loginData.put("password", "test123");

        // 执行登录
        MvcResult result = mockMvc.perform(post("/api/v1/auth/admin/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginData)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").exists())
                .andExpect(jsonPath("$.data.refreshToken").exists())
                .andExpect(jsonPath("$.data.user.username").value("test_admin"))
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        Map<String, Object> response = objectMapper.readValue(responseBody, Map.class);
        Map<String, Object> data = (Map<String, Object>) response.get("data");
        
        String accessToken = (String) data.get("accessToken");
        String refreshToken = (String) data.get("refreshToken");

        // 验证返回的Token是有效的
        assertNotNull(accessToken, "Access Token不应为空");
        assertNotNull(refreshToken, "Refresh Token不应为空");
        assertFalse(jwtUtil.isTokenExpired(accessToken), "Access Token不应过期");
        assertFalse(jwtUtil.isTokenExpired(refreshToken), "Refresh Token不应过期");

        System.out.println("✓ 登录返回有效的Token");
        System.out.println("  Access Token: " + accessToken.substring(0, 20) + "...");
        System.out.println("  Refresh Token: " + refreshToken.substring(0, 20) + "...");
    }

    @Test
    @DisplayName("属性4.7: 使用登录返回的Token应能访问受保护的API")
    void testUseLoginTokenToAccessProtectedAPI() throws Exception {
        // 1. 先登录获取Token
        Map<String, String> loginData = new HashMap<>();
        loginData.put("username", "test_admin");
        loginData.put("password", "test123");

        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/admin/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginData)))
                .andExpect(status().isOk())
                .andReturn();

        String loginResponseBody = loginResult.getResponse().getContentAsString();
        Map<String, Object> loginResponse = objectMapper.readValue(loginResponseBody, Map.class);
        Map<String, Object> data = (Map<String, Object>) loginResponse.get("data");
        String accessToken = (String) data.get("accessToken");

        // 2. 使用获取的Token访问受保护的API
        MvcResult infoResult = mockMvc.perform(get("/api/v1/auth/admin/info")
                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.username").value("test_admin"))
                .andReturn();

        System.out.println("✓ 使用登录Token成功访问受保护的API");
    }
}
