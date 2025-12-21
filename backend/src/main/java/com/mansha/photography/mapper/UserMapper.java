package com.mansha.photography.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mansha.photography.entity.User;
import com.mansha.photography.service.UserService.UserStats;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 用户信息 Mapper 接口
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据小红书OpenID查询用户
     * 
     * @param xhsOpenId 小红书OpenID
     * @return 用户信息
     */
    User selectByXhsOpenId(@Param("xhsOpenId") String xhsOpenId);

    /**
     * 获取用户统计信息
     * 
     * @param userId 用户ID
     * @return 用户统计信息
     */
    @Select("SELECT " +
            "(SELECT COUNT(*) FROM orders WHERE user_id = #{userId}) as orderCount, " +
            "(SELECT COUNT(*) FROM appointments WHERE user_id = #{userId}) as appointmentCount, " +
            "(SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE user_id = #{userId} AND status = 'completed') as totalSpent")
    UserStats getUserStats(@Param("userId") String userId);

    /**
     * 获取活跃用户数量（最近30天有活动的用户）
     * 
     * @return 活跃用户数量
     */
    @Select("SELECT COUNT(DISTINCT u.id) FROM users u " +
            "LEFT JOIN orders o ON u.id = o.user_id " +
            "LEFT JOIN appointments a ON u.id = a.user_id " +
            "WHERE o.created_at >= DATE_SUB(NOW(), INTERVAL 30 DAY) " +
            "OR a.created_at >= DATE_SUB(NOW(), INTERVAL 30 DAY)")
    long getActiveUserCount();
}