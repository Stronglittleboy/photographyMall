package com.mansha.photography.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mansha.photography.infrastructure.persistence.entity.Discount;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 优惠活动数据访问原子 - L4原子层数据访问原子
 * 
 * @author Kiro
 * @since 2025-01-04
 */
@Mapper
public interface DiscountMapper extends BaseMapper<Discount> {
    
    /**
     * 检查优惠活动是否有关联订单
     * @param discountId 优惠活动ID
     * @return 是否有关联订单
     */
    @Select("SELECT COUNT(*) > 0 FROM orders WHERE discount_id = #{discountId}")
    boolean hasRelatedOrders(String discountId);
}