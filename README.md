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
| Elasticsearch | 系统操作审计日志全文检索（7.17.15） |
| MinIO | 文件对象存储（服务端 RELEASE.2025-04-22T22-12-26Z，Java SDK 8.5.13） |
| Logback | 应用日志输出与滚动归档 |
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
│   ├── user_sql.sql                           # simple_user：用户相关表与初始化数据
│   ├── notice_sql.sql                         # simple_notice：通知公告表 + simple_sys 菜单权限
│   └── file_sql.sql                           # simple_file：文件元数据与断点续传会话表 + simple_sys 菜单权限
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
└── simple-service/                            # 业务服务聚合模块（packaging=pom）
    ├── pom.xml
    ├── simple-notice/                         # 通知公告服务（8092）
    └── simple-file/                           # 文件服务（8093，MinIO 上传下载与断点续传）
```

### 服务模块说明

| 模块 | 端口 | 职责 |
|---|---|---|
| `simple-gateway` | 8080 | 统一入口：路由转发、JWT 鉴权、权限过滤、国际化、跨域、统一异常处理、Knife4j 网关聚合 |
| `simple-auth` | 8081 | 认证服务：登录、刷新 Token，通过 OpenFeign 调用 `simple-user` 校验用户 |
| `simple-system` | 8091 | 系统服务：菜单、角色、部门、字典、操作日志与权限数据查询 |
| `simple-user` | 8101 | 用户服务：用户管理、密码管理、Excel 导入导出 |
| `simple-service` | - | 业务服务聚合模块，当前包含 `simple-notice`、`simple-file` 子模块 |
| `simple-notice` | 8092 | 通知公告服务：公告管理、即时推送、订阅偏好与失败重试（位于 `simple-service/simple-notice`） |
| `simple-file` | 8093 | 文件服务：基于 MinIO 的文件上传、Range 下载与断点续传 |

网关当前路由（均配置 `StripPrefix=2`）：`/api/users/**` → `simple-user`、`/api/auths/**` → `simple-auth`、`/api/systems/**` → `simple-system`、`/api/notices/**` → `simple-notice`、`/api/files/**` → `simple-file`。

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

## 系统日志全文检索（Elasticsearch）

### 版本对应关系

| 组件 | 版本 | 说明 |
|---|---|---|
| Elasticsearch 服务端 | **7.17.15** | 与 Spring Boot 2.7.18 托管版本一致，兼容 7.17.x 系列 |
| `spring-boot-starter-data-elasticsearch` | 2.7.18 | 由 Spring Boot BOM 管理 |
| `spring-data-elasticsearch` | 4.4.18 | Spring Data BOM 2021.2.18 |
| `elasticsearch-rest-high-level-client` | 7.17.15 | Java High Level REST Client |
| IK 分词插件（可选） | `elasticsearch-analysis-ik-7.17.15` | 中文分词，版本需与 ES 服务端完全一致 |

> Spring Boot 2.7 / Spring Data Elasticsearch 4.4 使用 High Level REST Client，不支持 Elasticsearch 8.x；如要升级到 ES 8.x，需升级至 Spring Boot 3.x / Spring Data Elasticsearch 5.x。

### 工作方式

- MySQL `simple_sys.t_sys_operation_log` 仍为审计日志主存储；新增、内部上报日志落库后异步/同步写入 ES 索引 `simple_sys_operation_log`（ES 异常仅告警，不影响落库）。
- 定时清理过期日志时同步删除 ES 中对应时间之前的文档。
- 启动时自动创建索引与字段映射；ES 未就绪不阻断启动，可通过同步接口重试。
- 全文检索覆盖 `operator`、`module`、`action`、`uri`、`params`、`error`、`ip`、`method`，支持高亮片段、结构化条件组合筛选与分页。
- `uri`/`operator` 同时写入 `keyword` 子字段，保证 `uri=/user/add`、`keyword=/user/add` 等带斜杠路径按原值匹配；高亮片段只做必要的 HTML 转义并保留 `/`（不会显示成 `&#x2F;`）。

### 配置（`simple-system/src/main/resources/application.yml`）

```yaml
spring:
  elasticsearch:
    rest:
      uris: http://127.0.0.1:9200
      # username: elastic
      # password: elastic

audit:
  log:
    retention-days: 90
    elasticsearch:
      enabled: true
      index: simple_sys_operation_log
      shards: 1
      replicas: 0
      analyzer: standard   # 安装 IK 插件后改为 ik_max_word
      sync-historical-days: 90
      sync-batch-size: 500
```

### 接口

- `GET /api/systems/sysOperationLog/search?keyword=删除用户&page=1&size=10&module=用户管理&success=false&startTime=2026-01-01 00:00:00&sortBy=time`
  - `sortBy=time`（默认，按操作时间倒序）或 `sortBy=score`（按相关度倒序）
  - 返回 MyBatis-Plus `Page`，每条记录额外包含 `highlights` 与 `score`
- `POST /api/systems/sysOperationLog/sync?days=90`：从 MySQL 批量同步近 N 天历史日志到 ES（返回同步条数）

### 启用中文分词

默认 `analyzer: standard` 无需额外插件即可运行。如需按中文词语检索，安装与服务端同版本的 IK 插件后重启 ES 与 `simple-system`：

```bash
bin/elasticsearch-plugin install https://github.com/medcl/elasticsearch-analysis-ik/releases/download/v7.17.15/elasticsearch-analysis-ik-7.17.15.zip
```

并将 `audit.log.elasticsearch.analyzer` 改为 `ik_max_word`，然后调用 `/sysOperationLog/sync` 重建历史索引。

## 应用日志（Logback）

统一日志配置放在 `simple-common/simple-common-util/src/main/resources/logback-spring.xml`，随公共模块打入 classpath，由 Spring Boot 自动加载，各业务服务（`simple-gateway`、`simple-auth`、`simple-system`、`simple-notice`、`simple-user`、`simple-file`）无需各自重复配置。根 `pom.xml` 显式引入 `spring-boot-starter-logging`，版本由 Spring Boot BOM 管理。

### 日志文件

日志落盘目录为 `${logging.file.path}/${spring.application.name}`，默认 `logs/<服务名>/`，例如 `simple-auth/logs/simple-auth/`：

| 文件 | 内容 | 滚动策略 |
|---|---|---|
| `<服务名>.log` | INFO 及以上全部日志 | 按天 + 单文件 100MB 滚动，gzip 压缩，保留 30 天，总上限 3GB |
| `<服务名>-error.log` | 仅 ERROR 日志 | 按天 + 单文件 100MB 滚动，gzip 压缩，保留 30 天，总上限 1GB |

同时输出到控制台，日志格式包含时间、线程、级别、`traceId`/`spanId`（Spring Cloud Sleuth）、logger 名与消息。`dev` 环境下 `com.vast` 包为 `DEBUG`，其余环境为 `INFO`；文件写入使用异步 Appender 减少 IO 阻塞。`logs/` 已加入 `.gitignore`。

### 自定义

在各服务 `application.yml` 中调整 `logging.file.path` 即可修改日志根目录（支持绝对路径），也可以通过启动参数覆盖，例如：

```bash
java -jar simple-auth.jar --logging.file.path=/var/log/simple-cloud
```

如需针对单个服务定制级别或 Appender，可在该服务 `src/main/resources` 下新增 `logback-spring.xml`，会优先于公共模块中的同名配置被加载。

## 通知公告服务（simple-notice）

独立的通知公告微服务（端口 8092，代码位于 `simple-service/simple-notice` 的 `com.vast.notice` 包下），使用独立数据库 `simple_notice`。初始化脚本为 `sql/notice_sql.sql`（创建 `simple_notice` 库及公告表、送达表、订阅偏好表、推送日志表，并在 `simple_sys` 中写入菜单权限 3301-3307）。服务通过 Feign 调用 `simple-user` 获取启用用户联系人、调用 `simple-system` 解析角色关联用户及上报审计日志。

### 核心能力

- **公告生命周期**：草稿创建/编辑/删除、发布、定时发布（生效开始时间在未来自动进入 `SCHEDULED`）、撤回、过期（`EXPIRED`）。已发布公告不允许再编辑。
- **分类与优先级**：分类 `SYSTEM` / `BUSINESS` / `MAINTENANCE` / `SECURITY` / `ACTIVITY`；优先级 `1紧急 2重要 3普通 4低`，支持置顶。
- **发布范围**：`ALL` 全员、`USER` 指定用户、`ROLE` 指定角色分组、`DEPT` 指定部门分组；发布时通过 `simple-user` 的 `/user/listNoticeUsers` 与 `simple-system` 的 `/sysRole/listUserIdsByRoleIds` 内部接口解析启用用户并生成送达记录快照。
- **推送渠道**：`IN_APP` 站内消息、`EMAIL` 邮件、`SMS` 短信，渠道发送器实现 `NoticeChannelSender` 即可扩展；默认仅启用站内消息，邮件/短信需显式开启并配置。
- **即时推送**：发布后通过 Redis Pub/Sub (`simple:notice:realtime`) 跨实例广播，前端订阅 SSE 流 `GET /api/notices/notice/my/stream` 即可第一时间收到 `PUSH` / `REVOKE` 事件；Redis 不可用时自动降级为本机广播，并提供未读数轮询接口兜底。
- **订阅偏好**：按分类（含 `*` 全局默认）配置 `enabled`、`inApp`、`email`、`sms`；解析优先级为「用户+分类 > 用户+全局 > 系统默认（仅站内）」，推送前按偏好过滤渠道。
- **已读/未读跟踪**：`t_notice_receipt` 按 `(announcement_id, user_id)` 唯一记录送达、已读时间与各渠道推送明细；未读数仅统计当前有效公告。
- **有效期与历史检索**：管理端支持标题/正文关键词、分类、优先级、状态、范围、发布时间组合筛选；用户端默认仅查询有效期内公告，`history=true` 可检索已过期历史公告。
- **容错与重试**：每个渠道的每次尝试写入 `t_notice_push_log`；失败记录按指数退避（`base * 2^(attempt-1)`，上限 `max-interval-seconds`）由定时任务重试，最多 `max-attempts` 次后置为 `EXHAUSTED`；仅重试失败渠道，支持管理端手动触发重试。

### 主要接口（经网关 `/api/notices/notice/**` 访问）

| 接口 | 说明 | 权限 |
|---|---|---|
| `POST /notice/create`、`/update`、`/remove` | 公告草稿新增、编辑、删除 | `notice:announcement:save/update/remove` |
| `POST /notice/publish?id=`、`/revoke?id=` | 发布（或定时发布）、撤回 | `notice:announcement:publish/revoke` |
| `GET /notice/list?keyword=&category=&status=&page=&size=` | 历史公告分页检索 | `notice:announcement:list` |
| `GET /notice/getById?id=`、`/stats?id=` | 公告详情、送达/已读/推送统计 | `notice:announcement:list` |
| `POST /notice/retryPush?announcementId=&receiptId=` | 手动重试失败推送 | `notice:announcement:retry` |
| `GET /notice/my/list?readStatus=&history=&keyword=` | 我的公告分页查询 | 登录后可用 |
| `GET /notice/my/unreadCount`、`POST /notice/my/read`、`/readAll` | 未读数与已读标记 | 登录后可用 |
| `GET /notice/my/stream` | SSE 即时推送长连接 | 登录后可用 |
| `GET /notice/my/subscriptions`、`POST /notice/my/subscriptions` | 查询/批量保存订阅偏好 | 登录后可用 |

### 邮件与短信配置

邮件推送默认关闭；开启时在 `simple-service/simple-notice/src/main/resources/application.yml` 配置：

```yaml
spring:
  mail:
    host: smtp.example.com
    port: 465
    username: your-account
    password: your-password
    properties:
      mail:
        smtp:
          ssl:
            enable: true
notice:
  push:
    email:
      enabled: true
      from: your-account@example.com
    sms:
      enabled: true
```

短信推送需提供自定义 `com.vast.notice.push.NoticeSmsGateway` Bean（默认实现仅打印日志），并将 `notice.push.sms.enabled` 设为 `true`。

### 注册成功通知

`simple-user` 的添加用户（`/user/add`、`/user/save`）与注册（`/user/register`）在事务提交后发布用户创建事件，通过 Feign 异步调用 `simple-notice` 的 `POST /notice/sendRegistrationMessage`（仅允许携带 `X-Internal-Call` 的内部调用）推送注册成功消息：

- 按「邮件优先、短信兜底」选择已启用且用户具备联系方式的渠道；邮件发送失败时自动回退短信。
- 消息内容按请求语言国际化，不受公告订阅偏好过滤；渠道未启用或发送失败仅记录日志，不影响用户创建结果。
- 开关配置为 `notice.registration.enabled`（默认 `true`），关闭后不发送注册通知；渠道启停与凭据复用上述 `notice.push.email.*` / `notice.push.sms.*` 与 `spring.mail.*` 配置。

## 文件服务（simple-file）

位于 `simple-service/simple-file`（端口 8093，包名 `com.vast.file`），使用独立数据库 `simple_file`。初始化脚本为 `sql/file_sql.sql`（创建 `simple_file` 库及文件元数据表、断点续传会话表、已上传分片表，并在 `simple_sys` 中写入菜单权限 3401-3404）。

### MinIO 版本

| 组件 | 版本 | 说明 |
|---|---|---|
| MinIO Server | **RELEASE.2025-04-22T22-12-26Z** | 推荐固定镜像标签，含 Web 控制台（9001）与 S3 API（9000） |
| `io.minio:minio` Java SDK | **8.5.13** | MinIO 官方最后一个 Java 8 兼容稳定版，由根 `pom.xml` 的 `minio.version` 统一管理 |
| JDK | 8 | 与 SDK 8.5.13 最低要求一致 |

> MinIO Java SDK 8.5.13 未暴露 S3 Multipart Upload 的 `initiateMultipartUpload` / `uploadPart` 接口，因此断点续传采用「分片上传为独立临时对象 + `composeObject` 服务端合并」方案（底层为 S3 multipart copy）。`composeObject` 要求除最后一片外每片至少 5MB，故 `minio.part-size` 默认 10MB 且校验不得小于 5MB，最多 10000 片。

启动 MinIO（本地开发）：

```bash
docker run -d --name minio \
  -p 9000:9000 -p 9001:9001 \
  -v ./minio/data:/data \
  -e MINIO_ROOT_USER=minioadmin \
  -e MINIO_ROOT_PASSWORD=minioadmin \
  minio/minio:RELEASE.2025-04-22T22-12-26Z \
  server /data --console-address ":9001"
```

配置位于 `simple-service/simple-file/src/main/resources/application.yml` 的 `minio.*` 节点：`endpoint`、`access-key`、`secret-key`、`bucket`（默认 `simple-file`，启动时自动创建）、`part-size`（默认 10MB）、`max-file-size`（默认 10GB）、`session-expire-hours`（默认 24 小时）、`cleanup-cron`。修改 `part-size` 时同步调大 `spring.servlet.multipart.max-file-size`。

### 断点续传流程

1. `POST /api/files/file/upload/init`：传入 `fileName`、`fileSize`、`contentType`，创建上传会话并返回 `uploadId`、`fileId`、`partSize`、`partCount` 与 `uploadedParts`；同一用户对同名同大小文件重新初始化时自动复用未过期会话。
2. `POST /api/files/file/upload/part?uploadId=&partNumber=`：逐片上传（`partNumber` 从 1 开始，最后一片可为任意正大小），返回分片 ETag；重复上传同一分片幂等覆盖。客户端必须严格按 `start = (partNumber - 1) * partSize`、`end = min(start + partSize, fileSize)` 切片后作为 `file` 提交，不可把剩余整个文件作为单个分片发送（服务端会校验分片字节数等于 `calcPartSize`，且请求受 `spring.servlet.multipart.max-file-size` 限制，超限返回 413）。
3. 中断后调用 `GET /api/files/file/upload/status?uploadId=` 获取已上传分片序号，客户端仅补传缺失分片（服务端会校验 MinIO 中临时分片对象是否真实存在）。
4. `POST /api/files/file/upload/complete?uploadId=`：校验全部分片齐全后调用 MinIO `composeObject` 合并为最终对象、写入 `t_file_info` 并清理临时分片。
5. `POST /api/files/file/upload/abort?uploadId=`：取消上传并清理临时分片；定时任务按 `minio.cleanup-cron` 清理过期会话。

下载 `GET /api/files/file/download/{fileId}` 支持 HTTP `Range` 头（如 `bytes=1024-`、`bytes=-500`），返回 `206 Partial Content` 与 `Content-Range`；区间非法返回 `416 Range Not Satisfiable`。

### 主要接口（经网关 `/api/files/file/**` 访问）

| 接口 | 说明 | 权限 |
|---|---|---|
| `POST /upload` | 小文件单次直传（multipart `file`） | `file:file:upload` |
| `POST /upload/init` | 初始化/复用断点续传会话 | `file:file:upload` |
| `POST /upload/part` | 上传单个分片（multipart `file`） | `file:file:upload` |
| `GET /upload/status?uploadId=` | 查询续传进度与已上传分片 | `file:file:upload` |
| `POST /upload/complete?uploadId=` | 合并分片并完成上传 | `file:file:upload` |
| `POST /upload/abort?uploadId=` | 取消上传并清理临时分片 | `file:file:upload` |
| `GET /download/{fileId}` | 下载文件，支持 `Range` 断点下载 | `file:file:download` |
| `GET /presignUrl?fileId=` | 获取临时下载预签名 URL | `file:file:download` |
| `GET /info/{fileId}`、`GET /list?keyword=&page=&size=` | 文件元数据与分页列表 | `file:file:list` |
| `DELETE /delete?fileId=` | 删除 MinIO 对象与元数据 | `file:file:remove` |

除上述面向前端的接口外，`simple-file` 还提供 `/file/internal/upload`、`/file/internal/download/{fileId}`、`/file/internal/delete` 供服务间 OpenFeign 调用：仅放行携带 `X-Internal-Call` 的内部请求（网关 `StripInternalCallHeaderFilter` 会剥离外部请求伪造的该头），并跳过操作审计。`simple-user` 的头像功能即通过 `FileFeignClient` 调用这组接口实现。

## 用户头像

用户头像图片存储在 `simple-file`（MinIO），`simple_user.t_user` 仅保存 `avatar_file_id`（关联 `simple_file.t_file_info.id`）。`sql/user_sql.sql` 已包含该字段及已初始化数据库可重复执行的迁移语句；用户列表、详情及内部 DTO 会返回 `avatarFileId` 与 `avatarUrl`（`/api/users/user/avatar/{userId}?fileId={avatarFileId}`，其中 `fileId` 用于浏览器缓存刷新）。

上传流程：`simple-user` 校验图片 MIME（`png/jpeg/gif/webp/bmp`）与大小（默认 2MB，配置 `user.avatar.max-size`，同步调整 `spring.servlet.multipart.max-file-size`）→ 经 `FileFeignClient` 调用 `simple-file` 内部上传接口保存至 MinIO 并写入文件元数据 → 更新 `t_user.avatar_file_id` 与 Redis 用户缓存 → 清理旧头像文件（入库失败时清理新上传的孤儿文件）。普通用户信息修改不会覆盖已有头像。

头像读取经 `simple-user` 转发文件服务字节内容，因此已登录用户无需 `file:file:download` 权限即可展示头像。

### 头像接口（经网关 `/api/users/user/**` 访问）

| 接口 | 说明 | 权限 |
|---|---|---|
| `POST /avatar`（multipart `file`） | 上传当前登录用户头像，返回含 `avatarFileId`/`avatarUrl` 的用户详情 | 登录后可用 |
| `GET /avatar/{userId}` | 读取指定用户头像图片（原 MIME 类型） | 登录后可用 |
| `DELETE /avatar` | 删除当前登录用户头像并清理文件服务对象 | 登录后可用 |

