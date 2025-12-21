package com.mansha.photography;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mansha.photography.entity.Shop;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * ShopController集成测试
 * 
 * 测试完整的Shop API流程：
 * 1. 获取店铺信息
 * 2. 更新店铺信息
 * 3. 管理轮播图片
 * 4. 更新店铺公告
 * 5. 参数验证
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureWebMvc
public class ShopControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @Test
    public void testShopApiWorkflow() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

        // 1. 获取店铺信息（应该返回默认信息）
        mockMvc.perform(get("/api/v1/shop/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").exists());

        // 2. 更新店铺信息
        Shop updateShop = new Shop();
        updateShop.setName("蔓莎公主摄影工作室");
        updateShop.setAddress("北京市朝阳区XX路XX号");
        updateShop.setBusinessHours("09:00-21:00");
        updateShop.setNotice("欢迎光临！");
        updateShop.setLatitude(new BigDecimal("39.9042"));
        updateShop.setLongitude(new BigDecimal("116.4074"));
        updateShop.setImages(Arrays.asList("https://example.com/image1.jpg"));
        updateShop.setTags(Arrays.asList("写真", "证件照"));

        mockMvc.perform(put("/api/v1/shop/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateShop)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // 3. 添加轮播图片
        mockMvc.perform(post("/api/v1/shop/images")
                .param("imageUrl", "https://example.com/new-image.jpg"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // 4. 更新店铺公告
        mockMvc.perform(put("/api/v1/shop/notice")
                .param("notice", "最新公告：本月证件照8折优惠！"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // 5. 验证参数验证 - 无效营业时间
        Shop invalidShop = new Shop();
        invalidShop.setName("测试店铺");
        invalidShop.setBusinessHours("9:00-21:00"); // 格式错误

        mockMvc.perform(put("/api/v1/shop/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidShop)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }
}