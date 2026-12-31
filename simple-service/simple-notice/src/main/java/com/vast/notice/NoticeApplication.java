package com.vast.notice;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 通知公告服务启动类。
 */
@SpringBootApplication
@ComponentScan(value = "com.vast")
@MapperScan("com.vast.notice.mapper")
@EnableFeignClients(basePackages = "com.vast.notice.feign")
@EnableScheduling
@EnableTransactionManagement
public class NoticeApplication {

    public static void main(String[] args) {
        SpringApplication.run(NoticeApplication.class, args);
    }
}
