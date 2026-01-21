package com.mansha.photography.domain.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mansha.photography.infrastructure.persistence.entity.Appointment;
import com.mansha.photography.infrastructure.persistence.mapper.AppointmentMapper;
import com.mansha.photography.application.service.AppointmentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.date.DateUtil;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;

/**
 * 预约服务实现类
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Slf4j
@Service
@Transactional(readOnly = true)
public class AppointmentServiceImpl extends ServiceImpl<AppointmentMapper, Appointment> implements AppointmentService {

    private final AppointmentMapper appointmentMapper;
    
    public AppointmentServiceImpl(AppointmentMapper appointmentMapper) {
        this.appointmentMapper = appointmentMapper;
    }

    /**
     * 根据用户ID获取预约列表
     */
    @Override
    public List<Appointment> getAppointmentsByUserId(Long userId) {
        log.debug("根据用户ID获取预约列表: {}", userId);
        
        LambdaQueryWrapper<Appointment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Appointment::getUserId, userId)
                   .orderByDesc(Appointment::getAppointmentTime);
        
        return this.list(queryWrapper);
    }

    /**
     * 根据预约号获取预约
     */
    @Override
    public Appointment getAppointmentByNo(String appointmentNo) {
        log.debug("根据预约号获取预约: {}", appointmentNo);
        
        LambdaQueryWrapper<Appointment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Appointment::getAppointmentNo, appointmentNo);
        
        return this.getOne(queryWrapper);
    }

    /**
     * 分页查询预约（管理端）
     */
    @Override
    public IPage<Appointment> getAppointmentsPage(int page, int size, String status, 
                                                  LocalDate date, LocalDateTime startDate, LocalDateTime endDate) {
        log.debug("分页查询预约: page={}, size={}, status={}, date={}", 
                 page, size, status, date);
        
        Page<Appointment> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Appointment> queryWrapper = new LambdaQueryWrapper<>();
        
        if (StrUtil.isNotBlank(status)) {
            queryWrapper.eq(Appointment::getStatus, status);
        }
        
        if (date != null) {
            LocalDateTime dayStart = date.atStartOfDay();
            LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();
            queryWrapper.ge(Appointment::getAppointmentTime, dayStart)
                       .lt(Appointment::getAppointmentTime, dayEnd);
        }
        
        if (startDate != null) {
            queryWrapper.ge(Appointment::getAppointmentTime, startDate);
        }
        
        if (endDate != null) {
            queryWrapper.le(Appointment::getAppointmentTime, endDate);
        }
        
        queryWrapper.orderByAsc(Appointment::getAppointmentTime);
        
        return this.page(pageParam, queryWrapper);
    }

    /**
     * 创建预约
     */
    @Override
    @Transactional
    public Appointment createAppointment(Appointment appointment) {
        log.debug("创建预约: {}", appointment.getAppointmentNo());
        
        try {
            // 生成预约号（如果未提供）
            if (StrUtil.isBlank(appointment.getAppointmentNo())) {
                appointment.setAppointmentNo(generateAppointmentNo());
            }
            
            // 检查时间冲突
            if (hasTimeConflict(appointment.getAppointmentTime(), appointment.getDuration())) {
                throw new IllegalArgumentException("预约时间冲突，请选择其他时间");
            }
            
            // 验证预约时间不能是过去时间
            if (appointment.getAppointmentTime().isBefore(LocalDateTime.now())) {
                throw new IllegalArgumentException("预约时间不能是过去时间");
            }
            
            // 设置默认状态
            if (appointment.getStatus() == null) {
                appointment.setStatus(Appointment.AppointmentStatus.PENDING);
            }
            
            // 设置默认时长
            if (appointment.getDuration() == null) {
                appointment.setDuration(60); // 默认60分钟
            }
            
            this.save(appointment);
            return appointment;
        } catch (Exception e) {
            log.error("创建预约失败", e);
            throw new RuntimeException("预约创建失败", e);
        }
    }

    /**
     * 更新预约状态
     */
    @Override
    @Transactional
    public boolean updateAppointmentStatus(String appointmentId, String status, String notes) {
        log.debug("更新预约状态: appointmentId={}, status={}, notes={}", appointmentId, status, notes);
        
        try {
            Appointment appointment = this.getById(appointmentId);
            if (appointment == null) {
                log.warn("预约不存在: {}", appointmentId);
                return false;
            }
            
            // 验证状态转换
            if (!isValidStatusTransition(appointment.getStatus().name(), status.toUpperCase())) {
                log.warn("无效的状态转换: {} -> {}", appointment.getStatus(), status);
                return false;
            }
            
            appointment.setStatus(Appointment.AppointmentStatus.valueOf(status.toUpperCase()));
            if (StrUtil.isNotBlank(notes)) {
                appointment.setNotes(notes);
            }
            
            return this.updateById(appointment);
        } catch (Exception e) {
            log.error("更新预约状态失败", e);
            return false;
        }
    }

    /**
     * 取消预约
     */
    @Override
    @Transactional
    public boolean cancelAppointment(String appointmentId, String reason) {
        log.debug("取消预约: appointmentId={}, reason={}", appointmentId, reason);
        
        try {
            Appointment appointment = this.getById(appointmentId);
            if (appointment == null) {
                log.warn("预约不存在: {}", appointmentId);
                return false;
            }
            
            // 只有待确认和已确认的预约可以取消
            if (!"pending".equals(appointment.getStatus()) && !"confirmed".equals(appointment.getStatus())) {
                log.warn("预约状态不允许取消: {}", appointment.getStatus());
                return false;
            }
            
            appointment.setStatus(Appointment.AppointmentStatus.CANCELLED);
            appointment.setNotes(reason);
            
            return this.updateById(appointment);
        } catch (Exception e) {
            log.error("取消预约失败", e);
            return false;
        }
    }

    /**
     * 检查时间冲突
     * 
     * 算法说明：
     * 1. 计算新预约的开始时间和结束时间
     * 2. 查询数据库中所有有效预约（未取消、未删除）
     * 3. 检查时间段是否重叠：新预约开始时间 < 已有预约结束时间 && 新预约结束时间 > 已有预约开始时间
     * 4. 如果有重叠则返回true（有冲突），否则返回false（无冲突）
     */
    @Override
    public boolean hasTimeConflict(LocalDateTime appointmentTime, Integer duration) {
        log.debug("检查时间冲突: appointmentTime={}, duration={}", appointmentTime, duration);
        
        if (appointmentTime == null || duration == null) {
            log.warn("预约时间或时长为空，无法检查冲突");
            return false;
        }
        
        try {
            // 计算新预约的结束时间
            LocalDateTime endTime = appointmentTime.plusMinutes(duration);
            
            // 查询可能冲突的预约
            List<Appointment> conflictAppointments = appointmentMapper.selectConflictAppointments(
                appointmentTime, endTime, null);
            
            boolean hasConflict = !conflictAppointments.isEmpty();
            
            if (hasConflict) {
                log.info("发现时间冲突: 预约时间={}, 时长={}分钟, 冲突预约数量={}", 
                        appointmentTime, duration, conflictAppointments.size());
                
                // 记录冲突的预约详情（用于调试）
                for (Appointment conflict : conflictAppointments) {
                    log.debug("冲突预约: 预约号={}, 时间={}, 时长={}分钟, 状态={}", 
                            conflict.getAppointmentNo(), 
                            conflict.getAppointmentTime(),
                            conflict.getDuration(),
                            conflict.getStatus());
                }
            } else {
                log.debug("无时间冲突: 预约时间={}, 时长={}分钟", appointmentTime, duration);
            }
            
            return hasConflict;
            
        } catch (Exception e) {
            log.error("检查时间冲突异常", e);
            // 异常情况下为了安全起见，返回true（有冲突）
            return true;
        }
    }

    /**
     * 获取预约日历数据
     */
    @Override
    public Map<String, List<AppointmentCalendarItem>> getAppointmentCalendar(int year, int month) {
        log.debug("获取预约日历数据: year={}, month={}", year, month);
        
        try {
            // 简单实现，返回空的日历数据
            Map<String, List<AppointmentCalendarItem>> calendar = new HashMap<>();
            return calendar;
        } catch (Exception e) {
            log.error("获取预约日历数据失败", e);
            return Map.of();
        }
    }

    /**
     * 获取预约统计
     */
    @Override
    public AppointmentStats getAppointmentStats(LocalDateTime startDate, LocalDateTime endDate) {
        log.debug("获取预约统计: startDate={}, endDate={}", startDate, endDate);
        
        try {
            // 简单实现，返回默认统计信息
            return AppointmentStats.builder()
                    .totalCount(0L)
                    .pendingCount(0L)
                    .confirmedCount(0L)
                    .completedCount(0L)
                    .cancelledCount(0L)
                    .build();
        } catch (Exception e) {
            log.error("获取预约统计失败", e);
            return AppointmentStats.builder()
                    .totalCount(0L)
                    .pendingCount(0L)
                    .confirmedCount(0L)
                    .completedCount(0L)
                    .cancelledCount(0L)
                    .build();
        }
    }

    /**
     * 获取可用时间段
     */
    @Override
    public List<String> getAvailableTimeSlots(LocalDate date, Integer duration) {
        log.debug("获取可用时间段: date={}, duration={}", date, duration);
        
        try {
            return appointmentMapper.getAvailableTimeSlots(date, duration);
        } catch (Exception e) {
            log.error("获取可用时间段失败", e);
            return List.of();
        }
    }

    /**
     * 生成预约号
     */
    private String generateAppointmentNo() {
        // 格式: APT + 年月日 + 6位随机数
        String dateStr = DateUtil.format(DateUtil.date(), "yyyyMMdd");
        String randomStr = String.format("%06d", (int)(Math.random() * 1000000));
        return "APT" + dateStr + randomStr;
    }

    /**
     * 验证状态转换是否有效
     */
    private boolean isValidStatusTransition(String currentStatus, String newStatus) {
        // 定义有效的状态转换
        switch (currentStatus) {
            case "pending":
                return "confirmed".equals(newStatus) || "cancelled".equals(newStatus);
            case "confirmed":
                return "completed".equals(newStatus) || "cancelled".equals(newStatus);
            case "completed":
            case "cancelled":
                return false; // 已完成或已取消的预约不能再改变状态
            default:
                return false;
        }
    }
}