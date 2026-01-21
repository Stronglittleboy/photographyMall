package com.mansha.photography.domain.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mansha.photography.application.converter.ShopConverter;
import com.mansha.photography.domain.model.ShopDomain;
import com.mansha.photography.infrastructure.persistence.entity.Shop;
import com.mansha.photography.infrastructure.persistence.mapper.ShopMapper;
import com.mansha.photography.application.service.ShopService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * 店铺服务实现类 - L3分子层业务组件组装
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShopServiceImpl implements ShopService {

    private static final String CACHE_NAME = "shopInfo";
    private static final String CACHE_KEY = "'default'";

    private final ShopMapper shopMapper;

    /**
     * 获取店铺信息（带缓存）
     */
    @Override
    @Cacheable(value = CACHE_NAME, key = CACHE_KEY)
    public ShopDomain getShopInfo() {
        log.debug("从数据库获取店铺信息");
        
        try {
            // L3 -> L4: Service调用Mapper获取数据库实体
            LambdaQueryWrapper<Shop> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.last("LIMIT 1");
            Shop shopEntity = shopMapper.selectOne(queryWrapper);
            
            if (shopEntity == null) {
                log.warn("店铺信息未找到，创建默认店铺信息");
                shopEntity = createDefaultShopEntity();
                
                // 尝试保存默认店铺信息到数据库
                try {
                    this.saveDefaultShop(shopEntity);
                } catch (Exception saveException) {
                    log.debug("无法保存默认店铺信息（可能是只读环境）: {}", saveException.getMessage());
                }
            }
            log.info("shop info:{}",shopEntity);
            // L4 -> L3: Entity转换为Domain
            return ShopConverter.entityToDomain(shopEntity);
            
        } catch (Exception e) {
            log.error("获取店铺信息异常，返回默认数据", e);
            return createDefaultShopDomain();
        }
    }

    /**
     * 更新店铺信息（清除缓存）
     */
    @Override
    @Transactional
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public boolean updateShopInfo(ShopDomain shopDomain) {
        log.debug("更新店铺信息: {}", shopDomain.getName());
        
        try {
            // 业务逻辑验证
            if (!shopDomain.isComplete()) {
                throw new IllegalArgumentException("店铺信息不完整");
            }
            
            if (!shopDomain.isValidCoordinates()) {
                throw new IllegalArgumentException("坐标信息不正确");
            }
            
            if (!shopDomain.isValidBusinessHours()) {
                throw new IllegalArgumentException("营业时间格式不正确");
            }
            
            // 查找现有店铺信息
            LambdaQueryWrapper<Shop> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.last("LIMIT 1");
            Shop existingShop = shopMapper.selectOne(queryWrapper);
            
            // L3 -> L4: Domain转换为Entity
            Shop shopEntity = ShopConverter.domainToEntity(shopDomain);
            
            if (existingShop != null && existingShop.getId() != null) {
                // 更新现有店铺
                shopEntity.setId(existingShop.getId());
                return shopMapper.updateById(shopEntity) > 0;
            } else {
                // 创建新店铺
                return shopMapper.insert(shopEntity) > 0;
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
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public boolean addCarouselImage(String imageUrl) {
        log.debug("添加轮播图片: {}", imageUrl);
        
        try {
            ShopDomain shopDomain = getShopInfoFromDb();
            List<String> images = new ArrayList<>(shopDomain.getImages());
            
            if (!images.contains(imageUrl)) {
                images.add(imageUrl);
                shopDomain.setImages(images);
                
                // 验证图片数量
                if (!shopDomain.isValidImageCount()) {
                    throw new IllegalArgumentException("轮播图片数量不能超过10张");
                }
                
                return updateShopInfo(shopDomain);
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
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public boolean removeCarouselImage(String imageUrl) {
        log.debug("删除轮播图片: {}", imageUrl);
        
        try {
            ShopDomain shopDomain = getShopInfoFromDb();
            List<String> images = new ArrayList<>(shopDomain.getImages());
            
            if (images.remove(imageUrl)) {
                shopDomain.setImages(images);
                return updateShopInfo(shopDomain);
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
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public boolean updateNotice(String notice) {
        log.debug("更新店铺公告: {}", notice);
        
        try {
            // 验证公告内容
            if (StrUtil.isBlank(notice)) {
                throw new IllegalArgumentException("公告内容不能为空");
            }
            
            if (notice.length() > 500) {
                throw new IllegalArgumentException("公告内容不能超过500个字符");
            }
            
            ShopDomain shopDomain = getShopInfoFromDb();
            shopDomain.setNotice(notice.trim());
            
            boolean result = updateShopInfo(shopDomain);
            
            if (result) {
                log.info("店铺公告更新成功: {}", notice);
            }
            
            return result;
        } catch (Exception e) {
            log.error("更新店铺公告失败", e);
            return false;
        }
    }

    /**
     * 更新营业时间
     */
    @Override
    @Transactional
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public boolean updateBusinessHours(String businessHours) {
        log.debug("更新营业时间: {}", businessHours);
        
        try {
            // 验证营业时间格式
            if (StrUtil.isBlank(businessHours)) {
                throw new IllegalArgumentException("营业时间不能为空");
            }
            
            ShopDomain shopDomain = getShopInfoFromDb();
            shopDomain.setBusinessHours(businessHours.trim());
            
            if (!shopDomain.isValidBusinessHours()) {
                throw new IllegalArgumentException("营业时间格式不正确，应为HH:mm-HH:mm或全天营业");
            }
            
            boolean result = updateShopInfo(shopDomain);
            
            if (result) {
                log.info("营业时间更新成功: {}", businessHours);
            }
            
            return result;
        } catch (Exception e) {
            log.error("更新营业时间失败", e);
            return false;
        }
    }

    /**
     * 获取店铺公告
     */
    @Override
    public String getNotice() {
        log.debug("获取店铺公告");
        
        try {
            ShopDomain shopDomain = getShopInfo();
            return shopDomain.getNotice() != null ? shopDomain.getNotice() : "";
        } catch (Exception e) {
            log.error("获取店铺公告失败", e);
            return "欢迎光临！";
        }
    }

    /**
     * 获取营业时间
     */
    @Override
    public String getBusinessHours() {
        log.debug("获取营业时间");
        
        try {
            ShopDomain shopDomain = getShopInfo();
            return shopDomain.getBusinessHours() != null ? shopDomain.getBusinessHours() : "9:00-21:00";
        } catch (Exception e) {
            log.error("获取营业时间失败", e);
            return "9:00-21:00";
        }
    }

    /**
     * 批量更新店铺公告和营业时间
     */
    @Override
    @Transactional
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public boolean updateNoticeAndBusinessHours(String notice, String businessHours) {
        log.debug("批量更新店铺公告和营业时间: notice={}, businessHours={}", notice, businessHours);
        
        try {
            // 验证参数
            if (StrUtil.isNotBlank(notice) && notice.length() > 500) {
                throw new IllegalArgumentException("公告内容不能超过500个字符");
            }
            
            ShopDomain shopDomain = getShopInfoFromDb();
            
            if (StrUtil.isNotBlank(notice)) {
                shopDomain.setNotice(notice.trim());
            }
            
            if (StrUtil.isNotBlank(businessHours)) {
                shopDomain.setBusinessHours(businessHours.trim());
                if (!shopDomain.isValidBusinessHours()) {
                    throw new IllegalArgumentException("营业时间格式不正确");
                }
            }
            
            boolean result = updateShopInfo(shopDomain);
            
            if (result) {
                log.info("店铺公告和营业时间批量更新成功");
            }
            
            return result;
        } catch (Exception e) {
            log.error("批量更新店铺公告和营业时间失败", e);
            return false;
        }
    }

    /**
     * 保存默认店铺信息（需要写权限）
     */
    @Transactional
    public void saveDefaultShop(Shop shop) {
        shopMapper.insert(shop);
        log.info("默认店铺信息已保存到数据库");
    }

    /**
     * 创建默认店铺实体
     */
    private Shop createDefaultShopEntity() {
        Shop shop = new Shop();
        shop.setName("蔓莎公主摄影工作室");
        shop.setAddress("请设置店铺地址");
        shop.setBusinessHours("9:00-21:00");
        shop.setNotice("欢迎光临！");
        shop.setImages("");
        shop.setTags("");
        return shop;
    }

    /**
     * 创建默认店铺领域模型
     */
    private ShopDomain createDefaultShopDomain() {
        return ShopDomain.builder()
                .name("蔓莎公主摄影工作室")
                .address("请设置店铺地址")
                .businessHours("9:00-21:00")
                .notice("欢迎光临！")
                .images(new ArrayList<>())
                .tags(new ArrayList<>())
                .build();
    }

    /**
     * 直接从数据库获取店铺信息（不使用缓存）
     */
    private ShopDomain getShopInfoFromDb() {
        LambdaQueryWrapper<Shop> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.last("LIMIT 1");
        
        Shop shopEntity = shopMapper.selectOne(queryWrapper);
        if (shopEntity == null) {
            shopEntity = createDefaultShopEntity();
            shopMapper.insert(shopEntity);
        }
        
        return ShopConverter.entityToDomain(shopEntity);
    }
}