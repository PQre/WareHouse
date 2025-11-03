package com.warehouse.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 主页控制器
 * 处理根路径和静态页面请求
 */
@Controller
public class HomeController {
    
    /**
     * 处理根路径请求，重定向到主页
     * @return 重定向到index.html
     */
    @GetMapping("/")
    public String home() {
        return "forward:/index.html";
    }
    
    /**
     * 处理登录页面请求
     * @return 登录页面
     */
    @GetMapping("/login")
    public String login() {
        return "forward:/login.html";
    }
    
    /**
     * 处理错误页面
     * @return 错误页面
     */
    @GetMapping("/error")
    public String error() {
        return "forward:/index.html";
    }
}