package com.mansha.photography.web.controller;

import com.mansha.photography.application.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 数据库连接测试控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/test")
@RequiredArgsConstructor
public class TestDatabaseController {

    private final JdbcTemplate jdbcTemplate;

    @GetMapping("/db")
    public ApiResponse<Map<String, Object>> testDatabase() {
        try {
            // 测试数据库连接
            String sql = "SELECT COUNT(*) as count FROM shops";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
            
            // 获取店铺数据
            List<Map<String, Object>> shops = jdbcTemplate.queryForList("SELECT * FROM shops LIMIT 1");
            
            return ApiResponse.success(Map.of(
                "connection", "success",
                "shopCount", count,
                "shopData", shops.isEmpty() ? "no data" : shops.get(0)
            ), "数据库连接正常");
            
        } catch (Exception e) {
            log.error("数据库连接测试失败", e);
            return ApiResponse.error("数据库连接失败: " + e.getMessage());
        }
    }
}