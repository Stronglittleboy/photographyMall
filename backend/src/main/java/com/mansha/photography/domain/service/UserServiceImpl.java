package com.mansha.photography.domain.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mansha.photography.infrastructure.persistence.entity.User;
import com.mansha.photography.infrastructure.persistence.mapper.UserMapper;
import com.mansha.photography.application.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import cn.hutool.core.util.StrUtil;

/**
 * 用户服务实现类
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Slf4j
@Service
@Transactional(readOnly = true)
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private static final String CACHE_NAME = "users";
    
    private final UserMapper userMapper;
    
    public UserServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    /**
     * 根据小红书OpenID获取用户
     */
    @Override
    @Cacheable(value = CACHE_NAME, key = "'openid:' + #openId")
    public User getUserByOpenId(String openId) {
        log.debug("根据OpenID获取用户: {}", openId);
        
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getXhsOpenId, openId);
        
        return this.getOne(queryWrapper);
    }

    /**
     * 创建或更新用户信息
     */
    @Override
    @Transactional
    @CacheEvict(value = CACHE_NAME, key = "'openid:' + #user.xhsOpenId")
    public User createOrUpdateUser(User user) {
        log.debug("创建或更新用户: {}", user.getNickName());
        
        try {
            // 查找现有用户
            User existingUser = getUserByOpenId(user.getXhsOpenId());
            
            if (existingUser != null) {
                // 更新现有用户信息
                existingUser.setNickName(user.getNickName());
                existingUser.setAvatarUrl(user.getAvatarUrl());
                if (StrUtil.isNotBlank(user.getPhone())) {
                    existingUser.setPhone(user.getPhone());
                }
                
                this.updateById(existingUser);
                return existingUser;
            } else {
                // 创建新用户
                this.save(user);
                return user;
            }
        } catch (Exception e) {
            log.error("创建或更新用户失败", e);
            throw new RuntimeException("用户信息处理失败", e);
        }
    }

    /**
     * 更新用户手机号
     */
    @Override
    @Transactional
    @CacheEvict(value = CACHE_NAME, key = "'openid:' + #user.xhsOpenId")
    public boolean updateUserPhone(String userId, String phone) {
        log.debug("更新用户手机号: userId={}, phone={}", userId, phone);
        
        try {
            User user = this.getById(userId);
            if (user == null) {
                log.warn("用户不存在: {}", userId);
                return false;
            }
            
            user.setPhone(phone);
            return this.updateById(user);
        } catch (Exception e) {
            log.error("更新用户手机号失败", e);
            return false;
        }
    }

    /**
     * 获取用户统计信息
     */
    @Override
    public UserStats getUserStats(String userId) {
        log.debug("获取用户统计信息: {}", userId);
        
        try {
            // 简单实现，返回默认统计信息
            return UserStats.builder()
                    .orderCount(0L)
                    .appointmentCount(0L)
                    .totalSpent(0.0)
                    .build();
        } catch (Exception e) {
            log.error("获取用户统计信息失败", e);
            return UserStats.builder()
                    .orderCount(0L)
                    .appointmentCount(0L)
                    .totalSpent(0.0)
                    .build();
        }
    }

    /**
     * 检查用户是否存在
     */
    @Override
    public boolean existsByOpenId(String openId) {
        log.debug("检查用户是否存在: {}", openId);
        
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getXhsOpenId, openId);
        
        return this.count(queryWrapper) > 0;
    }

    /**
     * 获取活跃用户数量
     */
    @Override
    @Cacheable(value = CACHE_NAME, key = "'active_count'")
    public long getActiveUserCount() {
        log.debug("获取活跃用户数量");
        
        try {
            return userMapper.getActiveUserCount();
        } catch (Exception e) {
            log.error("获取活跃用户数量失败", e);
            return 0L;
        }
    }
}