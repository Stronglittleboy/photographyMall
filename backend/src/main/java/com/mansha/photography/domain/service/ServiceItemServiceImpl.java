package com.mansha.photography.domain.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mansha.photography.infrastructure.persistence.entity.ServiceItem;
import com.mansha.photography.infrastructure.persistence.mapper.ServiceItemMapper;
import com.mansha.photography.application.service.ServiceItemService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import cn.hutool.core.util.StrUtil;

import java.math.BigDecimal;
import java.util.List;

/**
 * 服务项目服务实现类
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Slf4j
@Service
@Transactional(readOnly = true)
public class ServiceItemServiceImpl extends ServiceImpl<ServiceItemMapper, ServiceItem> implements ServiceItemService {

    private final ServiceItemMapper serviceItemMapper;
    
    public ServiceItemServiceImpl(ServiceItemMapper serviceItemMapper) {
        this.serviceItemMapper = serviceItemMapper;
    }

    private static final String CACHE_NAME = "serviceItems";
    private static final String CACHE_KEY_ACTIVE = "'active'";
    private static final String CACHE_KEY_DISCOUNT = "'discount'";

    /**
     * 获取所有启用的服务项目（带缓存）
     */
    @Override
    @Cacheable(value = CACHE_NAME, key = CACHE_KEY_ACTIVE)
    public List<ServiceItem> getActiveServiceItems() {
        log.debug("获取所有启用的服务项目");
        
        LambdaQueryWrapper<ServiceItem> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ServiceItem::getIsActive, true)
                   .orderByAsc(ServiceItem::getSortOrder)
                   .orderByDesc(ServiceItem::getCreatedAt);
        
        return this.list(queryWrapper);
    }

    /**
     * 根据分类获取服务项目（带缓存）
     */
    @Override
    @Cacheable(value = CACHE_NAME, key = "'category:' + #categoryId")
    public List<ServiceItem> getServiceItemsByCategory(String categoryId) {
        log.debug("根据分类获取服务项目: {}", categoryId);
        
        LambdaQueryWrapper<ServiceItem> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ServiceItem::getCategoryId, categoryId)
                   .eq(ServiceItem::getIsActive, true)
                   .orderByAsc(ServiceItem::getSortOrder)
                   .orderByDesc(ServiceItem::getCreatedAt);
        
        return this.list(queryWrapper);
    }

    /**
     * 获取优惠折扣项目
     */
    @Override
    @Cacheable(value = CACHE_NAME, key = CACHE_KEY_DISCOUNT)
    public List<ServiceItem> getDiscountItems() {
        log.debug("获取优惠折扣项目");
        
        LambdaQueryWrapper<ServiceItem> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ServiceItem::getIsActive, true)
                   .isNotNull(ServiceItem::getOriginalPrice)
                   .apply("price < original_price")  // 有折扣的项目
                   .last("ORDER BY (original_price - price) / original_price DESC, sort_order ASC");
        
        return this.list(queryWrapper);
    }

    /**
     * 分页查询服务项目（管理端使用）
     */
    @Override
    public IPage<ServiceItem> getServiceItemsPage(int page, int size, String categoryId, Boolean isActive) {
        log.debug("分页查询服务项目: page={}, size={}, categoryId={}, isActive={}", 
                 page, size, categoryId, isActive);
        
        Page<ServiceItem> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<ServiceItem> queryWrapper = new LambdaQueryWrapper<>();
        
        if (StrUtil.isNotBlank(categoryId)) {
            queryWrapper.eq(ServiceItem::getCategoryId, categoryId);
        }
        
        if (isActive != null) {
            queryWrapper.eq(ServiceItem::getIsActive, isActive);
        }
        
        queryWrapper.orderByAsc(ServiceItem::getSortOrder)
                   .orderByDesc(ServiceItem::getCreatedAt);
        
        return this.page(pageParam, queryWrapper);
    }

    /**
     * 创建服务项目
     */
    @Override
    @Transactional
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public boolean createServiceItem(ServiceItem serviceItem) {
        log.debug("创建服务项目: {}", serviceItem.getName());
        
        try {
            // 设置默认排序值
            if (serviceItem.getSortOrder() == null) {
                serviceItem.setSortOrder(getNextSortOrder(serviceItem.getCategoryId()));
            }
            
            // 验证价格
            if (serviceItem.getPrice() == null || serviceItem.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("服务价格必须大于0");
            }
            
            return this.save(serviceItem);
        } catch (Exception e) {
            log.error("创建服务项目失败", e);
            return false;
        }
    }

    /**
     * 更新服务项目
     */
    @Override
    @Transactional
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public boolean updateServiceItem(ServiceItem serviceItem) {
        log.debug("更新服务项目: {}", serviceItem.getName());
        
        try {
            // 验证服务项目是否存在
            ServiceItem existing = this.getById(serviceItem.getId());
            if (existing == null) {
                log.warn("服务项目不存在: {}", serviceItem.getId());
                return false;
            }
            
            // 验证价格
            if (serviceItem.getPrice() != null && serviceItem.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("服务价格必须大于0");
            }
            
            return this.updateById(serviceItem);
        } catch (Exception e) {
            log.error("更新服务项目失败", e);
            return false;
        }
    }

    /**
     * 删除服务项目
     */
    @Override
    @Transactional
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public boolean deleteServiceItem(String serviceItemId) {
        log.debug("删除服务项目: {}", serviceItemId);
        
        try {
            // 检查是否有关联的订单或预约
            boolean hasOrders = serviceItemMapper.hasRelatedOrders(Long.parseLong(serviceItemId));
            if (hasOrders) {
                log.warn("服务项目存在关联订单，无法删除: {}", serviceItemId);
                return false;
            }
            
            return this.removeById(Long.parseLong(serviceItemId));
        } catch (Exception e) {
            log.error("删除服务项目失败", e);
            return false;
        }
    }

    /**
     * 启用/禁用服务项目
     */
    @Override
    @Transactional
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public boolean toggleServiceItemStatus(String serviceItemId, boolean isActive) {
        log.debug("切换服务项目状态: serviceItemId={}, isActive={}", serviceItemId, isActive);
        
        try {
            ServiceItem serviceItem = this.getById(serviceItemId);
            if (serviceItem == null) {
                log.warn("服务项目不存在: {}", serviceItemId);
                return false;
            }
            
            serviceItem.setIsActive(isActive);
            return this.updateById(serviceItem);
        } catch (Exception e) {
            log.error("切换服务项目状态失败", e);
            return false;
        }
    }

    /**
     * 获取分类下的下一个排序值
     */
    private Integer getNextSortOrder(Long categoryId) {
        LambdaQueryWrapper<ServiceItem> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ServiceItem::getCategoryId, categoryId)
                   .orderByDesc(ServiceItem::getSortOrder)
                   .last("LIMIT 1");
        
        ServiceItem lastItem = this.getOne(queryWrapper);
        return lastItem != null ? lastItem.getSortOrder() + 1 : 1;
    }

    /**
     * 获取所有服务项目（管理端使用）
     */
    @Override
    public List<ServiceItem> getAllServiceItems() {
        log.debug("获取所有服务项目");
        
        LambdaQueryWrapper<ServiceItem> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(ServiceItem::getSortOrder)
                   .orderByDesc(ServiceItem::getCreatedAt);
        
        return this.list(queryWrapper);
    }

    /**
     * 批量更新服务项目
     */
    @Override
    @Transactional
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public boolean updateServiceItemsBatch(List<ServiceItem> services) {
        log.debug("批量更新服务项目: 数量={}", services.size());
        
        try {
            // 验证服务项目数据
            for (ServiceItem service : services) {
                if (service.getPrice() == null || service.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
                    throw new IllegalArgumentException("服务价格必须大于0: " + service.getName());
                }
            }
            
            return this.saveOrUpdateBatch(services);
        } catch (Exception e) {
            log.error("批量更新服务项目失败", e);
            return false;
        }
    }
}