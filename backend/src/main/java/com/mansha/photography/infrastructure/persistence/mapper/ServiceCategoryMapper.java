package com.mansha.photography.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mansha.photography.infrastructure.persistence.entity.ServiceCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 服务分类数据访问原子 - L4原子层数据访问原子
 * 
 * @author Kiro
 * @since 2025-01-04
 */
@Mapper
public interface ServiceCategoryMapper extends BaseMapper<ServiceCategory> {
    
    /**
     * 检查分类是否有关联的服务项目
     * @param categoryId 分类ID
     * @return 是否有关联的服务项目
     */
    @Select("SELECT COUNT(*) > 0 FROM service_items WHERE category_id = #{categoryId} AND is_deleted = 0")
    boolean hasServiceItems(long categoryId);
}