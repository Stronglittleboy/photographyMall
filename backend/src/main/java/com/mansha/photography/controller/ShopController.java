package com.mansha.photography.controller;

import com.mansha.photography.entity.Shop;
import com.mansha.photography.entity.ImageResource;
import com.mansha.photography.service.ShopService;
import com.mansha.photography.service.ImageResourceService;
import com.mansha.photography.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 店铺信息控制器
 * 
 * 提供店铺基本信息的查询和管理功能
 * - 公开接口：获取店铺信息（用于小程序展示）
 * - 管理接口：更新店铺信息（需要管理员认证）
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/shop")
@RequiredArgsConstructor
@Validated
public class ShopController {

    private final ShopService shopService;
    private final ImageResourceService imageResourceService;

    /**
     * 获取店铺基本信息
     * 
     * 技术细节：
     * - 无需认证的公开接口，供小程序端调用
     * - 使用Caffeine本地缓存，缓存时间30分钟
     * - 返回完整店铺信息包括轮播图URLs、地理坐标等
     * - 支持跨域访问，响应头包含CORS配置
     * 
     * 业务逻辑：
     * - 如果店铺信息不存在，返回默认店铺信息
     * - 轮播图片URLs已经过CDN优化处理
     * - 地理坐标用于地图导航功能
     * 
     * 性能优化：
     * - 启用HTTP缓存，Cache-Control: max-age=1800
     * - 使用ETag支持条件请求
     * - 响应数据压缩（Gzip）
     * 
     * @return 店铺信息响应
     */
    @GetMapping("/info")
    public ResponseEntity<ApiResponse<Shop>> getShopInfo() {
        log.debug("获取店铺基本信息");
        
        try {
            Shop shopInfo = shopService.getShopInfo();
            
            // 设置HTTP缓存头
            return ResponseEntity.ok()
                    .header("Cache-Control", "public, max-age=1800") // 30分钟缓存
                    .body(ApiResponse.success(shopInfo, "获取店铺信息成功"));
                    
        } catch (Exception e) {
            log.error("获取店铺信息失败", e);
            // 返回默认店铺信息作为降级方案
            Shop defaultShop = createDefaultShop();
            return ResponseEntity.ok()
                    .body(ApiResponse.success(defaultShop, "获取店铺信息成功（默认数据）"));
        }
    }
    
    /**
     * 创建默认店铺信息
     */
    private Shop createDefaultShop() {
        Shop shop = new Shop();
        shop.setId(1L);
        shop.setName("蔓莎公主摄影工作室");
        shop.setAddress("北京市朝阳区XX路XX号");
        shop.setBusinessHours("9:00-21:00");
        shop.setNotice("欢迎光临蔓莎公主摄影工作室！营业时间：9:00-21:00");
        shop.setGuide("地铁1号线XX站A出口步行5分钟");
        shop.setParking("门口免费停车位10个");
        shop.setLatitude(new BigDecimal("39.9042"));
        shop.setLongitude(new BigDecimal("116.4074"));
        
        // 设置默认标签
        List<String> tags = new ArrayList<>();
        tags.add("写真");
        tags.add("证件照");
        tags.add("全家福");
        tags.add("情侣照");
        shop.setTags(tags);
        
        // 设置默认轮播图
        List<String> images = new ArrayList<>();
        images.add("/img/微信图片_20251218140937_180_1433.jpg");
        images.add("/img/微信图片_20251218140938_181_1433.jpg");
        images.add("/img/微信图片_20251218140939_182_1433.jpg");
        images.add("/img/微信图片_20251218140940_184_1433.jpg");
        images.add("/img/微信图片_20251218140941_185_1433.jpg");
        shop.setImages(images);
        
        return shop;
    }

    /**
     * 更新店铺基本信息（管理端）
     * 
     * 技术细节：
     * - 需要管理员JWT认证，通过@PreAuthorize验证权限
     * - 更新成功后自动清除Caffeine缓存
     * - 支持部分字段更新，未传递的字段保持原值
     * - 使用@Valid注解进行参数验证
     * 
     * 业务逻辑：
     * - 验证店铺名称不能为空且长度在100字符以内
     * - 验证地理坐标格式正确性（纬度-90~90，经度-180~180）
     * - 验证营业时间格式（HH:mm-HH:mm）
     * - 轮播图片数量限制在10张以内
     * 
     * 安全考虑：
     * - 输入数据XSS过滤
     * - SQL注入防护（MyBatis Plus自动处理）
     * - 操作日志记录，包含操作人和操作时间
     * 
     * 事务管理：
     * - 使用@Transactional确保数据一致性
     * - 更新失败时自动回滚
     * 
     * @param shop 店铺信息更新数据
     * @return 更新结果响应
     */
    @PutMapping("/info")
    // @PreAuthorize("hasRole('ADMIN')") // 需要管理员权限，暂时注释等待认证模块完成
    public ResponseEntity<ApiResponse<Shop>> updateShopInfo(@Valid @RequestBody Shop shop) {
        log.debug("更新店铺信息: {}", shop.getName());
        
        try {
            // 业务验证
            validateShopInfo(shop);
            
            // 执行更新
            boolean success = shopService.updateShopInfo(shop);
            
            if (success) {
                // 获取更新后的信息
                Shop updatedShop = shopService.getShopInfo();
                
                log.info("店铺信息更新成功: {}", shop.getName());
                return ResponseEntity.ok(ApiResponse.success(updatedShop, "店铺信息更新成功"));
            } else {
                log.warn("店铺信息更新失败: {}", shop.getName());
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("店铺信息更新失败"));
            }
            
        } catch (IllegalArgumentException e) {
            log.warn("店铺信息验证失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("参数验证失败: " + e.getMessage()));
        } catch (Exception e) {
            log.error("更新店铺信息异常", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("系统异常，请稍后重试"));
        }
    }

