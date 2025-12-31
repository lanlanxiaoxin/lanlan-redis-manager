package com.lanlan.redis.monitor.controller;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lanlan.redis.common.response.PageResult;
import com.lanlan.redis.common.response.Result;
import com.lanlan.redis.monitor.entity.AlertRecord;
import com.lanlan.redis.monitor.entity.AlertRule;
import com.lanlan.redis.monitor.service.AlertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 告警控制器
 *
 * @author lanlan
 */
@RestController
@RequestMapping("/redis/alert")
public class AlertController {
    
    @Autowired
    private AlertService alertService;
    
    /**
     * 获取告警规则列表
     */
    @GetMapping("/rule/list")
    @PreAuthorize("hasAuthority('redis:alert:query')")
    public Result<PageResult<AlertRule>> getRuleList(@RequestParam(defaultValue = "1") Integer page,
                                                       @RequestParam(defaultValue = "10") Integer size,
                                                       @RequestParam(required = false) Long instanceId,
                                                       @RequestParam(required = false) Boolean enabled) {
        LambdaQueryWrapper<AlertRule> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AlertRule::getDeleted, false);
        
        if (instanceId != null) {
            queryWrapper.eq(AlertRule::getInstanceId, instanceId);
        }
        if (enabled != null) {
            queryWrapper.eq(AlertRule::getEnabled, enabled);
        }
        
        queryWrapper.orderByDesc(AlertRule::getCreateTime);
        
        IPage<AlertRule> pageData = alertService.page(new Page<>(page, size), queryWrapper);
        return Result.success(PageResult.of(pageData));
    }
    
    /**
     * 获取告警规则详情
     */
    @GetMapping("/rule/{id}")
    @PreAuthorize("hasAuthority('redis:alert:query')")
    public Result<AlertRule> getRule(@PathVariable Long id) {
        AlertRule rule = alertService.getById(id);
        return Result.success(rule);
    }
    
    /**
     * 创建告警规则
     */
    @PostMapping("/rule")
    @PreAuthorize("hasAuthority('redis:alert:add')")
    public Result<String> createRule(@RequestBody AlertRule rule) {
        alertService.save(rule);
        return Result.success("创建成功");
    }
    
    /**
     * 更新告警规则
     */
    @PutMapping("/rule")
    @PreAuthorize("hasAuthority('redis:alert:edit')")
    public Result<String> updateRule(@RequestBody AlertRule rule) {
        alertService.updateById(rule);
        return Result.success("更新成功");
    }
    
    /**
     * 删除告警规则
     */
    @DeleteMapping("/rule/{id}")
    @PreAuthorize("hasAuthority('redis:alert:delete')")
    public Result<String> deleteRule(@PathVariable Long id) {
        AlertRule rule = alertService.getById(id);
        if (rule != null) {
            rule.setDeleted(true);
            alertService.updateById(rule);
        }
        return Result.success("删除成功");
    }
    
    /**
     * 启用/禁用规则
     */
    @PutMapping("/rule/{id}/toggle")
    @PreAuthorize("hasAuthority('redis:alert:edit')")
    public Result<String> toggleRule(@PathVariable Long id, @RequestParam Boolean enabled) {
        AlertRule rule = alertService.getById(id);
        if (rule != null) {
            rule.setEnabled(enabled);
            alertService.updateById(rule);
        }
        return Result.success(enabled ? "已启用" : "已禁用");
    }
    
    /**
     * 获取告警记录
     */
    @GetMapping("/record/list")
    @PreAuthorize("hasAuthority('redis:alert:query')")
    public Result<List<AlertRecord>> getRecords(@RequestParam(required = false) Long instanceId,
                                                  @RequestParam(required = false) String status,
                                                  @RequestParam(defaultValue = "100") Integer limit) {
        List<AlertRecord> records = alertService.getAlertRecords(instanceId, status, limit);
        return Result.success(records);
    }
    
    /**
     * 解决告警
     */
    @PutMapping("/record/{id}/resolve")
    @PreAuthorize("hasAuthority('redis:alert:edit')")
    public Result<String> resolveAlert(@PathVariable Long id) {
        alertService.resolveAlert(id);
        return Result.success("已解决");
    }
    
    /**
     * 手动触发规则检查
     */
    @PostMapping("/check")
    @PreAuthorize("hasAuthority('redis:alert:edit')")
    public Result<String> checkRules(@RequestParam(required = false) Long instanceId) {
        if (instanceId != null) {
            alertService.checkInstanceRules(instanceId);
        } else {
            alertService.checkAllRules();
        }
        return Result.success("检查完成");
    }
}

