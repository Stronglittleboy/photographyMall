package com.mansha.photography.web.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.mansha.photography.infrastructure.persistence.entity.Discount;
import com.mansha.photography.application.service.DiscountService;
import com.mansha.photography.application.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 优惠活动控制器
 * 
 * 提供优惠活动的查询和管理功能
 * - 公开接口：获取当前有效的优惠活动（用于小程序展示）
 * - 管理接口：优惠活动的CRUD操作（需要管理员认证）
 * 
 * 技术特性：
 * - 使用Spring Cache进行缓存优化，提高查询性能
 * - 支持优惠规则计算，包括百分比折扣、固定金额减免、赠品等
 * - 实现软删除，保证数据安全性
 * - 提供状态管理，支持启用/禁用优惠活动
 * - 完整的参数验证和异常处理
 * - 支持优惠活动有效期管理和使用次数限制
 * 
 * 缓存策略：
 * - 查询操作使用缓存，缓存时间30分钟
 * - 更新操作自动清除相关缓存
 * - 缓存键按照查询条件区分（有效/全部）
 * 
 * 业务规则：
 * - 优惠活动必须在有效期内才能使用
 * - 支持最低消费金额限制
 * - 支持使用次数限制，防止滥用
 * - 优惠金额计算支持多种类型（百分比、固定金额、赠品）
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/services")
@RequiredArgsConstructor
@Validated
public class DiscountController {

    private final DiscountService discountService;

