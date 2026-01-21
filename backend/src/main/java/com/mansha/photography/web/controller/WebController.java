package com.mansha.photography.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.Map;

/**
 * Web页面控制器
 */
@Controller
public class WebController {

    /**
     * 处理前端路由，所有admin路径都返回index.html
     */
    @GetMapping({"/admin", "/admin/", "/admin/**"})
    public String admin() {
        return "forward:/admin/index.html";
    }

    /**
     * 根路径重定向到admin
     */
    @GetMapping("/")
    public String index() {
        return "redirect:/admin/";
    }
    
    /**
     * API根路径返回应用信息
     */
    @GetMapping("/api/v1")
    @ResponseBody
    public Map<String, Object> apiInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("application", "蔓莎公主摄影管理系统");
        info.put("version", "1.0.0");
        info.put("status", "running");
        info.put("timestamp", java.time.LocalDateTime.now());
        return info;
    }
}