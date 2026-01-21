package com.mansha.photography.application.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mansha.photography.infrastructure.persistence.entity.ImageResource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 图片资源服务接口
 * 
 * @author Kiro
 * @since 2024-12-20
 */
public interface ImageResourceService extends IService<ImageResource> {

    /**
     * 上传图片
     * 
     * @param file 图片文件
     * @param category 图片分类
     * @param description 图片描述
     * @return 图片资源信息
     */
    ImageResource uploadImage(MultipartFile file, ImageResource.ImageCategory category, String description);

    /**
     * 根据分类查询图片资源
     * 
     * @param category 图片分类
     * @return 图片资源列表
     */
    List<ImageResource> getByCategory(ImageResource.ImageCategory category);

    /**
     * 查询待同步的图片资源
     * 
     * @return 待同步的图片资源列表
     */
    List<ImageResource> getPendingSyncImages();

    /**
     * 更新同步状态
     * 
     * @param imageId 图片ID
     * @param syncStatus 同步状态
     * @return 更新结果
     */
    boolean updateSyncStatus(String imageId, ImageResource.SyncStatus syncStatus);

    /**
     * 获取同步状态统计
     * 
     * @return 同步状态统计信息
     */
    SyncStatusStatistics getSyncStatusStatistics();

    /**
     * 删除图片资源
     * 
     * @param imageId 图片ID
     * @return 删除结果
     */
    boolean deleteImage(String imageId);

    /**
     * 同步状态统计信息
     */
    class SyncStatusStatistics {
        private long pending;
        private long synced;
        private long failed;
        private String totalSize;
        private String sizeLimit;

        // Getters and Setters
        public long getPending() { return pending; }
        public void setPending(long pending) { this.pending = pending; }
        
        public long getSynced() { return synced; }
        public void setSynced(long synced) { this.synced = synced; }
        
        public long getFailed() { return failed; }
        public void setFailed(long failed) { this.failed = failed; }
        
        public String getTotalSize() { return totalSize; }
        public void setTotalSize(String totalSize) { this.totalSize = totalSize; }
        
        public String getSizeLimit() { return sizeLimit; }
        public void setSizeLimit(String sizeLimit) { this.sizeLimit = sizeLimit; }
    }
}