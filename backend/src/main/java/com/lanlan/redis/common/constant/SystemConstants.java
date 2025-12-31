package com.lanlan.redis.common.constant;

/**
 * 系统常量
 *
 * @author lanlan
 */
public interface SystemConstants {

    /**
     * 数据源类型
     */
    interface DataSourceType {
        String MYSQL = "mysql";
        String ORACLE = "oracle";
        String KINGBASE = "kingbase";
    }

    /**
     * 用户状态
     */
    interface UserStatus {
        Integer NORMAL = 0;
        Integer DISABLED = 1;
    }

    /**
     * 是否删除
     */
    interface DeleteFlag {
        Integer NOT_DELETED = 0;
        Integer DELETED = 1;
    }

    /**
     * 超级管理员ID
     */
    Long SUPER_ADMIN_ID = 1L;

    /**
     * 超级管理员角色编码
     */
    String SUPER_ADMIN_ROLE = "ROLE_SUPER_ADMIN";
}

