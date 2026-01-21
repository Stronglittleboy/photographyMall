package com.mansha.photography.domain.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mansha.photography.infrastructure.persistence.entity.Discount;
import com.mansha.photography.infrastructure.persistence.mapper.DiscountMapper;
import com.mansha.photography.application.service.DiscountService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 优惠活动服务实现类
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Slf4j
@Service
@Transactional(readOnly = true)
public class DiscountServiceImpl extends ServiceImpl<DiscountMapper, Discount> implements DiscountService {

    private final DiscountMapper discountMapper;
    
    public DiscountServiceImpl(DiscountMapper discountMapper) {
        this.discountMapper = discountMapper;
    }

    private static final String CACHE_NAME = "discounts";
    private static final String CACHE_KEY_ACTIVE = "'active'";

    /**
     * 获取当前有效的优惠活动
     */
    @Override
    @Cacheable(value = CACHE_NAME, key = CACHE_KEY_ACTIVE)
    public List<Discount> getActiveDiscounts() {
        log.debug("获取当前有效的优惠活动");
        
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<Discount> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Discount::getIsActive, true)
                   .le(Discount::getValidFrom, now)
                   .ge(Discount::getValidTo, now)
                   .and(wrapper -> wrapper
                       .eq(Discount::getUsageLimit, 0)  // 无限制
                       .or()
                       .apply("used_count < usage_limit")  // 未达到使用限制
                   )
                   .orderByDesc(Discount::getCreatedAt);
        
