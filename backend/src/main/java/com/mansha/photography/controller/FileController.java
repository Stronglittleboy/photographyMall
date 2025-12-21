package com.mansha.photography.controller;

import com.mansha.photography.dto.ApiResponse;
import com.mansha.photography.entity.ImageResource;
import com.mansha.photography.service.ImageResourceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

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
            ImageResource imageResource = imageResourceService.getById(id);
            if (imageResource == null) {
                return ResponseEntity.notFound().build();
            }
            
            // 构建文件路径
            Path filePath = Paths.get("src/main/resources/static" + imageResource.getRelativePath());
            Resource resource = new UrlResource(filePath.toUri());
            
            if (resource.exists() && resource.isReadable()) {
                // 确定内容类型
                String contentType = Files.probeContentType(filePath);
                if (contentType == null) {
                    contentType = "application/octet-stream";
                }
                
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CACHE_CONTROL, "public, max-age=3600")
                        .body(resource);
            } else {
                log.warn("图片文件不存在或不可读: {}", filePath);
                return ResponseEntity.notFound().build();
            }
            
        } catch (Exception e) {
            log.error("查看图片失败: id={}", id, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 删除图片
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteImage(@PathVariable String id) {
        log.info("删除图片请求: id={}", id);
        
        try {
            boolean success = imageResourceService.deleteImage(id);
            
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
  