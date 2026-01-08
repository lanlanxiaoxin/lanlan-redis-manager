package com.lanlan.redis;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Redis云管理平台启动类
 *
 * @author lanlan
 */
@SpringBootApplication
//@SpringBootApplication(exclude = {
//    org.redisson.spring.starter.RedissonAutoConfiguration.class,
//    org.redisson.spring.starter.RedissonAutoConfigurationV2.class
//})
@MapperScan("com.lanlan.redis.**.mapper")
@EnableScheduling
@EnableAsync
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
        System.out.println("=================================");
        System.out.println("Redis管理平台启动成功！");
        System.out.println("=================================");
    }
}

