# Simple Cloud

基于 Spring Cloud Alibaba 的微服务脚手架，提供网关、认证、系统服务等基础能力，帮助快速搭建可运行的微服务项目。

## 项目简介

Simple Cloud 是一个轻量级微服务脚手架，采用 Maven 多模块结构，整合了 Spring Boot、Spring Cloud、Spring Cloud Alibaba、Nacos、Spring Cloud Gateway、OpenFeign、MyBatis-Plus 等常用技术。

项目主要目标：

- 提供统一的微服务工程结构
- 封装常用公共能力，减少重复开发
- 提供网关统一入口
- 支持服务注册发现与配置管理
- 方便后续扩展业务模块

## 技术栈

| 技术 | 说明 |
|---|---|
| JDK | 8 |
| Spring Boot | 基础框架 |
| Spring Cloud | 微服务治理 |
| Spring Cloud Alibaba | Nacos 集成 |
| Nacos | 注册中心 / 配置中心 |
| Spring Cloud Gateway | API 网关 |
| OpenFeign | 服务间调用 |
| MyBatis-Plus | ORM 框架 |
| MySQL | 关系型数据库 |
| Redis | 缓存 |
| JWT | Token 认证 |

> 具体版本以项目实际 `pom.xml` 为准。

## 项目结构（示例）

```text
simple-cloud/
├── common/                          # 公共能力层，包含基础配置、工具类、公共异常等
│   ├── config/                      # 配置类
│   ├── exception/                   # 公共异常
│   ├── utils/                       # 工具类
│   └── model/                       # 模型类
├── service/                         # 业务逻辑层，包含服务接口、实现类等
│   ├── api/                         # 服务接口
│   └── impl/                        # 服务实现类
├── mapper/                          # 数据访问层，包含 Mapper 接口
│   └── *Mapper.java
├── controller/                      # 控制器层，包含控制器类
│   └── *Controller.java
├── resources/                       # 资源文件
│   ├── application.yml              # 配置文件
│   ├── bootstrap.yml                # 启动配置文件
│   └── schema.sql                   # 数据库脚本
├── pom.xml                          # 项目配置文件
└── README.md                        # 项目说明文件
``` 
