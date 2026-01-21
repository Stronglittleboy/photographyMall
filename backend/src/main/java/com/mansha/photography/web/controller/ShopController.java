package com.mansha.photography.web.controller;

import com.mansha.photography.application.dto.ShopInfoDTO;
import com.mansha.photography.application.converter.ShopConverter;
import com.mansha.photography.domain.model.ShopDomain;
import com.mansha.photography.infrastructure.persistence.entity.ImageResource;
import com.mansha.photography.application.service.ShopService;
import com.mansha.photography.application.service.ImageResourceService;
import com.mansha.photography.application.dto.ApiResponse;
import com.mansha.photography.application.dto.NoticeAndHoursRequest;
import com.mansha.photography.shared.util.UrlUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 店铺信息控制器 - L1入口层用户交互入口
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
    private final UrlUtil urlUtil;

    /**
     * 获取店铺基本信息
     *
     * @return 店铺信息DTO
     */
    @GetMapping("/info")
    public ResponseEntity<ApiResponse<ShopInfoDTO>> getShopInfo() {
        log.debug("获取店铺基本信息");

        try {
            // L1 -> L3: Controller调用Service获取领域模型
            ShopDomain shopDomain = shopService.getShopInfo();

            // L3 -> L2: 领域模型转换为DTO
            ShopInfoDTO shopDTO = ShopConverter.domainToDTO(shopDomain);
            
            // 统一处理图片URL - 将相对路径转换为完整URL
            if (shopDTO.getImages() != null && !shopDTO.getImages().isEmpty()) {
                java.util.List<String> fullUrls = urlUtil.buildFullUrls(shopDTO.getImages());
                shopDTO.setImages(fullUrls);
                log.debug("已转换图片URL数量: {}", fullUrls.size());
            }

            return ResponseEntity.ok()
                    .header("Cache-Control", "public, max-age=1800")
                    .body(ApiResponse.success(shopDTO, "获取店铺信息成功"));

        } catch (Exception e) {
            log.error("获取店铺信息失败", e);
            // 返回默认店铺信息作为降级方案
            ShopInfoDTO defaultShop = createDefaultShopDTO();
            // 处理默认数据的图片URL
            if (defaultShop.getImages() != null && !defaultShop.getImages().isEmpty()) {
                java.util.List<String> fullUrls = urlUtil.buildFullUrls(defaultShop.getImages());
                defaultShop.setImages(fullUrls);
            }
            return ResponseEntity.ok()
                    .body(ApiResponse.success(defaultShop, "获取店铺信息成功（默认数据）"));
        }
    }

    /**
     * 更新店铺信息
     *
     * @param shopDTO 店铺信息DTO
     * @return 更新结果
     */
    @PutMapping("/info")
    public ApiResponse<Boolean> updateShopInfo(@Valid @RequestBody ShopInfoDTO shopDTO) {
        log.debug("更新店铺信息: {}", shopDTO.getName());

        try {
            // 验证DTO数据
            validateShopDTO(shopDTO);

            // L2 -> L3: DTO转换为领域模型
            ShopDomain shopDomain = ShopConverter.dtoToDomain(shopDTO);

            // 业务逻辑验证
            if (!shopDomain.isValidCoordinates()) {
                return ApiResponse.error("坐标信息不正确");
            }

            if (!shopDomain.isValidBusinessHours()) {
                return ApiResponse.error("营业时间格式不正确");
            }

            if (!shopDomain.isValidImageCount()) {
                return ApiResponse.error("轮播图片数量不能超过10张");
            }

            // L1 -> L3: Controller调用Service执行业务逻辑
            boolean result = shopService.updateShopInfo(shopDomain);

            if (result) {
                return ApiResponse.success(true, "更新成功");
            } else {
                return ApiResponse.error("更新失败");
            }

        } catch (IllegalArgumentException e) {
            log.warn("店铺信息验证失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        } catch (Exception e) {
            log.error("更新店铺信息失败", e);
            return ApiResponse.error("更新失败");
        }
    }

    /**
     * 添加轮播图片
     *
     * @param imageUrl 图片URL
     * @return 添加结果
     */
    @PostMapping("/addCarouselImage")
    public ApiResponse<Boolean> addCarouselImage(@RequestParam("imageUrl") String imageUrl) {
        log.debug("添加轮播图片: {}", imageUrl);

        try {
            // 验证图片URL
            if (imageUrl == null || imageUrl.trim().isEmpty()) {
                return ApiResponse.error("图片URL不能为空");
            }

            // 添加到轮播图列表
            boolean result = shopService.addCarouselImage(imageUrl.trim());

            if (result) {
                log.info("轮播图片添加成功: {}", imageUrl);
                return ApiResponse.success(true, "添加成功");
            } else {
                return ApiResponse.error("添加轮播图失败");
            }

        } catch (Exception e) {
            log.error("添加轮播图片失败: {}", e.getMessage(), e);
            return ApiResponse.error("添加失败: " + e.getMessage());
        }
    }

    /**
     * 删除轮播图片
     *
     * @param imageUrl 图片URL
     * @return 删除结果
     */
    @DeleteMapping("/images")
    public ApiResponse<Boolean> deleteCarouselImage(@RequestParam("imageUrl") String imageUrl) {
        log.debug("删除轮播图片: {}", imageUrl);

        try {
            boolean result = shopService.removeCarouselImage(imageUrl);

            if (result) {
                return ApiResponse.success(true, "删除成功");
            } else {
                return ApiResponse.error("删除失败");
            }

        } catch (Exception e) {
            log.error("删除轮播图片失败", e);
            return ApiResponse.error("删除失败");
        }
    }

    /**
     * 更新店铺公告和营业时间
     *
     * @param request 更新请求
     * @return 更新结果
     */
    @PutMapping("/notice-hours")
    public ApiResponse<Boolean> updateNoticeAndHours(@Valid @RequestBody NoticeAndHoursRequest request) {
        log.debug("更新店铺公告和营业时间");

        try {
            boolean result = shopService.updateNoticeAndBusinessHours(
                    request.getNotice(),
                    request.getBusinessHours()
            );

            if (result) {
                return ApiResponse.success(true, "更新成功");
            } else {
                return ApiResponse.error("更新失败");
            }

        } catch (Exception e) {
            log.error("更新店铺公告和营业时间失败", e);
            return ApiResponse.error("更新失败");
        }
    }

    /**
     * 创建默认店铺DTO
     */
    private ShopInfoDTO createDefaultShopDTO() {
        return ShopInfoDTO.builder()
                .id(1L)
                .name("蔓莎公主摄影工作室")
                .address("北京市朝阳区XX路XX号")
                .businessHours("9:00-21:00")
                .notice("欢迎光临蔓莎公主摄影工作室！营业时间：9:00-21:00")
                .guide("地铁1号线XX站A出口步行5分钟")
                .parking("门口免费停车位10个")
                .tags(Arrays.asList("写真", "证件照", "全家福", "情侣照"))
                .images(Arrays.asList(
                        "/img/微信图片_20251218140937_180_1433.jpg",
                        "/img/微信图片_20251218140938_181_1433.jpg",
                        "/img/微信图片_20251218140939_182_1433.jpg",
                        "/img/微信图片_20251218140940_184_1433.jpg",
                        "/img/微信图片_20251218140941_185_1433.jpg"
                ))
                .build();
    }

    /**
     * 验证店铺DTO数据
     */
    private void validateShopDTO(ShopInfoDTO shopDTO) {
        if (shopDTO == null) {
            throw new IllegalArgumentException("店铺信息不能为空");
        }

        if (shopDTO.getName() == null || shopDTO.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("店铺名称不能为空");
        }

        if (shopDTO.getName().length() > 100) {
            throw new IllegalArgumentException("店铺名称不能超过100个字符");
        }

        if (shopDTO.getAddress() != null && shopDTO.getAddress().length() > 500) {
            throw new IllegalArgumentException("店铺地址不能超过500个字符");
        }

        if (shopDTO.getNotice() != null && shopDTO.getNotice().length() > 500) {
            throw new IllegalArgumentException("店铺公告不能超过500个字符");
        }

        // 验证坐标范围
        if (shopDTO.getLatitude() != null) {
            if (shopDTO.getLatitude().compareTo(new BigDecimal("-90")) < 0 ||
                    shopDTO.getLatitude().compareTo(new BigDecimal("90")) > 0) {
                throw new IllegalArgumentException("纬度值必须在-90到90之间");
            }
        }

        if (shopDTO.getLongitude() != null) {
            if (shopDTO.getLongitude().compareTo(new BigDecimal("-180")) < 0 ||
                    shopDTO.getLongitude().compareTo(new BigDecimal("180")) > 0) {
                throw new IllegalArgumentException("经度值必须在-180到180之间");
            }
        }

        // 验证轮播图片数量
        if (shopDTO.getImages() != null && shopDTO.getImages().size() > 10) {
            throw new IllegalArgumentException("轮播图片数量不能超过10张");
        }
    }
}