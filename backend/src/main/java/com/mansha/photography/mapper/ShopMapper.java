package com.mansha.photography.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mansha.photography.entity.Shop;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 店铺信息 Mapper 接口
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Mapper
public interface ShopMapper extends BaseMapper<Shop> {
    
    @Select("SELECT COUNT(*) FROM shops")
    Long selectCount();
    
    @Insert("INSERT INTO shops (name, tags, address, guide, parking, latitude, longitude, notice, business_hours, images, created_at, updated_at) " +
            "VALUES (#{name}, #{tags,typeHandler=com.mansha.photography.config.ListTypeHandler}, #{address}, #{guide}, #{parking}, " +
            "#{latitude}, #{longitude}, #{notice}, #{businessHours}, #{images,typeHandler=com.mansha.photography.config.ListTypeHandler}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Shop shop);
    
    @Select("SELECT * FROM shops WHERE id = #{id}")
    @Results({
        @Result(property = "tags", column = "tags", typeHandler = com.mansha.photography.config.ListTypeHandler.class),
        @Result(property = "images", column = "images", typeHandler = com.mansha.photography.config.ListTypeHandler.class)
    })
    Shop selectById(Long id);
    
    @Select("SELECT * FROM shops")
    @Results({
        @Result(property = "tags", column = "tags", typeHandler = com.mansha.photography.config.ListTypeHandler.class),
        @Result(property = "images", column = "images", typeHandler = com.mansha.photography.config.ListTypeHandler.class)
    })
    List<Shop> selectAll();
    
    @Update("UPDATE shops SET name=#{name}, tags=#{tags,typeHandler=com.mansha.photography.config.ListTypeHandler}, " +
            "address=#{address}, guide=#{guide}, parking=#{parking}, latitude=#{latitude}, longitude=#{longitude}, " +
            "notice=#{notice}, business_hours=#{businessHours}, images=#{images,typeHandler=com.mansha.photography.config.ListTypeHandler}, " +
            "updated_at=NOW() WHERE id=#{id}")
    int updateById(Shop shop);
    
    @Delete("DELETE FROM shops WHERE id = #{id}")
    int deleteById(Long id);
}