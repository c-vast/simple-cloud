package com.vast.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * Copyright (C), 2020-2026, c-vast工作室
 *
 * @FileName: GatewayApplication
 * @Author: hechenghao1998@foxmail.com
 * @Date: 2026/4/10 17:18
 * @Description:
 * @since 1.0.0
 */
@ComponentScan(value = "com.vast")
@SpringBootApplication
public class GatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
