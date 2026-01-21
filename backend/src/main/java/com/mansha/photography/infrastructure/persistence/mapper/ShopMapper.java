package com.mansha.photography.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mansha.photography.infrastructure.persistence.entity.Shop;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 店铺信息 Mapper 接口 - L4原子层数据访问原子
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Mapper
public interface ShopMapper extends BaseMapper<Shop> {
    
    /**
     * 查询店铺总数
     * @return 店铺总数
     */
    @Select("SELECT COUNT(*) FROM shops")
    Long selectCount();
    
    /**
     * 插入店铺信息
     * @param shop 店铺信息
     * @return 影响行数
     */
    @Insert("INSERT INTO shops (name, tags, address, guide, parking, latitude, longitude, notice, business_hours, images, created_at, updated_at) " +
            "VALUES (#{name}, #{tags}, #{address}, #{guide}, #{parking}, " +
            "#{latitude}, #{longitude}, #{notice}, #{businessHours}, #{images}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Shop shop);
    
    /**
     * 根据ID查询店铺信息
     * @param id 店铺ID
     * @return 店铺信息
     */
    @Select("SELECT * FROM shops WHERE id = #{id}")
    Shop selectById(Long id);
    
    /**
     * 查询所有店铺信息
     * @return 店铺信息列表
     */
    @Select("SELECT * FROM shops")
    List<Shop> selectAll();
    
    /**
     * 根据ID更新店铺信息
     * @param shop 店铺信息
     * @return 影响行数
     */
    @Update("UPDATE shops SET name=#{name}, tags=#{tags}, " +
            "address=#{address}, guide=#{guide}, parking=#{parking}, latitude=#{latitude}, longitude=#{longitude}, " +
            "notice=#{notice}, business_hours=#{businessHours}, images=#{images}, " +
            "updated_at=NOW() WHERE id=#{id}")
    int updateById(Shop shop);
    
    /**
     * 根据ID删除店铺信息
     * @param id 店铺ID
     * @return 影响行数
     */
    @Delete("DELETE FROM shops WHERE id = #{id}")
    int deleteById(Long id);
}