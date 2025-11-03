package com.warehouse.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

/**
 * 登录响应DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponse {
    
    private boolean success;
    private String token;
    private UserInfo user;
    private String message;
    
    /**
     * 用户信息内部类
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UserInfo {
        private Long id;
        private String username;
        private String role;
    }
    
    /**
     * 创建成功响应
     */
    public static LoginResponse success(String token, UserInfo user) {
        return new LoginResponse(true, token, user, "登录成功");
    }
    
    /**
     * 创建失败响应
     */
    public static LoginResponse failure(String message) {
        return new LoginResponse(false, null, null, message);
    }
}