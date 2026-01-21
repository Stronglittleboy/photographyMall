package com.mansha.photography.domain.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mansha.photography.infrastructure.persistence.entity.ImageResource;
import com.mansha.photography.infrastructure.persistence.mapper.ImageResourceMapper;
import com.mansha.photography.application.service.ImageResourceService;
import com.mansha.photography.shared.util.ImageUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import cn.hutool.core.util.IdUtil;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 图片资源服务实现类
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Slf4j
@Service
@Transactional(readOnly = true)
public class ImageResourceServiceImpl extends ServiceImpl<ImageResourceMapper, ImageResource> implements ImageResourceService {

    private static final String CACHE_NAME = "imageResources";

    /**
     * 上传图片
     */
    @Override
    @Transactional
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public ImageResource uploadImage(MultipartFile file, ImageResource.ImageCategory category, String description) {
        log.debug("上传图片: category={}, originalName={}", category, file.getOriginalFilename());
        
        try {
            // 验证文件
            validateImageFile(file, category);
            
            // 压缩图片
            byte[] compressedImageData = compressImageIfNeeded(file, category);
            
            // 生成文件路径
            String relativePath = generateImagePath(file, category);
            
            // 保存文件到uploads目录
            saveToUploadsDirectory(compressedImageData, relativePath);
            
            // 创建数据库记录
            ImageResource imageResource = new ImageResource();
            // ID由数据库自动生成，不需要手动设置
            imageResource.setCategory(category);
            imageResource.setRelativePath(relativePath);
            imageResource.setOriginalName(file.getOriginalFilename());
            imageResource.setFileSize((long) compressedImageData.length); // 使用压缩后的文件大小
            imageResource.setMimeType(file.getContentType());
            imageResource.setDescription(description);
            imageResource.setSyncStatus(ImageResource.SyncStatus.PENDING);
            imageResource.setIsActive(true);
            imageResource.setUploadTime(LocalDateTime.now());
            
            this.save(imageResource);
            
            log.info("图片上传成功: {}, 原始大小: {}KB, 压缩后大小: {}KB", 
                    relativePath, file.getSize() / 1024, compressedImageData.length / 1024);
            return imageResource;
            
        } catch (Exception e) {
            log.error("图片上传失败", e);
            throw new RuntimeException("图片上传失败: " + e.getMessage(), e);
        }
    }

    /**
     * 根据分类获取图片资源
     */
    @Override
    @Cacheable(value = CACHE_NAME, key = "'category:' + #category")
    public List<ImageResource> getByCategory(ImageResource.ImageCategory category) {
        log.debug("根据分类获取图片资源: {}", category);
        
        LambdaQueryWrapper<ImageResource> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ImageResource::getCategory, category)
                   .eq(ImageResource::getIsActive, true)
                   .eq(ImageResource::getSyncStatus, ImageResource.SyncStatus.SYNCED)
                   .orderByDesc(ImageResource::getUploadTime);
        