        return this.list(queryWrapper);
    }

    /**
     * 分页查询优惠活动（管理端）
     */
    @Override
    public IPage<Discount> getDiscountsPage(int page, int size, Boolean isActive, 
                                            LocalDateTime startDate, LocalDateTime endDate) {
        log.debug("分页查询优惠活动: page={}, size={}, isActive={}", page, size, isActive);
        
        Page<Discount> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Discount> queryWrapper = new LambdaQueryWrapper<>();
        
        if (isActive != null) {
            queryWrapper.eq(Discount::getIsActive, isActive);
        }
        
        if (startDate != null) {
            queryWrapper.ge(Discount::getValidFrom, startDate);
        }
        
        if (endDate != null) {
            queryWrapper.le(Discount::getValidTo, endDate);
        }
        
        queryWrapper.orderByDesc(Discount::getCreatedAt);
        
        return this.page(pageParam, queryWrapper);
    }

    /**
     * 创建优惠活动
     */
    @Override
    @Transactional
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public boolean createDiscount(Discount discount) {
        log.debug("创建优惠活动: {}", discount.getTitle());
        
        try {
            // 验证必要字段
            validateDiscount(discount);
            
            // 设置默认值
            if (discount.getUsageLimit() == null) {
                discount.setUsageLimit(0); // 默认无限制
            }
            
            if (discount.getUsedCount() == null) {
                discount.setUsedCount(0);
            }
            
            if (discount.getIsActive() == null) {
                discount.setIsActive(true);
            }
            
            return this.save(discount);
        } catch (Exception e) {
            log.error("创建优惠活动失败", e);
            return false;
        }
    }

    /**
     * 更新优惠活动
     */
    @Override
    @Transactional
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public boolean updateDiscount(Discount discount) {
        log.debug("更新优惠活动: {}", discount.getTitle());
        
        try {
            // 验证优惠活动是否存在
            Discount existing = this.getById(discount.getId());
            if (existing == null) {
                log.warn("优惠活动不存在: {}", discount.getId());
                return false;
            }
            
            // 验证必要字段
            validateDiscount(discount);
            
            return this.updateById(discount);
        } catch (Exception e) {
            log.error("更新优惠活动失败", e);
            return false;
        }
    }

    /**
     * 删除优惠活动
     */
    @Override
    @Transactional
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public boolean deleteDiscount(String discountId) {
        log.debug("删除优惠活动: {}", discountId);
        
        try {
            // 检查是否有关联的订单
            boolean hasOrders = discountMapper.hasRelatedOrders(discountId);
            if (hasOrders) {
                log.warn("优惠活动存在关联订单，无法删除: {}", discountId);
                return false;
            }
            
            return this.removeById(discountId);
        } catch (Exception e) {
            log.error("删除优惠活动失败", e);
            return false;
        }
    }

    /**
     * 启用/禁用优惠活动
     */
    @Override
    @Transactional
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public boolean toggleDiscountStatus(String discountId, boolean isActive) {
        log.debug("切换优惠活动状态: discountId={}, isActive={}", discountId, isActive);
        
        try {
            Discount discount = this.getById(discountId);
            if (discount == null) {
                log.warn("优惠活动不存在: {}", discountId);
                return false;
            }
            
            discount.setIsActive(isActive);
            return this.updateById(discount);
        } catch (Exception e) {
            log.error("切换优惠活动状态失败", e);
            return false;
        }
    }

    /**
     * 计算优惠金额
     */
    @Override
    public BigDecimal calculateDiscountAmount(String discountId, BigDecimal originalAmount) {
        log.debug("计算优惠金额: discountId={}, originalAmount={}", discountId, originalAmount);
        
        try {
            Discount discount = this.getById(discountId);
            if (discount == null || !isDiscountAvailable(discountId, originalAmount)) {
                return originalAmount;
            }
            
            BigDecimal discountAmount = BigDecimal.ZERO;
            
            switch (discount.getDiscountType()) {
                case percentage:
                    // 百分比折扣
                    discountAmount = originalAmount.multiply(discount.getDiscountValue())
                            .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
                    break;
                case fixed:
                    // 固定金额折扣
                    discountAmount = discount.getDiscountValue();
                    break;
                default:
                    log.warn("不支持的优惠类型: {}", discount.getDiscountType());
                    return originalAmount;
            }
            
            // 确保优惠后金额不为负数
            BigDecimal finalAmount = originalAmount.subtract(discountAmount);
            return finalAmount.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : finalAmount;
            
        } catch (Exception e) {
            log.error("计算优惠金额失败", e);
            return originalAmount;
        }
    }

    /**
     * 检查优惠活动是否可用
     */
    @Override
    public boolean isDiscountAvailable(String discountId, BigDecimal amount) {
        log.debug("检查优惠活动是否可用: discountId={}, amount={}", discountId, amount);
        
        try {
            Discount discount = this.getById(discountId);
            if (discount == null) {
                return false;
            }
            
            LocalDateTime now = LocalDateTime.now();
            
            // 检查是否启用
            if (!discount.getIsActive()) {
                return false;
            }
            
            // 检查时间范围
            if (now.isBefore(discount.getValidFrom()) || now.isAfter(discount.getValidTo())) {
                return false;
            }
            
            // 检查最低消费金额
            if (amount.compareTo(discount.getMinAmount()) < 0) {
                return false;
            }
            
            // 检查使用次数限制
            if (discount.getUsageLimit() > 0 && 
                discount.getUsedCount() >= discount.getUsageLimit()) {
                return false;
            }
            
            return true;
        } catch (Exception e) {
            log.error("检查优惠活动可用性失败", e);
            return false;
        }
    }

    /**
     * 使用优惠活动
     */
    @Override
    @Transactional
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public boolean useDiscount(String discountId) {
        log.debug("使用优惠活动: {}", discountId);
        
        try {
            Discount discount = this.getById(discountId);
            if (discount == null) {
                log.warn("优惠活动不存在: {}", discountId);
                return false;
            }
            
            // 增加使用次数
            discount.setUsedCount(discount.getUsedCount() + 1);
            return this.updateById(discount);
        } catch (Exception e) {
            log.error("使用优惠活动失败", e);
            return false;
        }
    }

    /**
     * 验证优惠活动数据
     */
    private void validateDiscount(Discount discount) {
        if (discount.getTitle() == null || discount.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("优惠活动标题不能为空");
        }
        
        if (discount.getDiscountType() == null) {
            throw new IllegalArgumentException("优惠类型不能为空");
        }
        
        if (discount.getDiscountValue() == null || 
            discount.getDiscountValue().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("优惠值必须大于0");
        }
        
        if (discount.getValidFrom() == null || discount.getValidTo() == null) {
            throw new IllegalArgumentException("优惠活动有效期不能为空");
        }
        
        if (discount.getValidFrom().isAfter(discount.getValidTo())) {
            throw new IllegalArgumentException("开始时间不能晚于结束时间");
        }
        
        if (discount.getMinAmount() == null) {
            discount.setMinAmount(BigDecimal.ZERO);
        }
    }

    /**
     * 批量更新优惠活动
     */
    @Override
    @Transactional
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public boolean updateDiscountsBatch(List<Discount> discounts) {
        log.debug("批量更新优惠活动: 数量={}", discounts.size());
        
        try {
            // 验证优惠活动数据
            for (Discount discount : discounts) {
                validateDiscount(discount);
            }
            
            return this.saveOrUpdateBatch(discounts);
        } catch (Exception e) {
            log.error("批量更新优惠活动失败", e);
            return false;
        }
    }
}