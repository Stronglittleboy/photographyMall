package com.mansha.photography.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mansha.photography.entity.Appointment;
import com.mansha.photography.service.AppointmentService.AppointmentCalendarItem;
import com.mansha.photography.service.AppointmentService.AppointmentStats;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约 Mapper 接口
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Mapper
public interface AppointmentMapper extends BaseMapper<Appointment> {

    /**
     * 根据用户ID查询预约列表
     * 
     * @param userId 用户ID
     * @return 预约列表
     */
    List<Appointment> selectByUserId(@Param("userId") String userId);

    /**
     * 检查时间冲突的预约
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param excludeId 排除的预约ID（用于更新时排除自己）
     * @return 冲突的预约列表
     */
    List<Appointment> selectConflictAppointments(@Param("startTime") LocalDateTime startTime,
                                               @Param("endTime") LocalDateTime endTime,
                                               @Param("excludeId") String excludeId);

    /**
     * 分页查询预约（管理端使用）
     * 
     * @param page 分页参数
     * @param status 预约状态（可选）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @return 分页结果
     */
    IPage<Appointment> selectPageWithConditions(Page<Appointment> page,
                                              @Param("status") Appointment.AppointmentStatus status,
                                              @Param("startDate") LocalDateTime startDate,
                                              @Param("endDate") LocalDateTime endDate);

    /**
     * 查询指定日期范围内的预约（用于日历视图）
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 预约列表
     */
    List<Appointment> selectByDateRange(@Param("startDate") LocalDateTime startDate,
                                      @Param("endDate") LocalDateTime endDate);

    /**
     * 统计预约数量
     * 
     * @param status 预约状态（可选）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @return 预约数量
     */
    Long countAppointments(@Param("status") Appointment.AppointmentStatus status,
                          @Param("startDate") LocalDateTime startDate,
                          @Param("endDate") LocalDateTime endDate);

    /**
     * 获取预约日历数据
     * 
     * @param year 年份
     * @param month 月份
     * @return 日历数据
     */
    @Select("SELECT DATE(appointment_time) as date, " +
            "TIME_FORMAT(appointment_time, '%H:%i') as time, " +
            "customer_name as customerName, " +
            "service_type as serviceType, " +
            "status " +
            "FROM appointments " +
            "WHERE YEAR(appointment_time) = #{year} " +
            "AND MONTH(appointment_time) = #{month} " +
            "AND status != 'cancelled' " +
            "ORDER BY appointment_time")
    java.util.Map<String, java.util.List<AppointmentCalendarItem>> getAppointmentCalendar(@Param("year") int year, @Param("month") int month);

    /**
     * 获取预约统计信息
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 预约统计
     */
    @Select("SELECT " +
            "COUNT(*) as totalCount, " +
            "COUNT(CASE WHEN status = 'pending' THEN 1 END) as pendingCount, " +
            "COUNT(CASE WHEN status = 'confirmed' THEN 1 END) as confirmedCount, " +
            "COUNT(CASE WHEN status = 'completed' THEN 1 END) as completedCount, " +
            "COUNT(CASE WHEN status = 'cancelled' THEN 1 END) as cancelledCount " +
            "FROM appointments " +
            "WHERE (#{startDate} IS NULL OR appointment_time >= #{startDate}) " +
            "AND (#{endDate} IS NULL OR appointment_time <= #{endDate})")
    AppointmentStats getAppointmentStats(@Param("startDate") LocalDateTime startDate, 
                                        @Param("endDate") LocalDateTime endDate);

    /**
     * 获取可用时间段
     * 
     * @param date 日期
     * @param duration 持续时间（分钟）
     * @return 可用时间段列表
     */
    @Select("SELECT DISTINCT TIME_FORMAT(slot_time, '%H:%i') as timeSlot " +
            "FROM (" +
            "  SELECT DATE_ADD(CONCAT(#{date}, ' 09:00:00'), INTERVAL n.num * 30 MINUTE) as slot_time " +
            "  FROM (SELECT 0 as num UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 " +
            "        UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 " +
            "        UNION SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 " +
            "        UNION SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 " +
            "        UNION SELECT 20 UNION SELECT 21 UNION SELECT 22 UNION SELECT 23) n " +
            "  WHERE TIME(DATE_ADD(CONCAT(#{date}, ' 09:00:00'), INTERVAL n.num * 30 MINUTE)) <= '21:00:00' " +
            ") slots " +
            "WHERE NOT EXISTS (" +
            "  SELECT 1 FROM appointments a " +
            "  WHERE DATE(a.appointment_time) = #{date} " +
            "  AND a.status != 'cancelled' " +
            "  AND slot_time < DATE_ADD(a.appointment_time, INTERVAL COALESCE(a.duration, 60) MINUTE) " +
            "  AND DATE_ADD(slot_time, INTERVAL #{duration} MINUTE) > a.appointment_time" +
            ") " +
            "ORDER BY slot_time")
    java.util.List<String> getAvailableTimeSlots(@Param("date") java.time.LocalDate date, @Param("duration") Integer duration);
}