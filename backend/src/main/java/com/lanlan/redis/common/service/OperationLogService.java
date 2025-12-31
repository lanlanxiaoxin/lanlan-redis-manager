package com.lanlan.redis.common.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lanlan.redis.common.entity.OperationLogEntity;

/**
 * 操作日志服务接口
 *
 * @author lanlan
 */
public interface OperationLogService extends IService<OperationLogEntity> {

    /**
     * 保存操作日志
     */
    void saveLog(OperationLogEntity log);
}

