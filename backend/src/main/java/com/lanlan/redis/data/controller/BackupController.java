package com.lanlan.redis.data.controller;

import com.lanlan.redis.common.response.Result;
import com.lanlan.redis.data.service.BackupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 数据备份控制器
 *
 * @author lanlan
 */
@RestController
@RequestMapping("/redis/backup")
public class BackupController {
    
    @Autowired
    private BackupService backupService;
    
    /**
     * 导出指定Key
     */
    @PostMapping("/export/keys")
    @PreAuthorize("hasAuthority('redis:data:export')")
    public void exportKeys(@RequestParam Long instanceId,
                           @RequestBody List<String> keys,
                           @RequestParam(defaultValue = "json") String format,
                           HttpServletResponse response) throws IOException {
        
        // 设置响应头
        String filename = "redis_keys_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".json";
        response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"");
        
        // 导出数据
        try (OutputStream outputStream = response.getOutputStream()) {
            backupService.exportKeys(instanceId, keys, format, outputStream);
        }
    }
    
    /**
     * 导出所有数据
     */
    @GetMapping("/export/all")
    @PreAuthorize("hasAuthority('redis:data:export')")
    public void exportAll(@RequestParam Long instanceId,
                          @RequestParam(defaultValue = "json") String format,
                          HttpServletResponse response) throws IOException {
        
        // 设置响应头
        String filename = "redis_all_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".json";
        response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"");
        
        // 导出数据
        try (OutputStream outputStream = response.getOutputStream()) {
            backupService.exportAll(instanceId, format, outputStream);
        }
    }
    
    /**
     * 导入数据
     */
    @PostMapping("/import")
    @PreAuthorize("hasAuthority('redis:data:import')")
    public Result<String> importData(@RequestParam Long instanceId,
                                      @RequestParam(defaultValue = "json") String format,
                                      @RequestParam(defaultValue = "false") Boolean overwrite,
                                      @RequestParam("file") MultipartFile file) throws IOException {
        
        backupService.importData(instanceId, format, file.getInputStream(), overwrite);
        return Result.success("导入成功");
    }
    
    /**
     * 触发RDB备份
     */
    @PostMapping("/rdb/trigger")
    @PreAuthorize("hasAuthority('redis:data:backup')")
    public Result<String> triggerRDBBackup(@RequestParam Long instanceId) {
        backupService.triggerRDBBackup(instanceId);
        return Result.success("备份已触发");
    }
    
    /**
     * 获取最后备份时间
     */
    @GetMapping("/rdb/lastsave")
    @PreAuthorize("hasAuthority('redis:data:query')")
    public Result<String> getLastSaveTime(@RequestParam Long instanceId) {
        String time = backupService.getLastSaveTime(instanceId);
        return Result.success(time);
    }
}

