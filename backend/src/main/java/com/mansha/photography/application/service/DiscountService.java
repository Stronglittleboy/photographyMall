package com.mansha.photography.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mansha.photography.infrastructure.persistence.entity.Discount;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 优惠活动服务接口
 * 
 * @author Kiro
 * @since 2024-12-20
 */
public interface DiscountService extends IService<Discount> {
    
    /**
     * 获取当前有效的优惠活动
     * 
     * @return 优惠活动列表
     */
    List<Discount> getActiveDiscounts();
    
    /**
     * 分页查询优惠活动（管理端）
     * 
     * @param page 当前页
     * @param size 每页大小
     * @param isActive 是否启用
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 分页结果
     */
    IPage<Discount> getDiscountsPage(int page, int size, Boolean isActive, 
                                     LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * 创建优惠活动
     * 
     * @param discount 优惠活动信息
     * @return 创建结果
     */
    boolean createDiscount(Discount discount);
    
    /**
     * 更新优惠活动
     * 
     * @param discount 优惠活动信息
     * @return 更新结果
     */
    boolean updateDiscount(Discount discount);
    
    /**
     * 删除优惠活动
     * 
     * @param discountId 优惠活动ID
     * @return 删除结果
     */
    boolean deleteDiscount(String discountId);
    
    /**
     * 启用/禁用优惠活动
     * 
     * @param discountId 优惠活动ID
     * @param isActive 是否启用
     * @return 更新结果
     */
    boolean toggleDiscountStatus(String discountId, boolean isActive);
    
    /**
     * 计算优惠金额
     * 
     * @param discountId 优惠活动ID
     * @param originalAmount 原始金额
     * @return 优惠后金额
     */
    BigDecimal calculateDiscountAmount(String discountId, BigDecimal originalAmount);
    
    /**
     * 检查优惠活动是否可用
     * 
     * @param discountId 优惠活动ID
     * @param amount 订单金额
     * @return 是否可用
     */
    boolean isDiscountAvailable(String discountId, BigDecimal amount);
    
    /**
     * 使用优惠活动
     * 
     * @param discountId 优惠活动ID
     * @return 使用结果
     */
    boolean useDiscount(String discountId);
    
    /**
     * 批量更新优惠活动
     * 
     * @param discounts 优惠活动列表
     * @return 更新结果
     */
    boolean updateDiscountsBatch(List<Discount> discounts);
}