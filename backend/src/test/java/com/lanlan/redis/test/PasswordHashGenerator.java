package com.lanlan.redis.test;

import cn.hutool.crypto.digest.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 密码Hash生成工具（用于生成数据库初始化脚本）
 */
public class PasswordHashGenerator {

    
    public static void main(String[] args) throws InstantiationException, IllegalAccessException {
        // 生成admin123的BCrypt hash
        String password1 = "admin123";
        PasswordEncoder pass = new BCryptPasswordEncoder();
        System.out.println(pass.encode(password1));
    }
}

