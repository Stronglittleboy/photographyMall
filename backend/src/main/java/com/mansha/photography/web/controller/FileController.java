package com.mansha.photography.web.controller;

import com.mansha.photography.application.dto.ApiResponse;
import com.mansha.photography.infrastructure.persistence.entity.ImageResource;
import com.mansha.photography.application.service.ImageResourceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * 文件上传控制器
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
public class FileController {

    private final ImageResourceService imageResourceService;

    /**
     * 上传图片
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ImageResource>> uploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam("category") String categoryStr,
            @RequestParam(value = "description", required = false) String description) {
        
        log.info("接收图片上传请求: category={}, originalName={}, size={}", 
                categoryStr, file.getOriginalFilename(), file.getSize());
        
        try {
            // 解析图片分类
            ImageResource.ImageCategory category;
            try {
                category = ImageResource.ImageCategory.valueOf(categoryStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("无效的图片分类: " + categoryStr));
            }
            
            // 上传图片
            ImageResource imageResource = imageResourceService.uploadImage(file, category, description);
            
            log.info("图片上传成功: id={}, path={}", imageResource.getId(), imageResource.getRelativePath());
            return ResponseEntity.ok(ApiResponse.success(imageResource, "图片上传成功"));
            
        } catch (IllegalArgumentException e) {
            log.warn("图片上传参数错误: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("图片上传失败", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("图片上传失败: " + e.getMessage()));
        }
    }

    /**
     * 获取图片列表（按分类）
     */
    @GetMapping("/list")
    public ResponseEntity<ApiResponse<List<ImageResource>>> getImagesByCategory(
            @RequestParam("category") String categoryStr) {
        
        log.info("获取图片列表请求: category={}", categoryStr);
        
        try {
            // 解析图片分类
            ImageResource.ImageCategory category;
            try {
                category = ImageResource.ImageCategory.valueOf(categoryStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("无效的图片分类: " + categoryStr));
            }
            
            // 获取图片列表
            List<ImageResource> images = imageResourceService.getByCategory(category);
            
            return ResponseEntity.ok(ApiResponse.success(images, "获取图片列表成功"));
            
        } catch (Exception e) {
            log.error("获取图片列表失败", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("获取图片列表失败: " + e.getMessage()));
        }
    }

    /**
     * 查看图片文件
     */
    @GetMapping("/{id}/view")
    public ResponseEntity<Resource> viewImage(@PathVariable Long id) {
        log.debug("查看图片请求: id={}", id);
        
        try {
            // 从数据库查询图片信息
            ImageResource imageResource = imageResourceService.getById(id);
            
            if (imageResource == null) {
                log.warn("图片资源不存在: id={}", id);
                return createPlaceholderResponse();
            }
            
            // 构造文件路径 - 使用绝对路径 /app/uploads
            Path filePath = Paths.get("/app/uploads", imageResource.getRelativePath());
            
            log.debug("尝试访问文件路径: {}", filePath.toAbsolutePath());
            
            Resource resource = new UrlResource(filePath.toUri());
            
            if (resource.exists() && resource.isReadable()) {
                // 确定内容类型
                String contentType = imageResource.getMimeType();
                if (contentType == null) {
                    contentType = Files.probeContentType(filePath);
                    if (contentType == null) {
                        contentType = "image/png"; // 默认为PNG
                    }
                }
                
                log.debug("成功找到图片文件: {}, contentType: {}", filePath, contentType);
                
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CACHE_CONTROL, "public, max-age=3600")
                        .body(resource);
            } else {
                log.warn("图片文件不存在或不可读: {}", filePath.toAbsolutePath());
                return createPlaceholderResponse();
            }
            
        } catch (Exception e) {
            log.error("查看图片失败: id={}", id, e);
            return createPlaceholderResponse();
        }
    }
    
    /**
     * 占位符图片接口
     */
    @GetMapping("/placeholder/view")
    public ResponseEntity<Resource> getPlaceholder() {
        log.debug("返回占位符图片");
        return createPlaceholderResponse();
    }
    
    /**
     * 创建占位符图片响应
     */
    private ResponseEntity<Resource> createPlaceholderResponse() {
        try {
            // 返回一个1x1像素的透明PNG作为占位符
            byte[] transparentPng = java.util.Base64.getDecoder().decode(
                "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg=="
            );
            
            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_PNG)
                    .header(HttpHeaders.CACHE_CONTROL, "public, max-age=60")
                    .body(new org.springframework.core.io.ByteArrayResource(transparentPng));
        } catch (Exception e) {
            log.error("创建占位符图片失败", e);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 删除图片
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteImage(@PathVariable Long id) {
        log.info("删除图片请求: id={}", id);
        
        try {
            boolean success = imageResourceService.deleteImage(String.valueOf(id));
            
            if (success) {
                return ResponseEntity.ok(ApiResponse.success("", "图片删除成功"));
            } else {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("图片删除失败"));
            }
            
        } catch (Exception e) {
            log.error("删除图片失败: id={}", id, e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("删除图片失败: " + e.getMessage()));
        }
    }
}
  