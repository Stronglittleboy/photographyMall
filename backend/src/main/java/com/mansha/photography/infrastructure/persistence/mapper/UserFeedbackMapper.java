package com.mansha.photography.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mansha.photography.infrastructure.persistence.entity.UserFeedback;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户反馈数据访问原子 - L4原子层数据访问原子
 * 
 * @author Kiro
 * @since 2025-01-04
 */
@Mapper
public interface UserFeedbackMapper extends BaseMapper<UserFeedback> {
}