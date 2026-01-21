package com.mansha.photography.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mansha.photography.infrastructure.persistence.entity.Admin;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;

/**
 * 管理员数据访问原子 - L4原子层数据访问原子
 * 提供管理员基础数据操作功能
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Mapper
public interface AdminMapper extends BaseMapper<Admin> {
    
    /**
     * 根据用户名查询管理员
     * @param username 用户名
     * @return 管理员信息
     */
    @Select("SELECT * FROM admins WHERE username = #{username} AND is_deleted = 0")
    Admin selectByUsername(String username);
    
    /**
     * 根据邮箱查询管理员
     * @param email 邮箱地址
     * @return 管理员信息
     */
    @Select("SELECT * FROM admins WHERE email = #{email} AND is_deleted = 0")
    Admin selectByEmail(String email);
    
    /**
     * 更新管理员最后登录时间
     * @param id 管理员ID
     * @param lastLoginTime 最后登录时间
     * @return 更新行数
     */
    @Update("UPDATE admins SET last_login_time = #{lastLoginTime}, updated_at = NOW() WHERE id = #{id}")
    int updateLastLoginTime(@Param("id") Long id, @Param("lastLoginTime") LocalDateTime lastLoginTime);
    
    /**
     * 统计激活的管理员数量
     * @return 激活管理员数量
     */
    @Select("SELECT COUNT(*) FROM admins WHERE is_active = true AND is_deleted = 0")
    Long countActiveAdmins();
    
    /**
     * 检查用户名是否存在
     * @param username 用户名
     * @return 是否存在
     */
    @Select("SELECT COUNT(*) > 0 FROM admins WHERE username = #{username} AND is_deleted = 0")
    boolean existsByUsername(String username);
    
    /**
     * 检查邮箱是否存在
     * @param email 邮箱地址
     * @return 是否存在
     */
    @Select("SELECT COUNT(*) > 0 FROM admins WHERE email = #{email} AND is_deleted = 0")
    boolean existsByEmail(String email);
}