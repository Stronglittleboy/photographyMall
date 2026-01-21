package com.mansha.photography.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mansha.photography.infrastructure.persistence.entity.Appointment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约 Mapper 接口 - L4原子层数据访问原子
 * 使用MyBatis Plus，无需XML文件
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Mapper
public interface AppointmentMapper extends BaseMapper<Appointment> {

    /**
     * 检查时间冲突的预约
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param excludeId 排除的预约ID（用于更新时排除自己）
     * @return 冲突的预约列表
     */
    @Select("SELECT * FROM appointments " +
            "WHERE is_deleted = 0 " +
            "AND status NOT IN ('CANCELLED') " +
            "AND (#{excludeId} IS NULL OR id != #{excludeId}) " +
            "AND appointment_time < #{endTime} " +
            "AND DATE_ADD(appointment_time, INTERVAL COALESCE(duration, 60) MINUTE) > #{startTime}")
    List<Appointment> selectConflictAppointments(@Param("startTime") LocalDateTime startTime,
                                               @Param("endTime") LocalDateTime endTime,
                                               @Param("excludeId") String excludeId);

    /**
     * 获取预约日历列表
     * @param year 年份
     * @param month 月份
     * @return 预约日历列表
     */
    @Select("SELECT DATE(appointment_time) as date, COUNT(*) as count " +
            "FROM appointments " +
            "WHERE YEAR(appointment_time) = #{year} AND MONTH(appointment_time) = #{month} " +
            "AND is_deleted = 0 " +
            "GROUP BY DATE(appointment_time)")
    List<Object> getAppointmentCalendarList(@Param("year") int year, @Param("month") int month);
    
    /**
     * 获取预约统计信息
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 预约统计信息
     */
    @Select("SELECT COUNT(*) as totalCount, " +
            "SUM(CASE WHEN status = 'CONFIRMED' THEN 1 ELSE 0 END) as confirmedCount, " +
            "SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END) as pendingCount " +
            "FROM appointments " +
            "WHERE appointment_time BETWEEN #{startTime} AND #{endTime} " +
            "AND is_deleted = 0")
    Object getAppointmentStats(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 获取可用时间段
     * 
     * @param date 日期
     * @param duration 持续时间（分钟）
     * @return 可用时间段列表
     */
    @Select("SELECT TIME_FORMAT(slot_time, '%H:%i') as timeSlot " +
            "FROM (" +
            "  SELECT ADDTIME(CONCAT(#{date}, ' 09:00:00'), SEC_TO_TIME(n.num * 1800)) as slot_time " +
            "  FROM (SELECT 0 as num UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 " +
            "        UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 " +
            "        UNION SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 " +
            "        UNION SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 " +
            "        UNION SELECT 20 UNION SELECT 21 UNION SELECT 22 UNION SELECT 23) n " +
            "  WHERE TIME(ADDTIME(CONCAT(#{date}, ' 09:00:00'), SEC_TO_TIME(n.num * 1800))) <= '21:00:00' " +
            ") slots " +
            "WHERE NOT EXISTS (" +
            "  SELECT 1 FROM appointments a " +
            "  WHERE DATE(a.appointment_time) = #{date} " +
            "  AND a.is_deleted = 0 " +
            "  AND a.status != 'CANCELLED' " +
            "  AND slot_time < ADDTIME(a.appointment_time, SEC_TO_TIME(COALESCE(a.duration, 60) * 60)) " +
            "  AND ADDTIME(slot_time, SEC_TO_TIME(#{duration} * 60)) > a.appointment_time" +
            ") " +
            "ORDER BY slot_time")
    List<String> getAvailableTimeSlots(@Param("date") java.time.LocalDate date, @Param("duration") Integer duration);
}