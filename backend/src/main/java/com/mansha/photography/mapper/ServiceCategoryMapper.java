package com.mansha.photography.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mansha.photography.entity.ServiceCategory;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 服务分类 Mapper 接口
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Mapper
public interface ServiceCategoryMapper extends BaseMapper<ServiceCategory> {
    
    @Select("SELECT COUNT(*) FROM service_categories")
    Long selectCount();
    
    @Insert("INSERT INTO service_categories (name, description, sort_order, created_at, updated_at) " +
            "VALUES (#{name}, #{description}, #{sortOrder}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ServiceCategory category);
    
    @Select("SELECT * FROM service_categories WHERE id = #{id}")
    ServiceCategory selectById(Long id);
    
    @Select("SELECT * FROM service_categories")
    List<ServiceCategory> selectAll();

    /**
     * 查询启用的服务分类，按排序字段排序
     * 
     * @return 服务分类列表
     */
    @Select("SELECT * FROM service_categories WHERE enabled = 1 ORDER BY sort_order ASC")
    List<ServiceCategory> selectActiveCategories();

    /**
     * 查询所有服务分类，按排序字段排序（管理端使用）
     * 
     * @return 服务分类列表
     */
    @Select("SELECT * FROM service_categories ORDER BY sort_order ASC")
    List<ServiceCategory> selectAllCategoriesOrderBySort();

    /**
     * 检查分类下是否有服务项目
     * 
     * @param categoryId 分类ID
     * @return 是否有服务项目
     */
    @Select("SELECT COUNT(*) > 0 FROM service_items WHERE category_id = #{categoryId}")
    boolean hasServiceItems(@Param("categoryId") Long categoryId);
    
    @Update("UPDATE service_categories SET name=#{name}, description=#{description}, " +
            "sort_order=#{sortOrder}, updated_at=NOW() WHERE id=#{id}")
    int updateById(ServiceCategory category);
    
    @Delete("DELETE FROM service_categories WHERE id = #{id}")
    int deleteById(Long id);
}