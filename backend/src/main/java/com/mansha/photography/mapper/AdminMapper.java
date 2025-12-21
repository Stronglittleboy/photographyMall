package com.mansha.photography.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mansha.photography.entity.Admin;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 管理员 Mapper 接口
 */
@Mapper
public interface AdminMapper extends BaseMapper<Admin> {
    
    @Select("SELECT COUNT(*) FROM admins")
    Long selectCount();
    
    @Insert("INSERT INTO admins (username, password, email, real_name, phone, role, enabled, avatar, created_at, updated_at) " +
            "VALUES (#{username}, #{password}, #{email}, #{realName}, #{phone}, #{role}, #{enabled}, #{avatar}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Admin admin);
    
    @Select("SELECT * FROM admins WHERE id = #{id}")
    Admin selectById(Long id);
    
    @Select("SELECT * FROM admins WHERE username = #{username}")
    Admin selectByUsername(String username);
    
    @Select("SELECT * FROM admins")
    List<Admin> selectAll();
    
    @Update("UPDATE admins SET username=#{username}, password=#{password}, email=#{email}, " +
            "real_name=#{realName}, phone=#{phone}, role=#{role}, is_active=#{isActive}, " +
            "avatar=#{avatar}, updated_at=NOW() WHERE id=#{id}")
    int updateById(Admin admin);
    
    @Delete("DELETE FROM admins WHERE id = #{id}")
    int deleteById(Long id);
}