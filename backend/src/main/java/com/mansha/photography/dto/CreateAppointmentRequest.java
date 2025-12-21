package com.mansha.photography.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.constraints.*;
import java.time.LocalDateTime;

/**
 * 创建预约请求DTO
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Data
public class CreateAppointmentRequest {

    /**
     * 服务ID
     */
    @NotNull(message = "服务ID不能为空")
    private Long serviceId;

    /**
     * 服务类型
     */
    @NotBlank(message = "服务类型不能为空")
    private String serviceType;

    /**
     * 预约时间
     */
    @NotNull(message = "预约时间不能为空")
    @Future(message = "预约时间必须是未来时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime appointmentTime;

    /**
     * 预约时长(分钟)
     */
    @NotNull(message = "预约时长不能为空")
    @Min(value = 30, message = "预约时长至少30分钟")
    @Max(value = 480, message = "预约时长不能超过8小时")
    private Integer duration;

    /**
     * 客户姓名
     */
    @NotBlank(message = "客户姓名不能为空")
    @Size(min = 2, max = 20, message = "客户姓名长度必须在2-20个字符之间")
    private String customerName;

    /**
     * 客户手机
     */
    @NotBlank(message = "客户手机不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入正确的手机号码")
    private String customerPhone;

    /**
     * 预约人数
     */
    @NotNull(message = "预约人数不能为空")
    @Min(value = 1, message = "预约人数至少1人")
    @Max(value = 10, message = "预约人数不能超过10人")
    private Integer peopleCount;

    /**
     * 总金额
     */
    @NotNull(message = "总金额不能为空")
    @DecimalMin(value = "0.01", message = "总金额必须大于0")
    private Double totalAmount;

    /**
     * 预约备注
     */
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String notes;

    /**
     * 用户ID (可选，用于已登录用户)
     */
    private Long userId;

    /**
     * 店铺ID (默认为1)
     */
    private Long shopId = 1L;
}