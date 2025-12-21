package com.mansha.photography.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * CORS配置验证测试
 * 验证跨域请求的正确处理
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class CorsConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void testCorsPreflightRequest() throws Exception {
        // 测试预检请求
        mockMvc.perform(options("/api/v1/test")
                .header("Origin", "http://localhost:3000")
                .header("Access-Control-Request-Method", "POST")
                .header("Access-Control-Request-Headers", "Content-Type,Authorization"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"))
                .andExpect(header().string("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS,PATCH,HEAD"))
                .andExpect(header().string("Access-Control-Allow-Headers", "Content-Type, Authorization"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    @Test
    public void testCorsActualRequest() throws Exception {
        // 测试实际跨域请求
        mockMvc.perform(get("/api/v1/health")
                .header("Origin", "http://localhost:3000"))
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    @Test
    public void testCorsWithDifferentOrigins() throws Exception {
        // 测试不同来源的跨域请求
        String[] allowedOrigins = {
            "http://localhost:3000",
            "http://127.0.0.1:3000",
            "https://localhost:3000"
        };

        for (String origin : allowedOrigins) {
            mockMvc.perform(get("/api/v1/health")
                    .header("Origin", origin))
                    .andExpect(header().string("Access-Control-Allow-Origin", origin))
                    .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
        }
    }

    @Test
    public void testCorsWithPostRequest() throws Exception {
        // 测试POST请求的CORS处理
        mockMvc.perform(post("/api/v1/test")
                .header("Origin", "http://localhost:3000")
                .header("Content-Type", "application/json")
                .content("{}"))
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    @Test
    public void testCorsExposedHeaders() throws Exception {
        // 测试暴露的响应头
        mockMvc.perform(get("/api/v1/health")
                .header("Origin", "http://localhost:3000"))
                .andExpect(header().exists("Access-Control-Expose-Headers"));
    }

    @Test
    public void testCorsMaxAge() throws Exception {
        // 测试预检请求缓存时间
        mockMvc.perform(options("/api/v1/test")
                .header("Origin", "http://localhost:3000")
                .header("Access-Control-Request-Method", "POST"))
                .andExpect(header().string("Access-Control-Max-Age", "3600"));
    }
}