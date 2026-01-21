package com.mansha.photography.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mansha.photography.infrastructure.persistence.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 用户数据访问原子 - L4原子层数据访问原子
 * 
 * @author Kiro
 * @since 2025-01-04
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
    
    /**
     * 获取用户统计信息
     * @param userId 用户ID
     * @return 用户统计信息
     */
    @Select("SELECT COUNT(*) as orderCount, 0 as appointmentCount, 0.0 as totalSpent FROM orders WHERE user_id = #{userId}")
    Object getUserStats(String userId);
    
    /**
     * 获取活跃用户数量
     * @return 活跃用户数量
     */
    @Select("SELECT COUNT(*) FROM users WHERE is_deleted = 0")
    Long getActiveUserCount();
}