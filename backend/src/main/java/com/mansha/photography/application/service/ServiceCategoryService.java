package com.mansha.photography.application.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mansha.photography.infrastructure.persistence.entity.ServiceCategory;

import java.util.List;

/**
 * 服务分类服务接口
 * 
 * @author Kiro
 * @since 2024-12-20
 */
public interface ServiceCategoryService extends IService<ServiceCategory> {
    
    /**
     * 获取所有启用的服务分类（带缓存）
     * 
     * @return 服务分类列表
     */
    List<ServiceCategory> getActiveCategories();
    
    /**
     * 获取所有服务分类（管理端使用）
     * 
     * @return 服务分类列表
     */
    List<ServiceCategory> getAllCategories();
    
    /**
     * 创建服务分类
     * 
     * @param serviceCategory 服务分类信息
     * @return 创建结果
     */
    boolean createServiceCategory(ServiceCategory serviceCategory);
    
    /**
     * 更新服务分类
     * 
     * @param serviceCategory 服务分类信息
     * @return 更新结果
     */
    boolean updateServiceCategory(ServiceCategory serviceCategory);
    
    /**
     * 删除服务分类
     * 
     * @param categoryId 分类ID
     * @return 删除结果
     */
    boolean deleteServiceCategory(String categoryId);
    
    /**
     * 启用/禁用服务分类
     * 
     * @param categoryId 分类ID
     * @param isActive 是否启用
     * @return 更新结果
     */
    boolean toggleCategoryStatus(String categoryId, boolean isActive);
    
    /**
     * 更新分类排序
     * 
     * @param categoryId 分类ID
     * @param sortOrder 排序值
     * @return 更新结果
     */
    boolean updateSortOrder(String categoryId, Integer sortOrder);
    
    /**
     * 批量更新服务分类
     * 
     * @param categories 服务分类列表
     * @return 更新结果
     */
    boolean updateServiceCategoriesBatch(List<ServiceCategory> categories);
}