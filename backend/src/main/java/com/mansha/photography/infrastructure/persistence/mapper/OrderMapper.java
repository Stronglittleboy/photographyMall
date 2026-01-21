package com.mansha.photography.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mansha.photography.infrastructure.persistence.entity.Order;
import com.mansha.photography.application.service.OrderService.OrderStats;
import com.mansha.photography.application.service.OrderService.UserOrderStats;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单数据访问原子 - L4原子层数据访问原子
 * 提供订单基础数据操作功能
 * 
 * @author Kiro
 * @since 2025-01-03
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    /**
     * 根据用户ID查询订单列表
     * 
     * @param userId 用户ID
     * @return 订单列表
     */
    List<Order> selectByUserId(@Param("userId") String userId);

    /**
     * 分页查询订单（管理端使用）
     * 
     * @param page 分页参数
     * @param status 订单状态（可选）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @param keyword 搜索关键词（可选）
     * @return 分页结果
     */
    IPage<Order> selectPageWithConditions(Page<Order> page,
                                         @Param("status") Order.OrderStatus status,
                                         @Param("startDate") LocalDateTime startDate,
                                         @Param("endDate") LocalDateTime endDate,
                                         @Param("keyword") String keyword);

    /**
     * 统计订单数量
     * 
     * @param status 订单状态（可选）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @return 订单数量
     */
    Long countOrders(@Param("status") Order.OrderStatus status,
                    @Param("startDate") LocalDateTime startDate,
                    @Param("endDate") LocalDateTime endDate);

    /**
     * 获取订单统计信息
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 订单统计
     */
    @Select("SELECT " +
            "COUNT(*) as totalCount, " +
            "COALESCE(SUM(total_amount), 0) as totalAmount, " +
            "COUNT(CASE WHEN status = 'paid' THEN 1 END) as paidCount, " +
            "COALESCE(SUM(CASE WHEN status = 'paid' THEN total_amount ELSE 0 END), 0) as paidAmount " +
            "FROM orders " +
            "WHERE (#{startDate} IS NULL OR created_at >= #{startDate}) " +
            "AND (#{endDate} IS NULL OR created_at <= #{endDate})")
    OrderStats getOrderStats(@Param("startDate") LocalDateTime startDate, 
                            @Param("endDate") LocalDateTime endDate);

    /**
     * 获取用户订单统计信息
     * 
     * @param userId 用户ID
     * @return 用户订单统计
     */
    @Select("SELECT " +
            "COUNT(*) as totalOrders, " +
            "COUNT(CASE WHEN status = 'completed' THEN 1 END) as completedOrders, " +
            "COALESCE(SUM(CASE WHEN status = 'completed' THEN total_amount ELSE 0 END), 0) as totalSpent " +
            "FROM orders WHERE user_id = #{userId}")
    UserOrderStats getUserOrderStats(@Param("userId") String userId);
}