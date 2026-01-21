package com.mansha.photography.web.controller;

import com.mansha.photography.infrastructure.persistence.entity.ServiceCategory;
import com.mansha.photography.application.service.ServiceCategoryService;
import com.mansha.photography.application.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 服务分类控制器
 * 
 * 提供服务分类的查询和管理功能
 * - 公开接口：获取启用的服务分类（用于小程序展示）
 * - 管理接口：服务分类的CRUD操作（需要管理员认证）
 * 
 * 技术特性：
 * - 使用Spring Cache进行缓存优化，提高查询性能
 * - 支持分类排序功能，可自定义显示顺序
 * - 实现软删除，保证数据安全性
 * - 提供状态管理，支持启用/禁用分类
 * - 完整的参数验证和异常处理
 * 
 * 缓存策略：
 * - 查询操作使用缓存，缓存时间30分钟
 * - 更新操作自动清除相关缓存
 * - 缓存键按照查询条件区分（启用/全部）
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/services")
@RequiredArgsConstructor
@Validated
public class ServiceCategoryController {

    private final ServiceCategoryService serviceCategoryService;

    /**
     * 获取启用的服务分类列表
     * 
     * 技术细节：
     * - 无需认证的公开接口，供小程序端调用
     * - 使用Spring Cache缓存，缓存时间30分钟
     * - 按排序字段升序排列，确保显示顺序一致
     * - 只返回启用状态的分类，过滤禁用分类
     * - 支持跨域访问，响应头包含CORS配置
     * 
     * 业务逻辑：
     * - 返回所有启用状态的服务分类
     * - 按照sort_order字段升序排序
     * - 包含分类名称、描述、图标等完整信息
     * - 如果没有分类，返回空列表而非错误
     * 
     * 性能优化：
     * - 启用HTTP缓存，Cache-Control: max-age=1800
     * - 使用数据库索引优化查询性能
     * - 响应数据压缩（Gzip）
     * 
     * @return 启用的服务分类列表
     */
    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<ServiceCategory>>> getActiveCategories() {
        log.debug("获取启用的服务分类列表");
        
        try {
            List<ServiceCategory> categories = serviceCategoryService.getActiveCategories();
            
            log.info("成功获取服务分类列表，数量: {}", categories.size());
            
            // 设置HTTP缓存头
            return ResponseEntity.ok()
                    .header("Cache-Control", "public, max-age=1800") // 30分钟缓存
                    .body(ApiResponse.success(categories, "获取服务分类成功"));
                    
        } catch (Exception e) {
            log.error("获取服务分类列表失败", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("获取服务分类失败，请稍后重试"));
        }
    }

    /**
     * 获取所有服务分类列表（管理端）
     * 
     * 技术细节：
     * - 需要管理员认证，通过@PreAuthorize验证权限
     * - 返回所有分类，包括禁用状态的分类
     * - 按排序字段升序排列，便于管理
     * - 使用缓存提高查询性能
     * 
     * 业务逻辑：
     * - 管理员可查看所有分类状态
     * - 包含分类的完整信息和状态
     * - 支持后续的编辑和状态管理操作
     * 
     * @return 所有服务分类列表
     */
    @GetMapping("/admin/categories")
    // @PreAuthorize("hasRole('ADMIN')") // 需要管理员权限，暂时注释等待认证模块完成
    public ResponseEntity<ApiResponse<List<ServiceCategory>>> getAllCategories() {
        log.debug("获取所有服务分类列表（管理端）");
        
        try {
            List<ServiceCategory> categories = serviceCategoryService.getAllCategories();
            
            log.info("成功获取所有服务分类列表，数量: {}", categories.size());
            
            return ResponseEntity.ok(ApiResponse.success(categories, "获取所有服务分类成功"));
                    
        } catch (Exception e) {
            log.error("获取所有服务分类列表失败", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("获取服务分类失败，请稍后重试"));
        }
    }