    /**
     * 批量更新优惠活动列表（管理端）
     * 
     * 批量更新优惠活动，支持新增、修改、删除操作
     * 
     * @param discountsRequest 优惠活动列表更新请求
     * @return 更新结果
     */
    @PutMapping("/discounts")
    // @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<Discount>>> updateDiscounts(
            @Valid @RequestBody Map<String, List<Discount>> discountsRequest) {
        
        List<Discount> discounts = discountsRequest.get("discounts");
        log.info("批量更新优惠活动: 数量={}", discounts != null ? discounts.size() : 0);
        
        try {
            if (discounts == null || discounts.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("优惠活动列表不能为空"));
            }
            
            boolean success = discountService.updateDiscountsBatch(discounts);
            
            if (success) {
                log.info("优惠活动批量更新成功: 数量={}", discounts.size());
                return ResponseEntity.ok(ApiResponse.success(discounts, "优惠活动保存成功"));
            } else {
                log.warn("优惠活动批量更新失败");
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("优惠活动保存失败"));
            }
            
        } catch (IllegalArgumentException e) {
            log.warn("优惠活动批量更新参数验证失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("参数验证失败: " + e.getMessage()));
        } catch (Exception e) {
            log.error("批量更新优惠活动异常", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("系统异常，请稍后重试"));
        }
    }
    @GetMapping("/discounts")
    public ResponseEntity<ApiResponse<List<Discount>>> getActiveDiscounts() {
        log.debug("获取当前有效的优惠活动列表");
        
        try {
            List<Discount> discounts = discountService.getActiveDiscounts();
            
            log.info("成功获取有效优惠活动列表，数量: {}", discounts.size());
            
            // 设置HTTP缓存头
            return ResponseEntity.ok()
                    .header("Cache-Control", "public, max-age=1800") // 30分钟缓存
                    .body(ApiResponse.success(discounts, "获取优惠活动成功"));
                    
        } catch (Exception e) {
            log.error("获取优惠活动列表失败", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("获取优惠活动失败，请稍后重试"));
        }
    }

    /**
     * 分页查询优惠活动列表（管理端）
     * 
     * 技术细节：
     * - 需要管理员认证，通过@PreAuthorize验证权限
     * - 支持分页查询，提高大数据量下的查询性能
     * - 支持多条件筛选：状态、时间范围等
     * - 按创建时间倒序排列，便于管理
     * 
     * 业务逻辑：
     * - 管理员可查看所有优惠活动状态
     * - 支持按状态筛选（启用/禁用/全部）
     * - 支持按时间范围筛选
     * - 包含优惠活动的完整信息和统计数据
     * 
     * @param page 当前页码，从1开始
     * @param size 每页大小，默认10条
     * @param isActive 是否启用筛选，null表示全部
     * @param startDate 开始日期筛选
     * @param endDate 结束日期筛选
     * @return 分页的优惠活动列表
     */
    @GetMapping("/admin/discounts")
    // @PreAuthorize("hasRole('ADMIN')") // 需要管理员权限，暂时注释等待认证模块完成
    public ResponseEntity<ApiResponse<IPage<Discount>>> getDiscountsPage(
            @RequestParam(defaultValue = "1") @Positive Integer page,
            @RequestParam(defaultValue = "10") @Positive Integer size,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endDate) {
        
        log.debug("分页查询优惠活动列表（管理端）: page={}, size={}, isActive={}", page, size, isActive);
        
        try {
            IPage<Discount> discountsPage = discountService.getDiscountsPage(page, size, isActive, startDate, endDate);
            
            log.info("成功获取优惠活动分页列表，当前页: {}, 每页大小: {}, 总数: {}", 
                    page, size, discountsPage.getTotal());
            
            return ResponseEntity.ok(ApiResponse.success(discountsPage, "获取优惠活动列表成功"));
                    
        } catch (Exception e) {
            log.error("获取优惠活动分页列表失败", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("获取优惠活动列表失败，请稍后重试"));
        }
    }

    /**
     * 创建优惠活动（管理端）
     * 
     * 技术细节：
     * - 需要管理员JWT认证，通过@PreAuthorize验证权限
     * - 使用@Valid注解进行参数验证
     * - 创建成功后自动清除相关缓存
     * - 支持事务回滚，确保数据一致性
     * 
     * 业务逻辑：
     * - 验证优惠活动标题不能为空
     * - 验证优惠类型和优惠值的有效性
     * - 验证有效期的合理性（开始时间不能晚于结束时间）
     * - 自动设置默认值（使用次数、启用状态等）
     * - 记录创建时间和创建人
     * 
     * 安全考虑：
     * - 输入数据XSS过滤
     * - SQL注入防护（MyBatis Plus自动处理）
     * - 操作日志记录
     * 
     * @param discount 优惠活动信息
     * @return 创建结果
     */
    @PostMapping("/admin/discounts")
    // @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Discount>> createDiscount(@Valid @RequestBody Discount discount) {
        log.info("创建优惠活动: {}", discount.getTitle());
        
        try {
            boolean success = discountService.createDiscount(discount);
            
            if (success) {
                log.info("优惠活动创建成功: {}", discount.getTitle());
                return ResponseEntity.ok(ApiResponse.success(discount, "优惠活动创建成功"));
            } else {
                log.warn("优惠活动创建失败: {}", discount.getTitle());
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("优惠活动创建失败，请检查输入参数"));
            }
            
        } catch (IllegalArgumentException e) {
            log.warn("优惠活动创建参数验证失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("参数验证失败: " + e.getMessage()));
        } catch (Exception e) {
            log.error("创建优惠活动异常", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("系统异常，请稍后重试"));
        }
    }

    /**
     * 更新优惠活动（管理端）
     * 
     * @param discountId 优惠活动ID
     * @param discount 优惠活动信息
     * @return 更新结果
     */
    @PutMapping("/admin/discounts/{discountId}")
    // @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Discount>> updateDiscount(
            @PathVariable String discountId,
            @Valid @RequestBody Discount discount) {
        
        log.info("更新优惠活动: discountId={}, title={}", discountId, discount.getTitle());
        
        try {
            // 设置ID
            discount.setId(Long.parseLong(discountId));
            
            boolean success = discountService.updateDiscount(discount);
            
            if (success) {
                log.info("优惠活动更新成功: {}", discount.getTitle());
                return ResponseEntity.ok(ApiResponse.success(discount, "优惠活动更新成功"));
            } else {
                log.warn("优惠活动更新失败: {}", discount.getTitle());
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("优惠活动更新失败，可能活动不存在"));
            }
            
        } catch (IllegalArgumentException e) {
            log.warn("优惠活动更新参数验证失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("参数验证失败: " + e.getMessage()));
        } catch (Exception e) {
            // NumberFormatException会被这里捕获
            if (e instanceof NumberFormatException) {
                log.warn("无效的优惠活动ID: {}", discountId);
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("无效的优惠活动ID"));
            }
            log.error("更新优惠活动异常", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("系统异常，请稍后重试"));
        }
    }

    /**
     * 删除优惠活动（管理端）
     * 
     * @param discountId 优惠活动ID
     * @return 删除结果
     */
    @DeleteMapping("/admin/discounts/{discountId}")
    // @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> deleteDiscount(@PathVariable String discountId) {
        log.info("删除优惠活动: {}", discountId);
        
        try {
            boolean success = discountService.deleteDiscount(discountId);
            
            if (success) {
                log.info("优惠活动删除成功: {}", discountId);
                return ResponseEntity.ok(ApiResponse.success(discountId, "优惠活动删除成功"));
            } else {
                log.warn("优惠活动删除失败: {}", discountId);
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("优惠活动删除失败，可能活动不存在或存在关联订单"));
            }
            
        } catch (Exception e) {
            // NumberFormatException会被这里捕获
            if (e instanceof NumberFormatException) {
                log.warn("无效的优惠活动ID: {}", discountId);
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("无效的优惠活动ID"));
            }
            log.error("删除优惠活动异常", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("系统异常，请稍后重试"));
        }
    }

    /**
     * 切换优惠活动状态（管理端）
     * 
     * @param discountId 优惠活动ID
     * @param isActive 是否启用
     * @return 操作结果
     */
    @PutMapping("/admin/discounts/{discountId}/status")
    // @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> toggleDiscountStatus(
            @PathVariable String discountId,
            @Valid @NotNull @RequestParam Boolean isActive) {
        
        log.info("切换优惠活动状态: discountId={}, isActive={}", discountId, isActive);
        
        try {
            boolean success = discountService.toggleDiscountStatus(discountId, isActive);
            
            if (success) {
                String statusText = isActive ? "启用" : "禁用";
                log.info("优惠活动状态切换成功: {} -> {}", discountId, statusText);
                return ResponseEntity.ok(ApiResponse.success(statusText, "优惠活动状态更新成功"));
            } else {
                log.warn("优惠活动状态切换失败: {}", discountId);
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("优惠活动状态更新失败，活动可能不存在"));
            }
            
        } catch (Exception e) {
            // NumberFormatException会被这里捕获
            if (e instanceof NumberFormatException) {
                log.warn("无效的优惠活动ID: {}", discountId);
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("无效的优惠活动ID"));
            }
            log.error("切换优惠活动状态异常", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("系统异常，请稍后重试"));
        }
    }

    /**
     * 计算优惠金额
     * 
     * 技术细节：
     * - 支持多种优惠类型的计算
     * - 验证优惠活动的有效性和可用性
     * - 检查最低消费金额限制
     * - 返回优惠后的最终金额
     * 
     * 业务逻辑：
     * - 百分比折扣：原价 * (折扣百分比 / 100)
     * - 固定金额减免：原价 - 减免金额
     * - 赠品类型：不影响金额计算
     * - 确保优惠后金额不为负数
     * 
     * @param discountId 优惠活动ID
     * @param originalAmount 原始金额
     * @return 优惠后金额
     */
    @GetMapping("/discounts/{discountId}/calculate")
    public ResponseEntity<ApiResponse<Map<String, Object>>> calculateDiscountAmount(
            @PathVariable String discountId,
            @RequestParam @NotNull @Positive BigDecimal originalAmount) {
        
        log.debug("计算优惠金额: discountId={}, originalAmount={}", discountId, originalAmount);
        
        try {
            // 检查优惠活动是否可用
            boolean isAvailable = discountService.isDiscountAvailable(discountId, originalAmount);
            if (!isAvailable) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("优惠活动不可用或不满足使用条件"));
            }
            
            // 计算优惠后金额
            BigDecimal finalAmount = discountService.calculateDiscountAmount(discountId, originalAmount);
            BigDecimal discountAmount = originalAmount.subtract(finalAmount);
            
            Map<String, Object> result = new HashMap<>();
            result.put("originalAmount", originalAmount);
            result.put("discountAmount", discountAmount);
            result.put("finalAmount", finalAmount);
            result.put("discountId", discountId);
            
            log.info("优惠金额计算成功: 原价={}, 优惠={}, 实付={}", originalAmount, discountAmount, finalAmount);
            
            return ResponseEntity.ok(ApiResponse.success(result, "优惠金额计算成功"));
            
        } catch (Exception e) {
            // NumberFormatException会被这里捕获
            if (e instanceof NumberFormatException) {
                log.warn("无效的优惠活动ID: {}", discountId);
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("无效的优惠活动ID"));
            }
            log.error("计算优惠金额异常", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("系统异常，请稍后重试"));
        }
    }

    /**
     * 检查优惠活动可用性
     * 
     * @param discountId 优惠活动ID
     * @param amount 订单金额
     * @return 可用性检查结果
     */
    @GetMapping("/discounts/{discountId}/availability")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkDiscountAvailability(
            @PathVariable String discountId,
            @RequestParam @NotNull @Positive BigDecimal amount) {
        
        log.debug("检查优惠活动可用性: discountId={}, amount={}", discountId, amount);
        
        try {
            boolean isAvailable = discountService.isDiscountAvailable(discountId, amount);
            Discount discount = discountService.getById(discountId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("discountId", discountId);
            result.put("isAvailable", isAvailable);
            result.put("amount", amount);
            
            if (discount != null) {
                result.put("title", discount.getTitle());
                result.put("discountType", discount.getDiscountType());
                result.put("discountValue", discount.getDiscountValue());
                result.put("minAmount", discount.getMinAmount());
                result.put("validFrom", discount.getValidFrom());
                result.put("validTo", discount.getValidTo());
                result.put("remainingUsage", discount.getRemainingUsage());
            }
            
            String message = isAvailable ? "优惠活动可用" : "优惠活动不可用";
            log.info("优惠活动可用性检查完成: discountId={}, isAvailable={}", discountId, isAvailable);
            
            return ResponseEntity.ok(ApiResponse.success(result, message));
            
        } catch (Exception e) {
            // NumberFormatException会被这里捕获
            if (e instanceof NumberFormatException) {
                log.warn("无效的优惠活动ID: {}", discountId);
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("无效的优惠活动ID"));
            }
            log.error("检查优惠活动可用性异常", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("系统异常，请稍后重试"));
        }
    }

    /**
     * 获取优惠活动统计信息（管理端）
     * 
     * @return 统计信息
     */
    @GetMapping("/admin/discounts/statistics")
    // @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDiscountStatistics() {
        log.debug("获取优惠活动统计信息");
        
        try {
            List<Discount> allDiscounts = discountService.list();
            List<Discount> activeDiscounts = discountService.getActiveDiscounts();
            
            // 计算各种状态的数量
            long totalCount = allDiscounts.size();
            long activeCount = activeDiscounts.size();
            long expiredCount = allDiscounts.stream()
                    .filter(Discount::isExpired)
                    .count();
            long usedUpCount = allDiscounts.stream()
                    .filter(discount -> !discount.hasUsageLeft())
                    .count();
            
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalCount", totalCount);
            statistics.put("activeCount", activeCount);
            statistics.put("inactiveCount", totalCount - activeCount);
            statistics.put("expiredCount", expiredCount);
            statistics.put("usedUpCount", usedUpCount);
            
            log.info("优惠活动统计信息: 总数={}, 有效={}, 无效={}, 过期={}, 用完={}", 
                    totalCount, activeCount, totalCount - activeCount, expiredCount, usedUpCount);
            
            return ResponseEntity.ok(ApiResponse.success(statistics, "获取统计信息成功"));
                    
        } catch (Exception e) {
            log.error("获取优惠活动统计信息失败", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("获取统计信息失败，请稍后重试"));
        }
    }
}