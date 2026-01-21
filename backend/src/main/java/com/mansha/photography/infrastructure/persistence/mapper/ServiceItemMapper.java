package com.mansha.photography.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mansha.photography.infrastructure.persistence.entity.ServiceItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 服务项目数据访问原子 - L4原子层数据访问原子
 * 
 * @author Kiro
 * @since 2025-01-04
 */
@Mapper
public interface ServiceItemMapper extends BaseMapper<ServiceItem> {
    
    /**
     * 检查服务项目是否有关联订单
     * @param serviceId 服务项目ID
     * @return 是否有关联订单
     */
    @Select("SELECT COUNT(*) > 0 FROM orders WHERE service_items LIKE CONCAT('%\"serviceId\":\"', #{serviceId}, '\"%')")
    boolean hasRelatedOrders(long serviceId);
}