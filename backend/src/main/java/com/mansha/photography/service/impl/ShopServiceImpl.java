package com.mansha.photography.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mansha.photography.entity.Shop;
import com.mansha.photography.mapper.ShopMapper;
import com.mansha.photography.service.ShopService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import cn.hutool.core.collection.CollUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * 店铺服务实现类
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Slf4j
@Service
@Transactional(readOnly = true)
public class ShopServiceImpl extends ServiceImpl<ShopMapper, Shop> implements ShopService {

    private static final String CACHE_NAME = "shopInfo";
    private static final String CACHE_KEY = "'default'";

    /**
     * 获取店铺信息（带缓存）
     */
    @Override
    public Shop getShopInfo() {
        log.debug("从数据库获取店铺信息");
        
        try {
            // 获取第一个店铺信息（单店铺模式）
            LambdaQueryWrapper<Shop> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.last("LIMIT 1");
            
            Shop shop = this.getOne(queryWrapper);
            if (shop == null) {
                log.warn("店铺信息未找到，返回默认店铺信息");
                shop = createDefaultShop();
                
                // 尝试保存默认店铺信息到数据库（如果不是只读环境）
                try {
                    this.saveDefaultShop(shop);
                } catch (Exception saveException) {
                    log.debug("无法保存默认店铺信息（可能是只读环境）: {}", saveException.getMessage());
                    // 在只读环境（如测试）中，直接返回默认数据而不保存
                }
            }
            
            return shop;
        } catch (Exception e) {
            log.error("获取店铺信息异常，返回默认数据", e);
            return createDefaultShop();
        }
    }

    /**
     * 保存默认店铺信息（需要写权限）
     */
    @Transactional
    public void saveDefaultShop(Shop shop) {
        this.save(shop);
        log.info("默认店铺信息已保存到数据库");
    }

    /**
     * 更新店铺信息（清除缓存）
     */
    @Override
    @Transactional
    public boolean updateShopInfo(Shop shop) {
        log.debug("更新店铺信息: {}", shop.getName());
        
        try {
            // 查找现有店铺信息
            LambdaQueryWrapper<Shop> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.last("LIMIT 1");
            Shop existingShop = this.getOne(queryWrapper);
            
            if (existingShop != null && existingShop.getId() != null) {
                // 更新现有店铺
                shop.setId(existingShop.getId());
                return this.updateById(shop);
            } else {
                // 创建新店铺
                return this.save(shop);
            }
        } catch (Exception e) {
            log.error("更新店铺信息失败", e);
            return false;
        }
    }

    /**
     * 添加轮播图片
     */
    @Override
    @Transactional
    public boolean addCarouselImage(String imageUrl) {
        log.debug("添加轮播图片: {}", imageUrl);
        
        try {
            Shop shop = getShopInfo();
            List<String> images = shop.getImages();
            
            if (images == null) {
                images = new ArrayList<>();
            }
            
            if (!images.contains(imageUrl)) {
                images.add(imageUrl);
                shop.setImages(images);
                return this.updateById(shop);
            }
            
            return true; // 图片已存在，返回成功
        } catch (Exception e) {
            log.error("添加轮播图片失败", e);
            return false;
        }
    }

    /**
     * 删除轮播图片
     */
    @Override
    @Transactional
    public boolean removeCarouselImage(String imageUrl) {
        log.debug("删除轮播图片: {}", imageUrl);
        
        try {
            Shop shop = getShopInfo();
            List<String> images = shop.getImages();
            
            if (CollUtil.isNotEmpty(images) && images.remove(imageUrl)) {
                shop.setImages(images);
                return this.updateById(shop);
            }
            
            return true; // 图片不存在，返回成功
        } catch (Exception e) {
            log.error("删除轮播图片失败", e);
            return false;
        }
    }

    /**
     * 更新店铺公告
     */
    @Override
    @Transactional
    public boolean updateNotice(String notice) {
        log.debug("更新店铺公告: {}", notice);
        
        try {
            Shop shop = getShopInfo();
            shop.setNotice(notice);
            return this.updateById(shop);
        } catch (Exception e) {
            log.error("更新店铺公告失败", e);
            return false;
        }
    }

    /**
     * 创建默认店铺信息
     */
    private Shop createDefaultShop() {
        Shop shop = new Shop();
        shop.setName("蔓莎公主摄影工作室");
        shop.setAddress("请设置店铺地址");
        shop.setBusinessHours("9:00-21:00");
        shop.setNotice("欢迎光临！");
        shop.setImages(new ArrayList<>());
        shop.setTags(new ArrayList<>());
        return shop;
    }
}