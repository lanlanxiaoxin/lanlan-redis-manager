package com.lanlan.redis.common.config;

import com.lanlan.redis.common.constant.SystemConstants;

/**
 * 数据源上下文持有者
 *
 * @author lanlan
 */
public class DataSourceContextHolder {

    private static final ThreadLocal<String> CONTEXT_HOLDER = new ThreadLocal<>();

    /**
     * 设置数据源类型
     */
    public static void setDataSource(String dataSourceType) {
        CONTEXT_HOLDER.set(dataSourceType);
    }

    /**
     * 获取数据源类型
     */
    public static String getDataSource() {
        String dataSource = CONTEXT_HOLDER.get();
        return dataSource != null ? dataSource : SystemConstants.DataSourceType.MYSQL;
    }

    /**
     * 清除数据源类型
     */
    public static void clearDataSource() {
        CONTEXT_HOLDER.remove();
    }
}

