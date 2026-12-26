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
| Spring Cloud Alibaba | Nacos / Sentinel 集成 |
| Nacos | 注册中心 / 配置中心 |
| Spring Cloud Gateway | API 网关 |
| OpenFeign | 服务间调用 |
| MyBatis-Plus | ORM 框架 |
| Druid | 数据库连接池与 SQL 监控 |
| MySQL | 关系型数据库 |
| Redis | 缓存 |
| JWT | Token 认证 |
| Sentinel | 限流与熔断降级 |
| Knife4j | OpenAPI3 接口文档与网关聚合 |
| EasyExcel | Excel 导入导出 |
| Hutool | 通用工具库 |

> 具体版本以项目实际 `pom.xml` 为准。

## 项目结构

采用 Maven 多模块结构，根工程 `com.vast:simple-cloud`（`packaging=pom`）统一管理与聚合所有模块：

```text
simple-cloud/
├── pom.xml                                    # 根 POM，依赖版本管理与模块聚合
├── README.md                                  # 项目说明
├── sql/                                       # 数据库初始化脚本
│   ├── sys_sql.sql                            # simple_sys：菜单、角色、部门、字典、操作日志等
│   └── user_sql.sql                           # simple_user：用户相关表与初始化数据
├── simple-common/                             # 公共能力聚合模块（packaging=pom）
│   ├── pom.xml
│   ├── simple-common-base/                    # 基础模型：BaseDO、BaseLogicDO、BaseDTO、BaseVO
│   ├── simple-common-util/                    # 常量与工具类：AesUtils、PasswordUtils、IdUtils 等
│   ├── simple-common-validator/               # 校验分组注解：InsertValid、UpdateValid
│   ├── simple-common-web/                     # Web 通用能力：统一响应 Result、全局异常处理、
│   │                                          #   操作日志/权限/脱敏切面、国际化、上下文、拦截器等
│   ├── simple-common-mybatisplus/             # MyBatis-Plus 配置与字段自动填充处理器
│   ├── simple-common-redis/                   # Redis 配置与 RedisOperator 封装
│   ├── simple-common-jwt/                     # JwtComponent（Token 签发与解析）
│   └── simple-common-sentinel/                # Sentinel 限流降级异常处理
├── simple-gateway/                            # API 网关（8080）
├── simple-auth/                               # 认证服务（8081）
├── simple-system/                             # 系统服务（8091）
├── simple-user/                               # 用户服务（8101）
└── simple-service/                            # 业务服务占位模块，供后续扩展
```

### 服务模块说明

| 模块 | 端口 | 职责 |
|---|---|---|
| `simple-gateway` | 8080 | 统一入口：路由转发、JWT 鉴权、权限过滤、国际化、跨域、统一异常处理、Knife4j 网关聚合 |
| `simple-auth` | 8081 | 认证服务：登录、刷新 Token，通过 OpenFeign 调用 `simple-user` 校验用户 |
| `simple-system` | 8091 | 系统服务：菜单、角色、部门、字典、操作日志与权限数据查询 |
| `simple-user` | 8101 | 用户服务：用户管理、密码管理、Excel 导入导出 |
| `simple-service` | - | 预留的业务模块，当前仅包含 `pom.xml` |

网关当前路由（均配置 `StripPrefix=2`）：`/api/users/**` → `simple-user`、`/api/auths/**` → `simple-auth`、`/api/systems/**` → `simple-system`。

### 业务服务内部包结构

`simple-auth`、`simple-system`、`simple-user` 遵循一致的分层约定（以 `simple-user` 为例）：

```text
simple-user/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/vast/user/
    │   │   ├── UserApplication.java           # 启动类
    │   │   ├── config/                        # 配置类（如 OpenApiConfiguration）
    │   │   ├── controller/                    # REST 控制器
    │   │   ├── service/                       # 业务接口
    │   │   │   └── impl/                      # 业务实现类
    │   │   ├── mapper/                        # MyBatis-Plus Mapper 接口
    │   │   ├── entity/                        # 数据库实体（DO）
    │   │   ├── dto/                           # 跨服务传输对象（DTO）
    │   │   ├── vo/                            # 请求 / 响应视图对象（VO）
    │   │   ├── feign/                         # OpenFeign 客户端（含 fallback 降级工厂）
    │   │   ├── converter/ / listener/ / audit/  # 转换器、Excel 监听器、审计日志存储等扩展能力
    │   │   └── ...
    │   └── resources/
    │       ├── application.yml                # 端口、Nacos、数据源、Redis、Knife4j 等配置
    │       └── mapper/                        # 自定义 Mapper XML 目录（classpath:mapper/**/*.xml）
    └── test/java/...                          # 单元测试
```

`simple-gateway` 基于 WebFlux，包结构侧重网关能力：`filter/`（鉴权、权限、国际化、内部调用头处理）、`config/`（跨域、Jackson）、`handler/`（统一异常）、`client/` 与 `cache/`（权限数据获取与缓存）、`result/`（响应封装）。
