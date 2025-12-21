package com.mansha.photography.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mansha.photography.entity.Discount;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 优惠活动 Mapper 接口
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Mapper
public interface DiscountMapper extends BaseMapper<Discount> {

    /**
     * 检查优惠活动是否有关联的订单
     * 
     * @param discountId 优惠活动ID
     * @return 是否有关联订单
     */
    @Select("SELECT COUNT(*) > 0 FROM orders WHERE discount_id = #{discountId}")
    boolean hasRelatedOrders(@Param("discountId") String discountId);
}