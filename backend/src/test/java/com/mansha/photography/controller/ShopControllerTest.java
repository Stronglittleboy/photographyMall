package com.mansha.photography.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mansha.photography.entity.Shop;
import com.mansha.photography.service.ShopService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * ShopController 单元测试
 * 
 * 测试店铺信息API接口的各种场景：
 * - 正常获取店铺信息
 * - 正常更新店铺信息
 * - 参数验证失败场景
 * - 业务异常处理场景
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("店铺信息控制器测试")
class ShopControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ShopService shopService;

    @Autowired
    private ObjectMapper objectMapper;

    private Shop testShop;

    @BeforeEach
    void setUp() {
        // 准备测试数据
        testShop = new Shop();
        testShop.setId(1L);
        testShop.setName("蔓莎公主摄影工作室");
        testShop.setAddress("北京市朝阳区XX路XX号");
        testShop.setBusinessHours("09:00-21:00");
        testShop.setNotice("欢迎光临！");
        testShop.setLatitude(new BigDecimal("39.9042"));
        testShop.setLongitude(new BigDecimal("116.4074"));
        testShop.setGuide("地铁1号线XX站A出口步行5分钟");
        testShop.setParking("门口免费停车位10个");
        
        List<String> images = Arrays.asList(
            "https://example.com/image1.jpg",
            "https://example.com/image2.jpg"
        );
        testShop.setImages(images);
        
        List<String> tags = Arrays.asList("写真", "证件照", "全家福");
        testShop.setTags(tags);
        
        testShop.setCreatedAt(LocalDateTime.now().minusDays(1));
        testShop.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("获取店铺信息 - 成功")
    void getShopInfo_Success() throws Exception {
        // Given
        when(shopService.getShopInfo()).thenReturn(testShop);

        // When & Then
        mockMvc.perform(get("/api/v1/shop/info"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("获取店铺信息成功"))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("蔓莎公主摄影工作室"))
                .andExpect(jsonPath("$.data.address").value("北京市朝阳区XX路XX号"))
                .andExpect(jsonPath("$.data.businessHours").value("09:00-21:00"))
                .andExpect(jsonPath("$.data.notice").value("欢迎光临！"))
                .andExpect(jsonPath("$.data.latitude").value(39.9042))
                .andExpect(jsonPath("$.data.longitude").value(116.4074))
                .andExpect(jsonPath("$.data.images").isArray())
                .andExpect(jsonPath("$.data.images.length()").value(2))
                .andExpect(jsonPath("$.data.tags").isArray())
                .andExpect(jsonPath("$.data.tags.length()").value(3))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(header().string("Cache-Control", "public, max-age=1800"))
                .andExpect(header().exists("ETag"));
    }

    @Test
    @DisplayName("获取店铺信息 - 服务异常")
    void getShopInfo_ServiceException() throws Exception {
        // Given
        when(shopService.getShopInfo()).thenThrow(new RuntimeException("数据库连接失败"));

        // When & Then
        mockMvc.perform(get("/api/v1/shop/info"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("获取店铺信息失败"));
    }

    @Test
    @DisplayName("更新店铺信息 - 成功")
    void updateShopInfo_Success() throws Exception {
        // Given
        Shop updateShop = new Shop();
        updateShop.setName("更新后的店铺名称");
        updateShop.setAddress("更新后的地址");
        updateShop.setBusinessHours("10:00-22:00");
        
        when(shopService.updateShopInfo(any(Shop.class))).thenReturn(true);
        when(shopService.getShopInfo()).thenReturn(testShop);

        // When & Then
        mockMvc.perform(put("/api/v1/shop/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateShop)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("店铺信息更新成功"))
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("更新店铺信息 - 参数验证失败")
    void updateShopInfo_ValidationFailed() throws Exception {
        // Given - 店铺名称过长
        Shop invalidShop = new Shop();
        invalidShop.setName("a".repeat(101)); // 超过100字符限制
        
        // When & Then
        mockMvc.perform(put("/api/v1/shop/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidShop)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("参数验证失败: 店铺名称长度不能超过100个字符"));
    }

    @Test
    @DisplayName("更新店铺信息 - 地理坐标验证失败")
    void updateShopInfo_CoordinateValidationFailed() throws Exception {
        // Given - 无效的纬度
        Shop invalidShop = new Shop();
        invalidShop.setName("测试店铺");
        invalidShop.setLatitude(new BigDecimal("91.0")); // 超出有效范围
        
        // When & Then
        mockMvc.perform(put("/api/v1/shop/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidShop)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("参数验证失败: 纬度值必须在-90到90之间"));
    }

    @Test
    @DisplayName("更新店铺信息 - 营业时间格式验证失败")
    void updateShopInfo_BusinessHoursValidationFailed() throws Exception {
        // Given - 无效的营业时间格式
        Shop invalidShop = new Shop();
        invalidShop.setName("测试店铺");
        invalidShop.setBusinessHours("9:00-21:00"); // 格式不正确，应该是09:00-21:00
        
        // When & Then
        mockMvc.perform(put("/api/v1/shop/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidShop)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("参数验证失败: 营业时间格式不正确，应为HH:mm-HH:mm"));
    }

    @Test
    @DisplayName("更新店铺信息 - 服务更新失败")
    void updateShopInfo_ServiceUpdateFailed() throws Exception {
        // Given
        Shop updateShop = new Shop();
        updateShop.setName("测试店铺");
        
        when(shopService.updateShopInfo(any(Shop.class))).thenReturn(false);

        // When & Then
        mockMvc.perform(put("/api/v1/shop/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateShop)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("店铺信息更新失败"));
    }

    @Test
    @DisplayName("添加轮播图片 - 成功")
    void addCarouselImage_Success() throws Exception {
        // Given
        String imageUrl = "https://example.com/new-image.jpg";
        when(shopService.addCarouselImage(imageUrl)).thenReturn(true);

        // When & Then
        mockMvc.perform(post("/api/v1/shop/images")
                .param("imageUrl", imageUrl))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("轮播图片添加成功"))
                .andExpect(jsonPath("$.data").value(imageUrl));
    }

    @Test
    @DisplayName("添加轮播图片 - 参数为空")
    void addCarouselImage_EmptyParameter() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/v1/shop/images")
                .param("imageUrl", ""))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("删除轮播图片 - 成功")
    void removeCarouselImage_Success() throws Exception {
        // Given
        String imageUrl = "https://example.com/image-to-delete.jpg";
        when(shopService.removeCarouselImage(imageUrl)).thenReturn(true);

        // When & Then
        mockMvc.perform(delete("/api/v1/shop/images")
                .param("imageUrl", imageUrl))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("轮播图片删除成功"))
                .andExpect(jsonPath("$.data").value(imageUrl));
    }

    @Test
    @DisplayName("更新店铺公告 - 成功")
    void updateNotice_Success() throws Exception {
        // Given
        String notice = "最新公告：本月证件照8折优惠！";
        when(shopService.updateNotice(notice)).thenReturn(true);

        // When & Then
        mockMvc.perform(put("/api/v1/shop/notice")
                .param("notice", notice))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("店铺公告更新成功"))
                .andExpect(jsonPath("$.data").value(notice));
    }

    @Test
    @DisplayName("更新店铺公告 - 参数为空")
    void updateNotice_EmptyParameter() throws Exception {
        // When & Then
        mockMvc.perform(put("/api/v1/shop/notice")
                .param("notice", ""))
                .andExpect(status().isBadRequest());
    }
}