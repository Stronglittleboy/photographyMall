package com.mansha.photography.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mansha.photography.infrastructure.persistence.entity.ImageResource;
import org.apache.ibatis.annotations.Mapper;

/**
 * 图片资源数据访问原子 - L4原子层数据访问原子
 * 
 * @author Kiro
 * @since 2025-01-04
 */
@Mapper
public interface ImageResourceMapper extends BaseMapper<ImageResource> {
}