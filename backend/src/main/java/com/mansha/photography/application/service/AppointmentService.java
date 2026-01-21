package com.mansha.photography.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mansha.photography.infrastructure.persistence.entity.Appointment;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 预约服务接口
 * 
 * @author Kiro
 * @since 2024-12-20
 */
public interface AppointmentService extends IService<Appointment> {
    
    /**
     * 根据用户ID获取预约列表
     * 
     * @param userId 用户ID
     * @return 预约列表
     */
    List<Appointment> getAppointmentsByUserId(Long userId);
    
    /**
     * 根据预约号获取预约
     * 
     * @param appointmentNo 预约号
     * @return 预约信息
     */
    Appointment getAppointmentByNo(String appointmentNo);
    
    /**
     * 分页查询预约（管理端）
     * 
     * @param page 当前页
     * @param size 每页大小
     * @param status 预约状态
     * @param date 指定日期
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 分页结果
     */
    IPage<Appointment> getAppointmentsPage(int page, int size, String status, 
                                           LocalDate date, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * 创建预约
     * 
     * @param appointment 预约信息
     * @return 创建的预约
     */
    Appointment createAppointment(Appointment appointment);
    
    /**
     * 更新预约状态
     * 
     * @param appointmentId 预约ID
     * @param status 新状态
     * @param notes 备注
     * @return 更新结果
     */
    boolean updateAppointmentStatus(String appointmentId, String status, String notes);
    
    /**
     * 取消预约
     * 
     * @param appointmentId 预约ID
     * @param reason 取消原因
     * @return 取消结果
     */
    boolean cancelAppointment(String appointmentId, String reason);
    
    /**
     * 检查时间冲突
     * 
     * @param appointmentTime 预约时间
     * @param duration 持续时间（分钟）
     * @return 是否有冲突
     */
    boolean hasTimeConflict(LocalDateTime appointmentTime, Integer duration);
    
    /**
     * 获取预约日历数据
     * 
     * @param year 年份
     * @param month 月份
     * @return 日历数据
     */
    Map<String, List<AppointmentCalendarItem>> getAppointmentCalendar(int year, int month);
    
    /**
     * 获取预约统计
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 预约统计
     */
    AppointmentStats getAppointmentStats(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * 获取可用时间段
     * 
     * @param date 日期
     * @param duration 持续时间（分钟）
     * @return 可用时间段列表
     */
    List<String> getAvailableTimeSlots(LocalDate date, Integer duration);
    
    /**
     * 预约日历项
     */
    public static class AppointmentCalendarItem {
        private String id;
        private String time;
        private String customerName;
        private String serviceType;
        private String status;
        
        // Constructors
        public AppointmentCalendarItem() {}
        
        public AppointmentCalendarItem(String id, String time, String customerName, String serviceType, String status) {
            this.id = id;
            this.time = time;
            this.customerName = customerName;
            this.serviceType = serviceType;
            this.status = status;
        }
        
        // Getters and setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        
        public String getTime() { return time; }
        public void setTime(String time) { this.time = time; }
        
        public String getCustomerName() { return customerName; }
        public void setCustomerName(String customerName) { this.customerName = customerName; }
        
        public String getServiceType() { return serviceType; }
        public void setServiceType(String serviceType) { this.serviceType = serviceType; }
        
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }
    
    /**
     * 预约统计信息
     */
    public static class AppointmentStats {
        private Long totalCount;
        private Long pendingCount;
        private Long confirmedCount;
        private Long completedCount;
        private Long cancelledCount;
        
        public static AppointmentStatsBuilder builder() {
            return new AppointmentStatsBuilder();
        }
        
        public static class AppointmentStatsBuilder {
            private Long totalCount;
            private Long pendingCount;
            private Long confirmedCount;
            private Long completedCount;
            private Long cancelledCount;
            
            public AppointmentStatsBuilder totalCount(Long totalCount) {
                this.totalCount = totalCount;
                return this;
            }
            
            public AppointmentStatsBuilder pendingCount(Long pendingCount) {
                this.pendingCount = pendingCount;
                return this;
            }
            
            public AppointmentStatsBuilder confirmedCount(Long confirmedCount) {
                this.confirmedCount = confirmedCount;
                return this;
            }
            
            public AppointmentStatsBuilder completedCount(Long completedCount) {
                this.completedCount = completedCount;
                return this;
            }
            
            public AppointmentStatsBuilder cancelledCount(Long cancelledCount) {
                this.cancelledCount = cancelledCount;
                return this;
            }
            
            public AppointmentStats build() {
                AppointmentStats stats = new AppointmentStats();
                stats.totalCount = this.totalCount;
                stats.pendingCount = this.pendingCount;
                stats.confirmedCount = this.confirmedCount;
                stats.completedCount = this.completedCount;
                stats.cancelledCount = this.cancelledCount;
                return stats;
            }
        }
        
        // Getters and setters
        public Long getTotalCount() { return totalCount; }
        public void setTotalCount(Long totalCount) { this.totalCount = totalCount; }
        
        public Long getPendingCount() { return pendingCount; }
        public void setPendingCount(Long pendingCount) { this.pendingCount = pendingCount; }
        
        public Long getConfirmedCount() { return confirmedCount; }
        public void setConfirmedCount(Long confirmedCount) { this.confirmedCount = confirmedCount; }
        
        public Long getCompletedCount() { return completedCount; }
        public void setCompletedCount(Long completedCount) { this.completedCount = completedCount; }
        
        public Long getCancelledCount() { return cancelledCount; }
        public void setCancelledCount(Long cancelledCount) { this.cancelledCount = cancelledCount; }
    }
}