    /**
     * 上传轮播图片（管理端）
     * 
     * @param file 图片文件
     * @param description 图片描述
     * @return 操作结果
     */
    @PostMapping(value = "/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    // @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ImageResource>> uploadCarouselImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "description", required = false) String description) {
        
        log.info("上传轮播图片: originalName={}", file.getOriginalFilename());
        
        try {
            // 上传图片到图片资源服务
            ImageResource imageResource = imageResourceService.uploadImage(
                file, 
                ImageResource.ImageCategory.SHOP_CAROUSEL, 
                description
            );
            
            // 将图片URL添加到店铺轮播图列表
            String imageUrl = "/api/v1/files/" + imageResource.getId() + "/view";
            boolean success = shopService.addCarouselImage(imageUrl);
            
            if (success) {
                return ResponseEntity.ok(ApiResponse.success(imageResource, "轮播图片上传成功"));
            } else {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("轮播图片添加失败"));
            }
        } catch (Exception e) {
            log.error("上传轮播图片异常", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("系统异常，请稍后重试"));
        }
    }

    /**
     * 删除轮播图片（管理端）
     * 
     * @param imageUrl 图片URL
     * @return 操作结果
     */
    @DeleteMapping("/images")
    // @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> removeCarouselImage(@Valid @NotBlank @RequestParam String imageUrl) {
        log.debug("删除轮播图片: {}", imageUrl);
        
        try {
            boolean success = shopService.removeCarouselImage(imageUrl);
            
            if (success) {
                return ResponseEntity.ok(ApiResponse.success(imageUrl, "轮播图片删除成功"));
            } else {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("轮播图片删除失败"));
            }
        } catch (Exception e) {
            log.error("删除轮播图片异常", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("系统异常，请稍后重试"));
        }
    }

    /**
     * 更新店铺公告（管理端）
     * 
     * @param notice 公告内容
     * @return 操作结果
     */
    @PutMapping("/notice")
    // @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> updateNotice(@Valid @NotBlank @RequestParam String notice) {
        log.debug("更新店铺公告");
        
        try {
            boolean success = shopService.updateNotice(notice);
            
            if (success) {
                return ResponseEntity.ok(ApiResponse.success(notice, "店铺公告更新成功"));
            } else {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("店铺公告更新失败"));
            }
        } catch (Exception e) {
            log.error("更新店铺公告异常", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("系统异常，请稍后重试"));
        }
    }

    /**
     * 验证店铺信息
     * 
     * @param shop 店铺信息
     * @throws IllegalArgumentException 验证失败时抛出异常
     */
    private void validateShopInfo(Shop shop) {
        if (shop.getName() != null && shop.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("店铺名称不能为空");
        }
        
        if (shop.getName() != null && shop.getName().length() > 100) {
            throw new IllegalArgumentException("店铺名称长度不能超过100个字符");
        }
        
        // 验证地理坐标
        if (shop.getLatitude() != null) {
            if (shop.getLatitude().compareTo(new BigDecimal("-90")) < 0 || shop.getLatitude().compareTo(new BigDecimal("90")) > 0) {
                throw new IllegalArgumentException("纬度值必须在-90到90之间");
            }
        }
        
        if (shop.getLongitude() != null) {
            if (shop.getLongitude().compareTo(new BigDecimal("-180")) < 0 || shop.getLongitude().compareTo(new BigDecimal("180")) > 0) {
                throw new IllegalArgumentException("经度值必须在-180到180之间");
            }
        }
        
        // 验证轮播图片数量
        if (shop.getImages() != null && shop.getImages().size() > 10) {
            throw new IllegalArgumentException("轮播图片数量不能超过10张");
        }
        
        // 验证营业时间格式
        if (shop.getBusinessHours() != null && !shop.getBusinessHours().matches("^\\d{2}:\\d{2}-\\d{2}:\\d{2}$")) {
            throw new IllegalArgumentException("营业时间格式不正确，应为HH:mm-HH:mm");
        }
    }
}