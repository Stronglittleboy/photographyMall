package com.mansha.photography.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mansha.photography.infrastructure.persistence.entity.ServiceItem;

import java.util.List;

/**
 * 服务项目服务接口
 * 
 * @author Kiro
 * @since 2024-12-20
 */
public interface ServiceItemService extends IService<ServiceItem> {

    /**
     * 获取所有启用的服务项目（带缓存）
     * 
     * @return 服务项目列表
     */
    List<ServiceItem> getActiveServiceItems();

    /**
     * 根据分类获取服务项目（带缓存）
     * 
     * @param categoryId 分类ID
     * @return 服务项目列表
     */
    List<ServiceItem> getServiceItemsByCategory(String categoryId);

    /**
     * 获取优惠折扣项目
     * 
     * @return 有优惠的服务项目列表
     */
    List<ServiceItem> getDiscountItems();

    /**
     * 分页查询服务项目（管理端使用）
     * 
     * @param page 当前页
     * @param size 每页大小
     * @param categoryId 分类ID（可选）
     * @param isActive 是否启用（可选）
     * @return 分页结果
     */
    IPage<ServiceItem> getServiceItemsPage(int page, int size, String categoryId, Boolean isActive);

    /**
     * 创建服务项目
     * 
     * @param serviceItem 服务项目信息
     * @return 创建结果
     */
    boolean createServiceItem(ServiceItem serviceItem);

    /**
     * 更新服务项目
     * 
     * @param serviceItem 服务项目信息
     * @return 更新结果
     */
    boolean updateServiceItem(ServiceItem serviceItem);

    /**
     * 删除服务项目
     * 
     * @param serviceItemId 服务项目ID
     * @return 删除结果
     */
    boolean deleteServiceItem(String serviceItemId);

    /**
     * 启用/禁用服务项目
     * 
     * @param serviceItemId 服务项目ID
     * @param isActive 是否启用
     * @return 更新结果
     */
    boolean toggleServiceItemStatus(String serviceItemId, boolean isActive);
    
    /**
     * 获取所有服务项目（管理端使用）
     * 
     * @return 服务项目列表
     */
    List<ServiceItem> getAllServiceItems();
    
    /**
     * 批量更新服务项目
     * 
     * @param services 服务项目列表
     * @return 更新结果
     */
    boolean updateServiceItemsBatch(List<ServiceItem> services);
}