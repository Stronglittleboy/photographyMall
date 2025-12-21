package com.mansha.photography.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mansha.photography.entity.ImageResource;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 图片资源 Mapper 接口
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Mapper
public interface ImageResourceMapper extends BaseMapper<ImageResource> {

    /**
     * 根据分类查询图片资源
     * 
     * @param category 图片分类
     * @return 图片资源列表
     */
    List<ImageResource> selectByCategory(@Param("category") ImageResource.ImageCategory category);

    /**
     * 查询待同步的图片资源
     * 
     * @return 待同步的图片资源列表
     */
    List<ImageResource> selectPendingSync();

    /**
     * 查询同步失败的图片资源
     * 
     * @return 同步失败的图片资源列表
     */
    List<ImageResource> selectFailedSync();

    /**
     * 统计各分类的图片数量
     * 
     * @return 分类统计结果
     */
    List<ImageResource> selectCategoryStatistics();

    /**
     * 计算总文件大小
     * 
     * @param syncStatus 同步状态（可选）
     * @return 总文件大小（字节）
     */
    Long calculateTotalFileSize(@Param("syncStatus") ImageResource.SyncStatus syncStatus);
}