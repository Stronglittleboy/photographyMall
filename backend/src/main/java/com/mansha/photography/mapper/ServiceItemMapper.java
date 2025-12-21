package com.mansha.photography.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mansha.photography.entity.ServiceItem;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 服务项目 Mapper 接口
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Mapper
public interface ServiceItemMapper extends BaseMapper<ServiceItem> {
    
    @Select("SELECT COUNT(*) FROM service_items")
    Long selectCount();
    
    @Insert("INSERT INTO service_items (category_id, name, description, price, original_price, duration, " +
            "image_url, valid_time, created_at, updated_at) " +
            "VALUES (#{categoryId}, #{name}, #{description}, #{price}, #{originalPrice}, #{duration}, " +
            "#{imageUrl}, #{validTime}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ServiceItem item);
    
    @Select("SELECT * FROM service_items WHERE id = #{id}")
    ServiceItem selectById(Long id);
    
    @Select("SELECT * FROM service_items")
    List<ServiceItem> selectAll();

    /**
     * 根据分类ID查询启用的服务项目
     * 
     * @param categoryId 分类ID
     * @return 服务项目列表
     */
    @Select("SELECT * FROM service_items WHERE category_id = #{categoryId} AND enabled = 1")
    List<ServiceItem> selectByCategoryId(@Param("categoryId") Long categoryId);

    /**
     * 查询所有启用的服务项目
     * 
     * @return 服务项目列表
     */
    @Select("SELECT * FROM service_items WHERE enabled = 1")
    List<ServiceItem> selectActiveItems();

    /**
     * 检查服务项目是否有关联的订单
     * 
     * @param serviceItemId 服务项目ID
     * @return 是否有关联订单
     */
    @Select("SELECT COUNT(*) > 0 FROM orders o " +
            "WHERE JSON_CONTAINS(o.service_items, JSON_OBJECT('serviceItemId', #{serviceItemId}))")
    boolean hasRelatedOrders(@Param("serviceItemId") Long serviceItemId);
    
    @Update("UPDATE service_items SET category_id=#{categoryId}, name=#{name}, description=#{description}, " +
            "price=#{price}, original_price=#{originalPrice}, duration=#{duration}, image_url=#{imageUrl}, " +
            "valid_time=#{validTime}, updated_at=NOW() WHERE id=#{id}")
    int updateById(ServiceItem item);
    
    @Delete("DELETE FROM service_items WHERE id = #{id}")
    int deleteById(Long id);
}