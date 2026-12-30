package com.vast.user;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Copyright (C), 2020-2026, c-vast工作室
 *
 * @FileName: UserApplication
 * @Author: hechenghao1998@foxmail.com
 * @Date: 2026/9/26 16:42
 * @Description: 用户服务启动类
 * @since 1.0.0
 */
@SpringBootApplication
@ComponentScan(value = "com.vast")
@MapperScan("com.vast.user.mapper")
@EnableFeignClients(basePackages = "com.vast.user.feign")
@EnableAsync
@EnableTransactionManagement
public class UserApplication {
    public static void main(String[] args) {
        SpringApplication.run(UserApplication.class, args);
    }
}
