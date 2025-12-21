package com.mansha.photography.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mansha.photography.entity.UserFeedback;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户反馈 Mapper 接口
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Mapper
public interface UserFeedbackMapper extends BaseMapper<UserFeedback> {

}