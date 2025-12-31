package com.lanlan.redis.common.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lanlan.redis.common.entity.OperationLogEntity;
import com.lanlan.redis.common.response.PageResult;
import com.lanlan.redis.common.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 操作日志控制器
 *
 * @author lanlan
 */
@RestController
@RequestMapping("/system/log")
public class OperationLogController {

    @Autowired
    private OperationLogService operationLogService;

    /**
     * 分页查询操作日志
     */
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('system:log:query')")
    public PageResult<OperationLogEntity> page(@RequestParam(defaultValue = "1") Long current,
                                                 @RequestParam(defaultValue = "10") Long size,
                                                 @RequestParam(required = false) String username,
                                                 @RequestParam(required = false) String operation) {
        Page<OperationLogEntity> page = new Page<>(current, size);
        
        LambdaQueryWrapper<OperationLogEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(username), OperationLogEntity::getUsername, username);
        wrapper.like(StringUtils.hasText(operation), OperationLogEntity::getOperation, operation);
        wrapper.orderByDesc(OperationLogEntity::getCreateTime);
        
        Page<OperationLogEntity> result = operationLogService.page(page, wrapper);
        return PageResult.of(result.getCurrent(), result.getSize(), result.getTotal(), result.getRecords());
    }
}

