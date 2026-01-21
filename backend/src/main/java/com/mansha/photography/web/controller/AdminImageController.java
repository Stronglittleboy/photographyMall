package com.mansha.photography.web.controller;

import com.mansha.photography.infrastructure.persistence.entity.ImageResource;
import com.mansha.photography.application.service.ImageResourceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员图片管理控制器
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin/images")
@RequiredArgsConstructor
public class AdminImageController {

    private final ImageResourceService imageResourceService;

    /**
     * 上传图片
     */
    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam("category") String categoryStr,
            @RequestParam(value = "description", required = false) String description) {
        
        log.info("管理员上传图片: category={}, originalName={}", categoryStr, file.getOriginalFilename());
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 解析图片分类
            ImageResource.ImageCategory category = ImageResource.ImageCategory.valueOf(categoryStr.toUpperCase());
            
            // 上传图片
            ImageResource imageResource = imageResourceService.uploadImage(file, category, description);
            
            response.put("success", true);
            response.put("message", "图片上传成功");
            response.put("data", imageResource);
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            log.warn("图片上传参数错误: {}", e.getMessage());
            response.put("success", false);
            response.put("message", "参数错误: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
            
        } catch (Exception e) {
            log.error("图片上传失败", e);
            response.put("success", false);
            response.put("message", "图片上传失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * 根据分类获取图片列表
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<Map<String, Object>> getImagesByCategory(@PathVariable String category) {
        log.info("获取分类图片列表: {}", category);
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            ImageResource.ImageCategory imageCategory = ImageResource.ImageCategory.valueOf(category.toUpperCase());
            List<ImageResource> images = imageResourceService.getByCategory(imageCategory);
            
            response.put("success", true);
            response.put("message", "获取成功");
            response.put("data", images);
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            log.warn("无效的图片分类: {}", category);
            response.put("success", false);
            response.put("message", "无效的图片分类: " + category);
            return ResponseEntity.badRequest().body(response);
            
        } catch (Exception e) {
            log.error("获取分类图片列表失败", e);
            response.put("success", false);
            response.put("message", "获取失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * 获取所有图片列表
     */
    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> getAllImages() {
        log.info("获取所有图片列表");
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<ImageResource> images = imageResourceService.list();
            
            response.put("success", true);
            response.put("message", "获取成功");
            response.put("data", images);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("获取所有图片列表失败", e);
            response.put("success", false);
            response.put("message", "获取失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * 获取待同步的图片列表
     */
    @GetMapping("/pending-sync")
    public ResponseEntity<Map<String, Object>> getPendingSyncImages() {
        log.info("获取待同步图片列表");
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<ImageResource> images = imageResourceService.getPendingSyncImages();
            
            response.put("success", true);
            response.put("message", "获取成功");
            response.put("data", images);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("获取待同步图片列表失败", e);
            response.put("success", false);
            response.put("message", "获取失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * 更新图片同步状态
     */
    @PutMapping("/{imageId}/sync-status")
    public ResponseEntity<Map<String, Object>> updateSyncStatus(
            @PathVariable String imageId,
            @RequestParam("status") String statusStr) {
        
        log.info("更新图片同步状态: imageId={}, status={}", imageId, statusStr);
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            ImageResource.SyncStatus syncStatus = ImageResource.SyncStatus.valueOf(statusStr.toUpperCase());
            boolean success = imageResourceService.updateSyncStatus(imageId, syncStatus);
            
            if (success) {
                response.put("success", true);
                response.put("message", "同步状态更新成功");
            } else {
                response.put("success", false);
                response.put("message", "同步状态更新失败");
            }
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            log.warn("无效的同步状态: {}", statusStr);
            response.put("success", false);
            response.put("message", "无效的同步状态: " + statusStr);
            return ResponseEntity.badRequest().body(response);
            
        } catch (Exception e) {
            log.error("更新同步状态失败", e);
            response.put("success", false);
            response.put("message", "更新失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * 获取同步状态统计
     */
    @GetMapping("/sync-statistics")
    public ResponseEntity<Map<String, Object>> getSyncStatistics() {
        log.info("获取同步状态统计");
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            ImageResourceService.SyncStatusStatistics statistics = imageResourceService.getSyncStatusStatistics();
            
            response.put("success", true);
            response.put("message", "获取成功");
            response.put("data", statistics);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("获取同步状态统计失败", e);
            response.put("success", false);
            response.put("message", "获取失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * 删除图片
     */
    @DeleteMapping("/{imageId}")
    public ResponseEntity<Map<String, Object>> deleteImage(@PathVariable String imageId) {
        log.info("删除图片: {}", imageId);
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean success = imageResourceService.deleteImage(imageId);
            
            if (success) {
                response.put("success", true);
                response.put("message", "图片删除成功");
            } else {
                response.put("success", false);
                response.put("message", "图片删除失败");
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("删除图片失败", e);
            response.put("success", false);
            response.put("message", "删除失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * 获取图片分类枚举
     */
    @GetMapping("/categories")
    public ResponseEntity<Map<String, Object>> getImageCategories() {
        log.info("获取图片分类枚举");
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Map<String, String> categories = new HashMap<>();
            for (ImageResource.ImageCategory category : ImageResource.ImageCategory.values()) {
                categories.put(category.name(), category.getDescription());
            }
            
            response.put("success", true);
            response.put("message", "获取成功");
            response.put("data", categories);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("获取图片分类枚举失败", e);
            response.put("success", false);
            response.put("message", "获取失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}