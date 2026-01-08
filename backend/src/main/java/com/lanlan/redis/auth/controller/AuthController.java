package com.lanlan.redis.auth.controller;

import com.lanlan.redis.auth.dto.LoginRequest;
import com.lanlan.redis.auth.dto.LoginResponse;
import com.lanlan.redis.auth.entity.RedisUser;
import com.lanlan.redis.auth.service.SysUserService;
import com.lanlan.redis.common.config.DataSourceContextHolder;
import com.lanlan.redis.common.exception.BusinessException;
import com.lanlan.redis.common.response.Result;
import com.lanlan.redis.common.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 *
 * @author lanlan
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Validated @RequestBody LoginRequest request) {
        // 设置数据源
        DataSourceContextHolder.setDataSource(request.getDatasourceType());
        
        try {
            // 查询用户
            RedisUser user = sysUserService.getUserByUsername(request.getUsername());
            if (user == null) {
                throw new BusinessException("用户名或密码错误");
            }

            // 验证密码
            if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                throw new BusinessException("用户名或密码错误");
            }

            // 生成Token
            String token = jwtUtil.generateToken(user.getUsername(), user.getId());

            // 构建响应
            LoginResponse response = new LoginResponse();
            response.setToken(token);
            response.setUserId(user.getId());
            response.setUsername(user.getUsername());
            response.setNickname(user.getNickname());
            response.setAvatar(user.getAvatar());

            return Result.success("登录成功", response);
        } finally {
            DataSourceContextHolder.clearDataSource();
        }
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<String> register(@Validated @RequestBody RedisUser user,
                                  @RequestParam String datasourceType) {
        sysUserService.register(user, datasourceType);
        return Result.success("注册成功");
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    public Result<String> logout() {
        return Result.success("退出成功");
    }

    /**
     * 修改当前用户密码
     */
    @PutMapping("/change-password")
    public Result<String> changeMyPassword(@RequestParam String oldPassword, 
                                            @RequestParam String newPassword) {
        // 获取当前登录用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BusinessException("未登录");
        }

        Object principal = authentication.getPrincipal();
        if (!(principal instanceof UserDetails)) {
            throw new BusinessException("用户信息无效");
        }

        String username = ((UserDetails) principal).getUsername();
        RedisUser user = sysUserService.getUserByUsername(username);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 调用修改密码服务
        sysUserService.changePassword(user.getId(), oldPassword, newPassword);
        
        return Result.success("密码修改成功，请重新登录");
    }
}

