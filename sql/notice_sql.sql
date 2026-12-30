-- ============================================================
-- 通知公告模块（独立数据库 simple_notice，simple-notice 服务）
-- 包含：公告主表、送达/已读状态表、用户订阅偏好表、推送日志表
-- 以及 simple_sys 库中的公告管理菜单与按钮权限、超管授权（可重复执行）
-- 执行前请先执行 sys_sql.sql 初始化 simple_sys 权限相关表
-- ============================================================

CREATE DATABASE IF NOT EXISTS simple_notice DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE simple_notice;

CREATE TABLE IF NOT EXISTS t_notice_announcement (
    id BIGINT PRIMARY KEY COMMENT '主键（雪花ID）',
    title VARCHAR(128) NOT NULL COMMENT '公告标题',
    content TEXT NOT NULL COMMENT '公告正文',
    category VARCHAR(32) NOT NULL COMMENT '分类：SYSTEM/BUSINESS/MAINTENANCE/SECURITY/ACTIVITY',
    priority INT NOT NULL DEFAULT 3 COMMENT '优先级：1紧急 2重要 3普通 4低',
    scope_type VARCHAR(16) NOT NULL DEFAULT 'ALL' COMMENT '发布范围：ALL全员 USER指定用户 ROLE角色分组 DEPT部门分组',
    scope_targets TEXT COMMENT '发布范围目标ID列表（JSON数组，ALL时为NULL）',
    channels VARCHAR(128) NOT NULL DEFAULT '["IN_APP"]' COMMENT '推送渠道（JSON数组：IN_APP/EMAIL/SMS）',
    status VARCHAR(16) NOT NULL DEFAULT 'DRAFT' COMMENT '状态：DRAFT草稿 SCHEDULED待发布 PUBLISHED已发布 REVOKED已撤回 EXPIRED已过期',
    pinned INT DEFAULT 0 COMMENT '是否置顶：0否 1是',
    effective_start DATETIME COMMENT '生效开始时间（为空表示发布后立即生效）',
    effective_end DATETIME COMMENT '生效结束时间（为空表示长期有效）',
    publish_time DATETIME COMMENT '实际发布时间',
    publisher_id BIGINT COMMENT '发布人ID',
    publisher_name VARCHAR(64) COMMENT '发布人名称',
    target_count INT DEFAULT 0 COMMENT '目标用户数',
    create_time DATETIME,
    update_time DATETIME,
    deleted INT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    KEY idx_notice_status_time (status, effective_start, effective_end),
    KEY idx_notice_category (category),
    KEY idx_notice_publish_time (publish_time),
    KEY idx_notice_publisher (publisher_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知公告主表';

CREATE TABLE IF NOT EXISTS t_notice_receipt (
    id BIGINT PRIMARY KEY COMMENT '主键（雪花ID）',
    announcement_id BIGINT NOT NULL COMMENT '公告ID',
    user_id BIGINT NOT NULL COMMENT '目标用户ID',
    read_status INT NOT NULL DEFAULT 0 COMMENT '已读状态：0未读 1已读',
    read_time DATETIME COMMENT '阅读时间',
    push_status INT NOT NULL DEFAULT 0 COMMENT '推送状态：0待推送 1成功 2失败 3按偏好跳过 4重试耗尽',
    retry_count INT DEFAULT 0 COMMENT '重试次数',
    next_retry_time DATETIME COMMENT '下次重试时间',
    last_error VARCHAR(512) COMMENT '最近一次推送失败原因',
    delivery_detail TEXT COMMENT '各渠道推送明细（JSON：channel -> {success,error}）',
    create_time DATETIME,
    update_time DATETIME,
    deleted INT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    UNIQUE KEY uk_notice_receipt (announcement_id, user_id),
    KEY idx_receipt_user_read (user_id, read_status),
    KEY idx_receipt_retry (push_status, next_retry_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告送达与已读状态表';

CREATE TABLE IF NOT EXISTS t_notice_subscription (
    id BIGINT PRIMARY KEY COMMENT '主键（雪花ID）',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    category VARCHAR(32) NOT NULL COMMENT '公告分类，* 表示全局默认偏好',
    enabled INT NOT NULL DEFAULT 1 COMMENT '是否接收该分类公告：0关闭 1开启',
    in_app INT NOT NULL DEFAULT 1 COMMENT '站内消息：0关闭 1开启',
    email INT NOT NULL DEFAULT 0 COMMENT '邮件：0关闭 1开启',
    sms INT NOT NULL DEFAULT 0 COMMENT '短信：0关闭 1开启',
    create_time DATETIME,
    update_time DATETIME,
    deleted INT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    UNIQUE KEY uk_notice_subscription (user_id, category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户通知订阅偏好表';

CREATE TABLE IF NOT EXISTS t_notice_push_log (
    id BIGINT PRIMARY KEY COMMENT '主键（雪花ID）',
    announcement_id BIGINT NOT NULL COMMENT '公告ID',
    receipt_id BIGINT COMMENT '送达记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    channel VARCHAR(16) NOT NULL COMMENT '推送渠道：IN_APP/EMAIL/SMS',
    attempt INT NOT NULL DEFAULT 1 COMMENT '第几次尝试',
    success TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否成功',
    error VARCHAR(512) COMMENT '失败原因',
    create_time DATETIME,
    update_time DATETIME,
    KEY idx_push_log_announcement (announcement_id),
    KEY idx_push_log_user (user_id, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告推送尝试日志';

-- ============================================================
-- 公告管理菜单与按钮权限（ID 3301-3307，位于 simple_sys 库）
-- 与 simple-notice 中 @RequirePermission 一一对应
-- ============================================================
USE simple_sys;

INSERT IGNORE INTO t_sys_menu (id, type, parent_id, name, path, component, permission, icon, sort_no, hidden, status, create_time, update_time) VALUES
(3301, 2, 0,    '通知公告', '/notice/announcement', 'notice/announcement/index', 'notice:announcement:list',   'bell',    12, 0, 1, NOW(), NOW()),
(3302, 3, 3301, '公告新增', '',                     '',                          'notice:announcement:save',   '',        1, 1, 1, NOW(), NOW()),
(3303, 3, 3301, '公告编辑', '',                     '',                          'notice:announcement:update', '',        2, 1, 1, NOW(), NOW()),
(3304, 3, 3301, '公告删除', '',                     '',                          'notice:announcement:remove', '',        3, 1, 1, NOW(), NOW()),
(3305, 3, 3301, '公告发布', '',                     '',                          'notice:announcement:publish','',        4, 1, 1, NOW(), NOW()),
(3306, 3, 3301, '公告撤回', '',                     '',                          'notice:announcement:revoke', '',        5, 1, 1, NOW(), NOW()),
(3307, 3, 3301, '重试推送', '',                     '',                          'notice:announcement:retry',  '',        6, 1, 1, NOW(), NOW());

INSERT IGNORE INTO t_sys_role_menu (id, role_id, menu_id, create_time, update_time)
SELECT 500000 + m.id, r.id, m.id, NOW(), NOW()
FROM t_sys_role r
CROSS JOIN t_sys_menu m
WHERE r.role_code = 'ADMIN'
  AND m.id BETWEEN 3301 AND 3307;
