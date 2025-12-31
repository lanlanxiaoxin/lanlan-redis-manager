package com.lanlan.redis.common.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lanlan.redis.common.entity.OperationLogEntity;
import com.lanlan.redis.common.mapper.OperationLogMapper;
import com.lanlan.redis.common.service.OperationLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 操作日志服务实现
 *
 * @author lanlan
 */
@Slf4j
@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLogEntity> 
        implements OperationLogService {

    @Override
    @Async
    public void saveLog(OperationLogEntity logEntity) {
        try {
            this.save(logEntity);
        } catch (Exception e) {
            log.error("保存操作日志失败", e);
        }
    }
}

