package com.mansha.photography.domain.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mansha.photography.infrastructure.persistence.entity.ServiceCategory;
import com.mansha.photography.infrastructure.persistence.mapper.ServiceCategoryMapper;
import com.mansha.photography.application.service.ServiceCategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import cn.hutool.core.util.StrUtil;

import java.util.List;

/**
 * 服务分类服务实现类
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Slf4j
@Service
@Transactional(readOnly = true)
public class ServiceCategoryServiceImpl extends ServiceImpl<ServiceCategoryMapper, ServiceCategory> implements ServiceCategoryService {

    private static final String CACHE_NAME = "serviceCategories";
    private static final String CACHE_KEY_ACTIVE = "'active'";
    private static final String CACHE_KEY_ALL = "'all'";
    
    private final ServiceCategoryMapper serviceCategoryMapper;
    
    public ServiceCategoryServiceImpl(ServiceCategoryMapper serviceCategoryMapper) {
        this.serviceCategoryMapper = serviceCategoryMapper;
    }

    /**
     * 获取所有启用的服务分类（带缓存）
     */
    @Override
    @Cacheable(value = CACHE_NAME, key = CACHE_KEY_ACTIVE)
    public List<ServiceCategory> getActiveCategories() {
        log.debug("获取所有启用的服务分类");
        
        LambdaQueryWrapper<ServiceCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ServiceCategory::getIsActive, true)
                   .orderByAsc(ServiceCategory::getSortOrder)
                   .orderByDesc(ServiceCategory::getCreatedAt);
        
        return this.list(queryWrapper);
    }

    /**
     * 获取所有服务分类（管理端使用）
     */
    @Override
    @Cacheable(value = CACHE_NAME, key = CACHE_KEY_ALL)
    public List<ServiceCategory> getAllCategories() {
        log.debug("获取所有服务分类");
        
        LambdaQueryWrapper<ServiceCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(ServiceCategory::getSortOrder)
                   .orderByDesc(ServiceCategory::getCreatedAt);
        
        return this.list(queryWrapper);
    }

    /**
     * 创建服务分类
     */
    @Override
    @Transactional
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public boolean createServiceCategory(ServiceCategory serviceCategory) {
        log.debug("创建服务分类: {}", serviceCategory.getName());
        
        try {
            // 验证必要字段
            if (StrUtil.isBlank(serviceCategory.getName())) {
                throw new IllegalArgumentException("分类名称不能为空");
            }
            
            // 检查名称是否已存在
            if (existsByName(serviceCategory.getName())) {
                log.warn("分类名称已存在: {}", serviceCategory.getName());
                return false;
            }
            
            // 设置默认排序值
            if (serviceCategory.getSortOrder() == null) {
                serviceCategory.setSortOrder(getNextSortOrder());
            }
            
            // 设置默认状态
            if (serviceCategory.getIsActive() == null) {
                serviceCategory.setIsActive(true);
            }
            
            return this.save(serviceCategory);
        } catch (Exception e) {
            log.error("创建服务分类失败", e);
            return false;
        }
    }

    /**
     * 更新服务分类
     */
    @Override
    @Transactional
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public boolean updateServiceCategory(ServiceCategory serviceCategory) {
        log.debug("更新服务分类: {}", serviceCategory.getName());
        
        try {
            // 验证分类是否存在
            ServiceCategory existing = this.getById(serviceCategory.getId());
            if (existing == null) {
                log.warn("服务分类不存在: {}", serviceCategory.getId());
                return false;
            }
            
            // 验证必要字段
            if (StrUtil.isBlank(serviceCategory.getName())) {
                throw new IllegalArgumentException("分类名称不能为空");
            }
            
            // 检查名称是否与其他分类冲突
            if (!existing.getName().equals(serviceCategory.getName()) && 
                existsByName(serviceCategory.getName())) {
                log.warn("分类名称已存在: {}", serviceCategory.getName());
                return false;
            }
            
            return this.updateById(serviceCategory);
        } catch (Exception e) {
            log.error("更新服务分类失败", e);
            return false;
        }
    }

    /**
     * 删除服务分类
     */
    @Override
    @Transactional
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public boolean deleteServiceCategory(String categoryId) {
        log.debug("删除服务分类: {}", categoryId);
        
        try {
            // 检查是否有关联的服务项目
            boolean hasServiceItems = serviceCategoryMapper.hasServiceItems(Long.parseLong(categoryId));
            if (hasServiceItems) {
                log.warn("分类下存在服务项目，无法删除: {}", categoryId);
                return false;
            }
            
            return this.removeById(Long.parseLong(categoryId));
        } catch (Exception e) {
            log.error("删除服务分类失败", e);
            return false;
        }
    }

    /**
     * 启用/禁用服务分类
     */
    @Override
    @Transactional
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public boolean toggleCategoryStatus(String categoryId, boolean isActive) {
        log.debug("切换服务分类状态: categoryId={}, isActive={}", categoryId, isActive);
        
        try {
            ServiceCategory serviceCategory = this.getById(categoryId);
            if (serviceCategory == null) {
                log.warn("服务分类不存在: {}", categoryId);
                return false;
            }
            
            serviceCategory.setIsActive(isActive);
            return this.updateById(serviceCategory);
        } catch (Exception e) {
            log.error("切换服务分类状态失败", e);
            return false;
        }
    }

    /**
     * 更新分类排序
     */
    @Override
    @Transactional
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public boolean updateSortOrder(String categoryId, Integer sortOrder) {
        log.debug("更新分类排序: categoryId={}, sortOrder={}", categoryId, sortOrder);
        
        try {
            ServiceCategory serviceCategory = this.getById(categoryId);
            if (serviceCategory == null) {
                log.warn("服务分类不存在: {}", categoryId);
                return false;
            }
            
            serviceCategory.setSortOrder(sortOrder);
            return this.updateById(serviceCategory);
        } catch (Exception e) {
            log.error("更新分类排序失败", e);
            return false;
        }
    }

    /**
     * 检查名称是否已存在
     */
    private boolean existsByName(String name) {
        LambdaQueryWrapper<ServiceCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ServiceCategory::getName, name);
        
        return this.count(queryWrapper) > 0;
    }

    /**
     * 获取下一个排序值
     */
    private Integer getNextSortOrder() {
        LambdaQueryWrapper<ServiceCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(ServiceCategory::getSortOrder)
                   .last("LIMIT 1");
        
        ServiceCategory lastCategory = this.getOne(queryWrapper);
        return lastCategory != null ? lastCategory.getSortOrder() + 1 : 1;
    }

    /**
     * 批量更新服务分类
     */
    @Override
    @Transactional
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public boolean updateServiceCategoriesBatch(List<ServiceCategory> categories) {
        log.debug("批量更新服务分类: 数量={}", categories.size());
        
        try {
            // 验证分类数据
            for (ServiceCategory category : categories) {
                if (StrUtil.isBlank(category.getName())) {
                    throw new IllegalArgumentException("分类名称不能为空: " + category.getId());
                }
            }
            
            return this.saveOrUpdateBatch(categories);
        } catch (Exception e) {
            log.error("批量更新服务分类失败", e);
            return false;
        }
    }
}