package com.lanlan.redis.auth.dto;

import lombok.Data;

/**
 * 登录响应DTO
 *
 * @author lanlan
 */
@Data
public class LoginResponse {

    /**
     * Token
     */
    private String token;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 头像
     */
    private String avatar;
}

