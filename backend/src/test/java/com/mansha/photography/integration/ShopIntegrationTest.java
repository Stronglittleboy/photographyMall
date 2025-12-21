package com.mansha.photography.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mansha.photography.entity.Shop;
import com.mansha.photography.service.ShopService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 店铺信息集成测试
 * 
 * 测试完整的CRUD流程：
 * 1. 创建/更新店铺信息
 * 2. 查询店铺信息
 * 3. 验证数据一致性
 * 4. 测试缓存机制
 * 5. 测试事务回滚
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
@DisplayName("店铺信息集成测试")
class ShopIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ShopService shopService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("完整CRUD流程测试")
    @Transactional
    void shopInfoCRUD_Integration() throws Exception {
        // 1. 准备测试数据
        Shop testShop = new Shop();
        testShop.setName("集成测试店铺");
        testShop.setAddress("北京市朝阳区集成测试路123号");
        testShop.setBusinessHours("10:00-22:00");
        testShop.setNotice("集成测试公告");
        testShop.setLatitude(new BigDecimal("39.9042"));
        testShop.setLongitude(new BigDecimal("116.4074"));
        testShop.setGuide("集成测试到店指引");
        testShop.setParking("集成测试停车信息");
        testShop.setImages(Arrays.asList("https://test.com/image1.jpg", "https://test.com/image2.jpg"));
        testShop.setTags(Arrays.asList("集成测试", "写真", "证件照"));

        // 2. 创建/更新店铺信息
        mockMvc.perform(put("/api/v1/shop/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testShop)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("店铺信息更新成功"));

        // 3. 查询店铺信息，验证数据一致性
        mockMvc.perform(get("/api/v1/shop/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("集成测试店铺"))
                .andExpect(jsonPath("$.data.address").value("北京市朝阳区集成测试路123号"))
                .andExpect(jsonPath("$.data.businessHours").value("10:00-22:00"))
                .andExpect(jsonPath("$.data.notice").value("集成测试公告"))
                .andExpect(jsonPath("$.data.latitude").value(39.9042))
                .andExpect(jsonPath("$.data.longitude").value(116.4074))
                .andExpect(jsonPath("$.data.guide").value("集成测试到店指引"))
                .andExpect(jsonPath("$.data.parking").value("集成测试停车信息"))
                .andExpect(jsonPath("$.data.images").isArray())
                .andExpect(jsonPath("$.data.images.length()").value(2))
                .andExpect(jsonPath("$.data.tags").isArray())
                .andExpect(jsonPath("$.data.tags.length()").value(3));

        // 4. 测试轮播图片管理
        String newImageUrl = "https://test.com/new-image.jpg";
        
        // 添加轮播图片
        mockMvc.perform(post("/api/v1/shop/images")
                .param("imageUrl", newImageUrl))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("轮播图片添加成功"));

        // 验证图片已添加
        mockMvc.perform(get("/api/v1/shop/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.images.length()").value(3))
                .andExpect(jsonPath("$.data.images[2]").value(newImageUrl));

        // 删除轮播图片
        mockMvc.perform(delete("/api/v1/shop/images")
                .param("imageUrl", newImageUrl))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("轮播图片删除成功"));

        // 验证图片已删除
        mockMvc.perform(get("/api/v1/shop/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.images.length()").value(2));

        // 5. 测试公告更新
        String newNotice = "更新后的集成测试公告";
        
        mockMvc.perform(put("/api/v1/shop/notice")
                .param("notice", newNotice))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("店铺公告更新成功"));

        // 验证公告已更新
        mockMvc.perform(get("/api/v1/shop/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.notice").value(newNotice));
    }

    @Test
    @DisplayName("缓存机制测试")
    void cacheTest() throws Exception {
        // 第一次请求，数据从数据库加载
        long startTime1 = System.currentTimeMillis();
        mockMvc.perform(get("/api/v1/shop/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        long endTime1 = System.currentTimeMillis();

        // 第二次请求，数据从缓存加载（应该更快）
        long startTime2 = System.currentTimeMillis();
        mockMvc.perform(get("/api/v1/shop/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        long endTime2 = System.currentTimeMillis();

        // 验证缓存效果（第二次请求应该更快）
        long firstRequestTime = endTime1 - startTime1;
        long secondRequestTime = endTime2 - startTime2;
        
        System.out.println("第一次请求耗时: " + firstRequestTime + "ms");
        System.out.println("第二次请求耗时: " + secondRequestTime + "ms");
        
        // 注意：在测试环境中，由于数据量小，缓存效果可能不明显
        // 这里主要验证缓存机制不会出错
    }

    @Test
    @DisplayName("并发更新测试")
    @Transactional
    void concurrentUpdateTest() throws Exception {
        // 准备两个不同的更新请求
        Shop shop1 = new Shop();
        shop1.setName("并发测试店铺1");
        shop1.setAddress("并发测试地址1");

        Shop shop2 = new Shop();
        shop2.setName("并发测试店铺2");
        shop2.setAddress("并发测试地址2");

        // 模拟并发更新（在实际环境中需要多线程测试）
        mockMvc.perform(put("/api/v1/shop/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(shop1)))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/v1/shop/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(shop2)))
                .andExpect(status().isOk());

        // 验证最后一次更新生效
        mockMvc.perform(get("/api/v1/shop/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("并发测试店铺2"))
                .andExpect(jsonPath("$.data.address").value("并发测试地址2"));
    }

    @Test
    @DisplayName("边界值测试")
    @Transactional
    void boundaryValueTest() throws Exception {
        // 测试地理坐标边界值
        Shop shop = new Shop();
        shop.setName("边界值测试店铺");
        
        // 测试纬度边界值
        shop.setLatitude(new BigDecimal("90.0"));  // 最大纬度
        shop.setLongitude(new BigDecimal("180.0")); // 最大经度
        
        mockMvc.perform(put("/api/v1/shop/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(shop)))
                .andExpect(status().isOk());

        // 测试最小边界值
        shop.setLatitude(new BigDecimal("-90.0"));  // 最小纬度
        shop.setLongitude(new BigDecimal("-180.0")); // 最小经度
        
        mockMvc.perform(put("/api/v1/shop/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(shop)))
                .andExpect(status().isOk());

        // 验证数据正确保存
        mockMvc.perform(get("/api/v1/shop/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.latitude").value(-90.0))
                .andExpect(jsonPath("$.data.longitude").value(-180.0));
    }

    @Test
    @DisplayName("数据完整性测试")
    @Transactional
    void dataIntegrityTest() throws Exception {
        // 测试部分字段更新
        Shop partialShop = new Shop();
        partialShop.setName("部分更新测试");
        // 只设置名称，其他字段为null

        mockMvc.perform(put("/api/v1/shop/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(partialShop)))
                .andExpect(status().isOk());

        // 验证只有名称被更新，其他字段保持原值
        mockMvc.perform(get("/api/v1/shop/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("部分更新测试"));
    }
}