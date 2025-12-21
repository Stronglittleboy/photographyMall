package com.mansha.photography.controller;

import com.mansha.photography.dto.ApiResponse;
import com.mansha.photography.dto.ServiceItemDTO;
import com.mansha.photography.entity.ServiceCategory;
import com.mansha.photography.entity.ServiceItem;
import com.mansha.photography.service.ServiceItemService;
import com.mansha.photography.service.ServiceCategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 服务相关Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/services")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ServiceController {

    private final ServiceItemService serviceItemService;
    private final ServiceCategoryService serviceCategoryService;

    /**
     * 获取优惠信息
     */
    @GetMapping("/discounts")
    public ResponseEntity<ApiResponse<List<ServiceItem>>> getDiscounts() {
        log.info("获取优惠信息请求");
        
        try {
            List<ServiceItem> discounts = serviceItemService.getDiscountItems();
            return ResponseEntity.ok(ApiResponse.success(discounts, "获取优惠信息成功"));
        } catch (Exception e) {
            log.error("获取优惠信息失败", e);
            // 返回默认优惠数据
            List<ServiceItem> defaultDiscounts = createDefaultDiscounts();
            return ResponseEntity.ok(ApiResponse.success(defaultDiscounts, "获取优惠信息成功（默认数据）"));
        }
    }

    /**
     * 获取商品分类
     */
    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<ServiceCategory>>> getCategories() {
        log.info("获取商品分类请求");
        
        try {
            List<ServiceCategory> categories = serviceCategoryService.getActiveCategories();
            return ResponseEntity.ok(ApiResponse.success(categories, "获取商品分类成功"));
        } catch (Exception e) {
            log.error("获取商品分类失败", e);
            // 返回默认分类数据
            List<ServiceCategory> defaultCategories = createDefaultCategories();
            return ResponseEntity.ok(ApiResponse.success(defaultCategories, "获取商品分类成功（默认数据）"));
        }
    }

    /**
     * 获取预约服务
     */
    @GetMapping("/booking")
    public ResponseEntity<ApiResponse<List<ServiceItem>>> getBookingServices() {
        log.info("获取预约服务请求");
        
        try {
            List<ServiceItem> services = serviceItemService.getActiveServiceItems();
            return ResponseEntity.ok(ApiResponse.success(services, "获取预约服务成功"));
        } catch (Exception e) {
            log.error("获取预约服务失败", e);
            // 返回默认服务数据
            List<ServiceItem> defaultServices = createDefaultServices();
            return ResponseEntity.ok(ApiResponse.success(defaultServices, "获取预约服务成功（默认数据）"));
        }
    }

    /**
     * 获取服务详情
     */
    @GetMapping("/booking/{id}")
    public ResponseEntity<ApiResponse<ServiceItem>> getServiceDetail(@PathVariable String id) {
        log.info("获取服务详情请求: {}", id);
        
        try {
            ServiceItem service = serviceItemService.getById(id);
            if (service != null) {
                return ResponseEntity.ok(ApiResponse.success(service, "获取服务详情成功"));
            } else {
                return ResponseEntity.ok(ApiResponse.error("服务不存在"));
            }
        } catch (Exception e) {
            log.error("获取服务详情失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取服务详情失败"));
        }
    }
    
    /**
     * 创建默认优惠数据
     */
    private List<ServiceItem> createDefaultDiscounts() {
        List<ServiceItem> discounts = new ArrayList<>();
        
        ServiceItem discount1 = new ServiceItem();
        discount1.setId(1L);
        discount1.setName("经典四套主题婚纱摄影");
        discount1.setDescription("拍摄尽早预约档期，并制定拍摄...");
        discount1.setPrice(new BigDecimal("4988"));
        discount1.setOriginalPrice(new BigDecimal("19600"));
        discount1.setValidTime("全时段可用");
        discount1.setImageUrl("/img/微信图片_20251218140941_185_1433.jpg");
        discounts.add(discount1);
        
        ServiceItem discount2 = new ServiceItem();
        discount2.setId(2L);
        discount2.setName("肖像形象摄影");
        discount2.setDescription("拍摄前沟通拍摄要求，提前阐述...");
        discount2.setPrice(new BigDecimal("300"));
        discount2.setOriginalPrice(new BigDecimal("800"));
        discount2.setValidTime("全时段可用");
        discount2.setImageUrl("/img/微信图片_20251218140942_186_1433.jpg");
        discounts.add(discount2);
        
        return discounts;
    }
    
    /**
     * 创建默认分类数据
     */
    private List<ServiceCategory> createDefaultCategories() {
        List<ServiceCategory> categories = new ArrayList<>();
        
        ServiceCategory category1 = new ServiceCategory();
        category1.setId(1L);
        category1.setName("经典婚纱摄影");
        category1.setDescription("专业婚纱摄影服务");
        categories.add(category1);
        
        ServiceCategory category2 = new ServiceCategory();
        category2.setId(2L);
        category2.setName("个人写真");
        category2.setDescription("个人艺术写真拍摄");
        categories.add(category2);
        
        return categories;
    }
    
    /**
     * 创建默认服务数据
     */
    private List<ServiceItem> createDefaultServices() {
        List<ServiceItem> services = new ArrayList<>();
        
        ServiceItem service1 = new ServiceItem();
        service1.setId(1L);
        service1.setName("通用证件快照");
        service1.setDescription("拍摄尽早预约，提出拍摄要求");
        service1.setPrice(new BigDecimal("40"));
        service1.setDuration(30);
        service1.setValidTime("全时段可用");
        service1.setImageUrl("/img/微信图片_20251218140955_194_1433.jpg");
        services.add(service1);
        
        ServiceItem service2 = new ServiceItem();
        service2.setId(2L);
        service2.setName("主题婚纱摄影");
        service2.setDescription("多套主题婚纱拍摄");
        service2.setPrice(new BigDecimal("3988"));
        service2.setDuration(360);
        service2.setValidTime("全时段可用");
        service2.setImageUrl("/img/微信图片_20251218141003_197_1433.jpg");
        services.add(service2);
        
        return services;
    }
}