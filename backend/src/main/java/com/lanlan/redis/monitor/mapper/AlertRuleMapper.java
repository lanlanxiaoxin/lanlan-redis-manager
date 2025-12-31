package com.lanlan.redis.monitor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lanlan.redis.monitor.entity.AlertRule;
import org.apache.ibatis.annotations.Mapper;

/**
 * 告警规则Mapper
 *
 * @author lanlan
 */
@Mapper
public interface AlertRuleMapper extends BaseMapper<AlertRule> {
}