        return this.list(queryWrapper);
    }

    /**
     * 获取待同步的图片
     */
    @Override
    public List<ImageResource> getPendingSyncImages() {
        log.debug("获取待同步的图片");
        
        LambdaQueryWrapper<ImageResource> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ImageResource::getSyncStatus, ImageResource.SyncStatus.PENDING)
                   .eq(ImageResource::getIsActive, true)
                   .orderByAsc(ImageResource::getUploadTime);
        
        return this.list(queryWrapper);
    }



    /**
     * 更新同步状态
     */
    @Override
    @Transactional
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public boolean updateSyncStatus(String imageId, ImageResource.SyncStatus syncStatus) {
        log.debug("更新同步状态: imageId={}, syncStatus={}", imageId, syncStatus);
        
        try {
            ImageResource imageResource = this.getById(imageId);
            if (imageResource == null) {
                log.warn("图片资源不存在: {}", imageId);
                return false;
            }
            
            imageResource.setSyncStatus(syncStatus);
            if (ImageResource.SyncStatus.SYNCED.equals(syncStatus)) {
                imageResource.setSyncTime(LocalDateTime.now());
            }
            
            return this.updateById(imageResource);
        } catch (Exception e) {
            log.error("更新同步状态失败", e);
            return false;
        }
    }

    /**
     * 获取同步状态统计
     */
    @Override
    public ImageResourceService.SyncStatusStatistics getSyncStatusStatistics() {
        log.debug("获取同步状态统计");
        
        try {
            LambdaQueryWrapper<ImageResource> queryWrapper = new LambdaQueryWrapper<>();
            
            // 统计各状态数量
            queryWrapper.eq(ImageResource::getSyncStatus, ImageResource.SyncStatus.PENDING);
            long pending = this.count(queryWrapper);
            
            queryWrapper.clear();
            queryWrapper.eq(ImageResource::getSyncStatus, ImageResource.SyncStatus.SYNCED);
            long synced = this.count(queryWrapper);
            
            queryWrapper.clear();
            queryWrapper.eq(ImageResource::getSyncStatus, ImageResource.SyncStatus.FAILED);
            long failed = this.count(queryWrapper);
            
            // 计算总大小
            queryWrapper.clear();
            queryWrapper.eq(ImageResource::getIsActive, true);
            List<ImageResource> allImages = this.list(queryWrapper);
            long totalSizeBytes = allImages.stream()
                    .mapToLong(img -> img.getFileSize() != null ? img.getFileSize() : 0L)
                    .sum();
            
            String totalSize = formatFileSize(totalSizeBytes);
            String sizeLimit = "20MB";
            
            ImageResourceService.SyncStatusStatistics stats = new ImageResourceService.SyncStatusStatistics();
            stats.setPending(pending);
            stats.setSynced(synced);
            stats.setFailed(failed);
            stats.setTotalSize(totalSize);
            stats.setSizeLimit(sizeLimit);
            
            return stats;
        } catch (Exception e) {
            log.error("获取同步状态统计失败", e);
            ImageResourceService.SyncStatusStatistics stats = new ImageResourceService.SyncStatusStatistics();
            stats.setPending(0);
            stats.setSynced(0);
            stats.setFailed(0);
            stats.setTotalSize("0B");
            stats.setSizeLimit("20MB");
            return stats;
        }
    }

    /**
     * 删除图片资源
     */
    @Override
    @Transactional
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public boolean deleteImage(String imageId) {
        log.debug("删除图片资源: {}", imageId);
        
        try {
            ImageResource imageResource = this.getById(imageId);
            if (imageResource == null) {
                log.warn("图片资源不存在: {}", imageId);
                return false;
            }
            
            // 标记为不活跃而不是直接删除
            imageResource.setIsActive(false);
            return this.updateById(imageResource);
        } catch (Exception e) {
            log.error("删除图片资源失败", e);
            return false;
        }
    }

    /**
     * 验证图片文件
     */
    private void validateImageFile(MultipartFile file, ImageResource.ImageCategory category) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }
        
        // 检查文件大小限制
        long maxSize = getMaxSizeForCategory(category);
        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException("文件大小超过限制: " + formatFileSize(maxSize));
        }
        
        // 检查文件类型
        String contentType = file.getContentType();
        if (!isValidImageType(contentType)) {
            throw new IllegalArgumentException("不支持的文件类型: " + contentType);
        }
    }

    /**
     * 生成图片路径
     */
    private String generateImagePath(MultipartFile file, ImageResource.ImageCategory category) {
        String basePath = getBasePathForCategory(category);
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String fileName = IdUtil.simpleUUID() + getFileExtension(file.getOriginalFilename());
        return basePath + dateStr + "_" + fileName;
    }

    /**
     * 保存到/app/uploads目录
     */
    private void saveToUploadsDirectory(byte[] imageData, String relativePath) throws IOException {
        // 使用绝对路径 /app/uploads (Docker容器中的标准路径)
        String uploadsDir = "/app/uploads/";
        Path uploadsPath = Paths.get(uploadsDir + relativePath);
        
        // 创建目录
        Files.createDirectories(uploadsPath.getParent());
        
        // 保存文件
        Files.write(uploadsPath, imageData);
        
        log.info("图片保存成功: {}", uploadsPath.toAbsolutePath());
    }

    /**
     * 压缩图片（如果需要）
     */
    private byte[] compressImageIfNeeded(MultipartFile file, ImageResource.ImageCategory category) throws IOException {
        // 获取压缩参数
        int[] params = ImageUtil.getCompressionParams(category.name());
        float quality = ImageUtil.getCompressionQuality(category.name());
        
        // 检查是否需要压缩
        if (shouldCompressImage(file, params[0], params[1])) {
            log.debug("开始压缩图片: category={}, maxWidth={}, maxHeight={}, quality={}", 
                    category, params[0], params[1], quality);
            return ImageUtil.compressImage(file, params[0], params[1], quality);
        } else {
            log.debug("图片无需压缩，直接使用原图");
            return file.getBytes();
        }
    }

    /**
     * 判断是否需要压缩图片
     */
    private boolean shouldCompressImage(MultipartFile file, int maxWidth, int maxHeight) throws IOException {
        // 如果文件大小超过1MB，则需要压缩
        if (file.getSize() > 1024 * 1024) {
            return true;
        }
        
        // 检查图片尺寸
        try {
            int[] dimensions = ImageUtil.getImageDimensions(file);
            return dimensions[0] > maxWidth || dimensions[1] > maxHeight;
        } catch (IOException e) {
            log.warn("无法获取图片尺寸，默认进行压缩: {}", e.getMessage());
            return true;
        }
    }

    /**
     * 获取分类的最大文件大小
     */
    private long getMaxSizeForCategory(ImageResource.ImageCategory category) {
        switch (category) {
            case SHOP_CAROUSEL:
                return 2 * 1024 * 1024; // 2MB
            case SHOP_LOGO:
                return 500 * 1024; // 500KB
            case SERVICE_ICON:
                return 200 * 1024; // 200KB
            case SERVICE_IMAGE:
                return 1024 * 1024; // 1MB
            case USER_AVATAR:
                return 300 * 1024; // 300KB
            default:
                return 1024 * 1024; // 默认1MB
        }
    }

    /**
     * 获取分类的基础路径
     */
    private String getBasePathForCategory(ImageResource.ImageCategory category) {
        switch (category) {
            case SHOP_CAROUSEL:
                return "images/shop/carousel/";
            case SHOP_LOGO:
                return "images/shop/logo/";
            case SERVICE_ICON:
                return "images/services/icons/";
            case SERVICE_IMAGE:
                return "images/services/photos/";
            case USER_AVATAR:
                return "images/users/avatars/";
            default:
                return "images/misc/";
        }
    }

    /**
     * 检查是否为有效的图片类型
     */
    private boolean isValidImageType(String contentType) {
        return contentType != null && (
            contentType.equals("image/jpeg") ||
            contentType.equals("image/png") ||
            contentType.equals("image/webp") ||
            contentType.equals("image/gif")
        );
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return ".jpg";
        }
        return fileName.substring(fileName.lastIndexOf("."));
    }

    /**
     * 格式化文件大小
     */
    private String formatFileSize(long bytes) {
        if (bytes < 1024) {
            return bytes + "B";
        } else if (bytes < 1024 * 1024) {
            return String.format("%.1fKB", bytes / 1024.0);
        } else {
            return String.format("%.1fMB", bytes / (1024.0 * 1024.0));
        }
    }
}