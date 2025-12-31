package com.lanlan.redis.data.service;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;

/**
 * 数据备份服务接口
 *
 * @author lanlan
 */
public interface BackupService {
    
    /**
     * 导出指定Key的数据
     */
    void exportKeys(Long instanceId, List<String> keys, String format, OutputStream outputStream);
    
    /**
     * 导出所有数据
     */
    void exportAll(Long instanceId, String format, OutputStream outputStream);
    
    /**
     * 导入数据
     */
    void importData(Long instanceId, String format, InputStream inputStream, Boolean overwrite);
    
    /**
     * 触发RDB备份
     */
    void triggerRDBBackup(Long instanceId);
    
    /**
     * 获取最后备份时间
     */
    String getLastSaveTime(Long instanceId);
}

