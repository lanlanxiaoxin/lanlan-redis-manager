package com.lanlan.redis.common.config;

import com.alibaba.druid.spring.boot.autoconfigure.DruidDataSourceBuilder;
import com.lanlan.redis.common.constant.SystemConstants;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

/**
 * 动态数据源配置
 *
 * @author lanlan
 */
@Configuration
public class DynamicDataSourceConfig {

    /**
     * MySQL数据源
     */
    @Bean
    @ConfigurationProperties("spring.datasource.druid.mysql")
    public DataSource mysqlDataSource() {
        return DruidDataSourceBuilder.create().build();
    }

    /**
     * Oracle数据源
     */
//    @Bean
//    @ConfigurationProperties("spring.datasource.druid.oracle")
//    public DataSource oracleDataSource() {
//        return DruidDataSourceBuilder.create().build();
//    }

    /**
     * 人大金仓数据源
     */
//    @Bean
//    @ConfigurationProperties("spring.datasource.druid.kingbase")
//    public DataSource kingbaseDataSource() {
//        return DruidDataSourceBuilder.create().build();
//    }

    /**
     * 动态数据源
     */
    @Bean
    @Primary
    public DataSource dynamicDataSource() {
        DynamicDataSource dynamicDataSource = new DynamicDataSource();
        
        Map<Object, Object> dataSourceMap = new HashMap<>();
        dataSourceMap.put(SystemConstants.DataSourceType.MYSQL, mysqlDataSource());
//        dataSourceMap.put(SystemConstants.DataSourceType.ORACLE, oracleDataSource());
//        dataSourceMap.put(SystemConstants.DataSourceType.KINGBASE, kingbaseDataSource());
        
        // 设置数据源映射
        dynamicDataSource.setTargetDataSources(dataSourceMap);
        
        // 设置默认数据源
        dynamicDataSource.setDefaultTargetDataSource(mysqlDataSource());
        
        return dynamicDataSource;
    }
}

