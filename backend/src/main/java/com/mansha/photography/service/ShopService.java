package com.mansha.photography.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mansha.photography.entity.Shop;

/**
 * 店铺服务接口
 * 
 * @author Kiro
 * @since 2024-12-20
 */
public interface ShopService extends IService<Shop> {
    
    /**
     * 获取店铺信息（带缓存）
     * 
     * @return 店铺信息
     */
    Shop getShopInfo();
    
    /**
     * 更新店铺信息（清除缓存）
     * 
     * @param shop 店铺信息
     * @return 更新结果
     */
    boolean updateShopInfo(Shop shop);

    /**
     * 添加轮播图片
     * 
     * @param imageUrl 图片URL
     * @return 更新结果
     */
    boolean addCarouselImage(String imageUrl);

    /**
     * 删除轮播图片
     * 
     * @param imageUrl 图片URL
     * @return 更新结果
     */
    boolean removeCarouselImage(String imageUrl);

    /**
     * 更新店铺公告
     * 
     * @param notice 公告内容
     * @return 更新结果
     */
    boolean updateNotice(String notice);
}