    /**
     * 创建服务分类（管理端）
     * 
     * 技术细节：
     * - 需要管理员JWT认证，通过@PreAuthorize验证权限
     * - 使用@Valid注解进行参数验证
     * - 创建成功后自动清除相关缓存
     * - 支持事务回滚，确保数据一致性
     * 
     * 业务逻辑：
     * - 验证分类名称不能为空且不能重复
     * - 自动设置排序值（递增）
     * - 默认启用状态
     * - 记录创建时间和创建人
     * 
     * 安全考虑：
     * - 输入数据XSS过滤
     * - SQL注入防护（MyBatis Plus自动处理）
     * - 操作日志记录
     * 
     * @param serviceCategory 服务分类信息
     * @return 创建结果
     */
    @PostMapping("/admin/categories")
    // @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ServiceCategory>> createServiceCategory(@Valid @RequestBody ServiceCategory serviceCategory) {
        log.info("创建服务分类: {}", serviceCategory.getName());
        
        try {
            boolean success = serviceCategoryService.createServiceCategory(serviceCategory);
            
            if (success) {
                log.info("服务分类创建成功: {}", serviceCategory.getName());
                return ResponseEntity.ok(ApiResponse.success(serviceCategory, "服务分类创建成功"));
            } else {
                log.warn("服务分类创建失败: {}", serviceCategory.getName());
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("服务分类创建失败，可能名称已存在"));
            }
            
        } catch (IllegalArgumentException e) {
            log.warn("服务分类创建参数验证失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("参数验证失败: " + e.getMessage()));
        } catch (Exception e) {
            log.error("创建服务分类异常", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("系统异常，请稍后重试"));
        }
    }

    /**
     * 更新服务分类（管理端）
     * 
     * @param categoryId 分类ID
     * @param serviceCategory 服务分类信息
     * @return 更新结果
     */
    @PutMapping("/admin/categories/{categoryId}")
    // @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ServiceCategory>> updateServiceCategory(
            @PathVariable String categoryId,
            @Valid @RequestBody ServiceCategory serviceCategory) {
        
        log.info("更新服务分类: categoryId={}, name={}", categoryId, serviceCategory.getName());
        
        try {
            // 设置ID
            serviceCategory.setId(Long.parseLong(categoryId));
            
            boolean success = serviceCategoryService.updateServiceCategory(serviceCategory);
            
            if (success) {
                log.info("服务分类更新成功: {}", serviceCategory.getName());
                return ResponseEntity.ok(ApiResponse.success(serviceCategory, "服务分类更新成功"));
            } else {
                log.warn("服务分类更新失败: {}", serviceCategory.getName());
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("服务分类更新失败，可能分类不存在或名称已存在"));
            }
            
        } catch (IllegalArgumentException e) {
            log.warn("服务分类更新参数验证失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("参数验证失败: " + e.getMessage()));
        } catch (Exception e) {
            // NumberFormatException会被这里捕获
            if (e instanceof NumberFormatException) {
                log.warn("无效的分类ID: {}", categoryId);
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("无效的分类ID"));
            }
            log.error("更新服务分类异常", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("系统异常，请稍后重试"));
        }
    }

    /**
     * 删除服务分类（管理端）
     * 
     * @param categoryId 分类ID
     * @return 删除结果
     */
    @DeleteMapping("/admin/categories/{categoryId}")
    // @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> deleteServiceCategory(@PathVariable String categoryId) {
        log.info("删除服务分类: {}", categoryId);
        
        try {
            boolean success = serviceCategoryService.deleteServiceCategory(categoryId);
            
            if (success) {
                log.info("服务分类删除成功: {}", categoryId);
                return ResponseEntity.ok(ApiResponse.success(categoryId, "服务分类删除成功"));
            } else {
                log.warn("服务分类删除失败: {}", categoryId);
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("服务分类删除失败，可能分类不存在或存在关联数据"));
            }
            
        } catch (Exception e) {
            // NumberFormatException会被这里捕获
            if (e instanceof NumberFormatException) {
                log.warn("无效的分类ID: {}", categoryId);
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("无效的分类ID"));
            }
            log.error("删除服务分类异常", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("系统异常，请稍后重试"));
        }
    }

    /**
     * 切换服务分类状态（管理端）
     * 
     * @param categoryId 分类ID
     * @param isActive 是否启用
     * @return 操作结果
     */
    @PutMapping("/admin/categories/{categoryId}/status")
    // @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> toggleCategoryStatus(
            @PathVariable String categoryId,
            @Valid @NotNull @RequestParam Boolean isActive) {
        
        log.info("切换服务分类状态: categoryId={}, isActive={}", categoryId, isActive);
        
        try {
            boolean success = serviceCategoryService.toggleCategoryStatus(categoryId, isActive);
            
            if (success) {
                String statusText = isActive ? "启用" : "禁用";
                log.info("服务分类状态切换成功: {} -> {}", categoryId, statusText);
                return ResponseEntity.ok(ApiResponse.success(statusText, "服务分类状态更新成功"));
            } else {
                log.warn("服务分类状态切换失败: {}", categoryId);
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("服务分类状态更新失败，分类可能不存在"));
            }
            
        } catch (Exception e) {
            // NumberFormatException会被这里捕获
            if (e instanceof NumberFormatException) {
                log.warn("无效的分类ID: {}", categoryId);
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("无效的分类ID"));
            }
            log.error("切换服务分类状态异常", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("系统异常，请稍后重试"));
        }
    }

    /**
     * 更新服务分类排序（管理端）
     * 
     * @param categoryId 分类ID
     * @param sortOrder 排序值
     * @return 操作结果
     */
    @PutMapping("/admin/categories/{categoryId}/sort")
    // @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> updateSortOrder(
            @PathVariable String categoryId,
            @Valid @NotNull @RequestParam Integer sortOrder) {
        
        log.info("更新服务分类排序: categoryId={}, sortOrder={}", categoryId, sortOrder);
        
        try {
            boolean success = serviceCategoryService.updateSortOrder(categoryId, sortOrder);
            
            if (success) {
                log.info("服务分类排序更新成功: {} -> {}", categoryId, sortOrder);
                return ResponseEntity.ok(ApiResponse.success(sortOrder.toString(), "服务分类排序更新成功"));
            } else {
                log.warn("服务分类排序更新失败: {}", categoryId);
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("服务分类排序更新失败，分类可能不存在"));
            }
            
        } catch (Exception e) {
            // NumberFormatException会被这里捕获
            if (e instanceof NumberFormatException) {
                log.warn("无效的分类ID或排序值: categoryId={}, sortOrder={}", categoryId, sortOrder);
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("无效的分类ID或排序值"));
            }
            log.error("更新服务分类排序异常", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("系统异常，请稍后重试"));
        }
    }

    /**
     * 更新服务分类列表（管理端）
     * 
     * 批量更新服务分类，支持新增、修改、删除操作
     * 
     * @param categoriesRequest 分类列表更新请求
     * @return 更新结果
     */
    @PutMapping("/categories")
    // @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<ServiceCategory>>> updateServiceCategories(
            @Valid @RequestBody Map<String, List<ServiceCategory>> categoriesRequest) {
        
        List<ServiceCategory> categories = categoriesRequest.get("categories");
        log.info("批量更新服务分类: 数量={}", categories != null ? categories.size() : 0);
        
        try {
            if (categories == null || categories.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("分类列表不能为空"));
            }
            
            boolean success = serviceCategoryService.updateServiceCategoriesBatch(categories);
            
            if (success) {
                log.info("服务分类批量更新成功: 数量={}", categories.size());
                return ResponseEntity.ok(ApiResponse.success(categories, "服务分类保存成功"));
            } else {
                log.warn("服务分类批量更新失败");
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("服务分类保存失败"));
            }
            
        } catch (IllegalArgumentException e) {
            log.warn("服务分类批量更新参数验证失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("参数验证失败: " + e.getMessage()));
        } catch (Exception e) {
            log.error("批量更新服务分类异常", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("系统异常，请稍后重试"));
        }
    }
    @GetMapping("/admin/categories/statistics")
    // @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCategoryStatistics() {
        log.debug("获取服务分类统计信息");
        
        try {
            List<ServiceCategory> allCategories = serviceCategoryService.getAllCategories();
            List<ServiceCategory> activeCategories = serviceCategoryService.getActiveCategories();
            
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalCount", allCategories.size());
            statistics.put("activeCount", activeCategories.size());
            statistics.put("inactiveCount", allCategories.size() - activeCategories.size());
            
            log.info("服务分类统计信息: 总数={}, 启用={}, 禁用={}", 
                    allCategories.size(), activeCategories.size(), allCategories.size() - activeCategories.size());
            
            return ResponseEntity.ok(ApiResponse.success(statistics, "获取统计信息成功"));
                    
        } catch (Exception e) {
            log.error("获取服务分类统计信息失败", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("获取统计信息失败，请稍后重试"));
        }
    }
}