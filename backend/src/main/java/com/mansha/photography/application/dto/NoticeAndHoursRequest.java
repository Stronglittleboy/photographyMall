package com.mansha.photography.application.dto;

import lombok.Data;

import javax.validation.constraints.Size;

/**
 * 店铺公告和营业时间更新请求
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Data
public class NoticeAndHoursRequest {

    /**
     * 店铺公告
     */
    @Size(max = 500, message = "公告内容不能超过500个字符")
    private String notice;

    /**
     * 营业时间
     */
    @Size(max = 50, message = "营业时间不能超过50个字符")
    private String businessHours;
}