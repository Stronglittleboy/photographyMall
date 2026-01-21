package com.mansha.photography.application.service;

import com.mansha.photography.domain.model.ShopDomain;

/**
 * 店铺服务接口 - L3分子层业务服务
 * 
 * @author Kiro
 * @since 2024-12-20
 */
public interface ShopService {

    /**
     * 获取店铺信息
     * @return 店铺领域模型
     */
    ShopDomain getShopInfo();

    /**
     * 更新店铺信息
     * @param shopDomain 店铺领域模型
     * @return 是否成功
     */
    boolean updateShopInfo(ShopDomain shopDomain);

    /**
     * 添加轮播图片
     * @param imageUrl 图片URL
     * @return 是否成功
     */
    boolean addCarouselImage(String imageUrl);

    /**
     * 删除轮播图片
     * @param imageUrl 图片URL
     * @return 是否成功
     */
    boolean removeCarouselImage(String imageUrl);

    /**
     * 更新店铺公告
     * @param notice 公告内容
     * @return 是否成功
     */
    boolean updateNotice(String notice);

    /**
     * 更新营业时间
     * @param businessHours 营业时间
     * @return 是否成功
     */
    boolean updateBusinessHours(String businessHours);

    /**
     * 获取店铺公告
     * @return 公告内容
     */
    String getNotice();

    /**
     * 获取营业时间
     * @return 营业时间
     */
    String getBusinessHours();

    /**
     * 批量更新店铺公告和营业时间
     * @param notice 公告内容
     * @param businessHours 营业时间
     * @return 是否成功
     */
    boolean updateNoticeAndBusinessHours(String notice, String businessHours);
}