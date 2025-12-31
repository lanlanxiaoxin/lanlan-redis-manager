package com.lanlan.redis.redis.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lanlan.redis.common.annotation.OperationLog;
import com.lanlan.redis.common.constant.SystemConstants;
import com.lanlan.redis.common.response.PageResult;
import com.lanlan.redis.common.response.Result;
import com.lanlan.redis.redis.entity.RedisInstance;
import com.lanlan.redis.redis.service.RedisInstanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Redis实例管理控制器
 *
 * @author lanlan
 */
@RestController
@RequestMapping("/redis/instance")
public class RedisInstanceController {

    @Autowired
    private RedisInstanceService redisInstanceService;

    /**
     * 分页查询实例列表
     */
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('redis:instance:query')")
    public PageResult<RedisInstance> page(@RequestParam(defaultValue = "1") Long current,
                                           @RequestParam(defaultValue = "10") Long size,
                                           @RequestParam(required = false) String name,
                                           @RequestParam(required = false) String connectionType) {
        Page<RedisInstance> page = new Page<>(current, size);
        
        LambdaQueryWrapper<RedisInstance> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(name), RedisInstance::getName, name);
        wrapper.eq(StringUtils.hasText(connectionType), RedisInstance::getConnectionType, connectionType);
        wrapper.eq(RedisInstance::getDeleted, SystemConstants.DeleteFlag.NOT_DELETED);
        wrapper.orderByDesc(RedisInstance::getCreateTime);
        
        Page<RedisInstance> result = redisInstanceService.page(page, wrapper);
        
        // 清除密码字段
        result.getRecords().forEach(instance -> instance.setPassword(null));
        
        return PageResult.of(result.getCurrent(), result.getSize(), result.getTotal(), result.getRecords());
    }

    /**
     * 查询所有实例
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('redis:instance:query')")
    public Result<List<RedisInstance>> list() {
        LambdaQueryWrapper<RedisInstance> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RedisInstance::getDeleted, SystemConstants.DeleteFlag.NOT_DELETED);
        wrapper.orderByDesc(RedisInstance::getCreateTime);
        
        List<RedisInstance> instances = redisInstanceService.list(wrapper);
        
        // 清除密码字段
        instances.forEach(instance -> instance.setPassword(null));
        
        return Result.success(instances);
    }

    /**
     * 根据ID查询实例
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('redis:instance:query')")
    public Result<RedisInstance> getById(@PathVariable Long id) {
        RedisInstance instance = redisInstanceService.getById(id);
        if (instance != null) {
            instance.setPassword(null);
        }
        return Result.success(instance);
    }

    /**
     * 新增实例
     */
    @PostMapping
    @PreAuthorize("hasAuthority('redis:instance:add')")
    @OperationLog("新增Redis实例")
    public Result<String> add(@RequestBody RedisInstance instance) {
        redisInstanceService.save(instance);
        return Result.success("新增成功");
    }

    /**
     * 更新实例
     */
    @PutMapping
    @PreAuthorize("hasAuthority('redis:instance:edit')")
    @OperationLog("更新Redis实例")
    public Result<String> update(@RequestBody RedisInstance instance) {
        redisInstanceService.updateById(instance);
        
        // 关闭旧连接
        redisInstanceService.closeConnection(instance.getId());
        
        return Result.success("更新成功");
    }

    /**
     * 删除实例
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('redis:instance:delete')")
    @OperationLog("删除Redis实例")
    public Result<String> delete(@PathVariable Long id) {
        // 关闭连接
        redisInstanceService.closeConnection(id);
        
        // 删除实例
        redisInstanceService.removeById(id);
        
        return Result.success("删除成功");
    }

    /**
     * 测试连接
     */
    @PostMapping("/test")
    @PreAuthorize("hasAuthority('redis:instance:test')")
    public Result<Boolean> testConnection(@RequestBody RedisInstance instance) {
        boolean success = redisInstanceService.testConnection(instance);
        return Result.success(success ? "连接成功" : "连接失败", success);
    }

    /**
     * 获取实例信息
     */
    @GetMapping("/{id}/info")
    @PreAuthorize("hasAuthority('redis:instance:query')")
    public Result<Map<String, String>> getInfo(@PathVariable Long id,
                                                @RequestParam(required = false) String section) {
        Map<String, String> info = redisInstanceService.getInfo(id, section);
        return Result.success(info);
    }
}

