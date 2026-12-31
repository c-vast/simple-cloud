-- ============================================================
-- 文件服务模块（独立数据库 simple_file，simple-file 服务）
-- 包含：文件元数据表、断点续传上传会话表、已上传分片表
-- 以及 simple_sys 库中的文件管理菜单与按钮权限、超管授权（可重复执行）
-- 执行前请先执行 sys_sql.sql 初始化 simple_sys 权限相关表
-- ============================================================

CREATE DATABASE IF NOT EXISTS simple_file DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE simple_file;

CREATE TABLE IF NOT EXISTS t_file_info (
    id BIGINT PRIMARY KEY COMMENT '主键（雪花ID）',
    bucket VARCHAR(64) NOT NULL COMMENT 'MinIO 存储桶',
    object_key VARCHAR(512) NOT NULL COMMENT 'MinIO 对象 key',
    original_name VARCHAR(255) NOT NULL COMMENT '原始文件名',
    content_type VARCHAR(128) COMMENT '文件 MIME 类型',
    file_size BIGINT NOT NULL DEFAULT 0 COMMENT '文件大小（字节）',
    etag VARCHAR(128) COMMENT '对象 ETag',
    uploader_id BIGINT COMMENT '上传用户ID',
    uploader_name VARCHAR(64) COMMENT '上传用户名',
    create_time DATETIME,
    update_time DATETIME,
    deleted INT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    KEY idx_file_uploader (uploader_id),
    KEY idx_file_name (original_name),
    KEY idx_file_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件元数据表';

CREATE TABLE IF NOT EXISTS t_file_upload_session (
    upload_id VARCHAR(64) PRIMARY KEY COMMENT '上传会话ID（UUID）',
    file_id BIGINT NOT NULL COMMENT '预分配的文件ID',
    bucket VARCHAR(64) NOT NULL COMMENT 'MinIO 存储桶',
    object_key VARCHAR(512) NOT NULL COMMENT '最终对象 key',
    temp_prefix VARCHAR(512) NOT NULL COMMENT '临时分片对象前缀',
    original_name VARCHAR(255) NOT NULL COMMENT '原始文件名',
    content_type VARCHAR(128) COMMENT '文件 MIME 类型',
    total_size BIGINT NOT NULL COMMENT '文件总大小（字节）',
    part_size BIGINT NOT NULL COMMENT '分片大小（字节）',
    part_count INT NOT NULL COMMENT '总分片数',
    status VARCHAR(16) NOT NULL DEFAULT 'UPLOADING' COMMENT '状态：UPLOADING上传中 COMPLETED已完成 ABORTED已取消 EXPIRED已过期',
    uploader_id BIGINT COMMENT '上传用户ID',
    uploader_name VARCHAR(64) COMMENT '上传用户名',
    expire_time DATETIME NOT NULL COMMENT '会话过期时间',
    create_time DATETIME,
    update_time DATETIME,
    KEY idx_upload_status_expire (status, expire_time),
    KEY idx_upload_user (uploader_id, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='断点续传上传会话表';

CREATE TABLE IF NOT EXISTS t_file_upload_part (
    id BIGINT PRIMARY KEY COMMENT '主键（雪花ID）',
    upload_id VARCHAR(64) NOT NULL COMMENT '上传会话ID',
    part_number INT NOT NULL COMMENT '分片序号（从 1 开始）',
    file_size BIGINT NOT NULL COMMENT '分片大小（字节）',
    etag VARCHAR(128) COMMENT '分片对象 ETag',
    create_time DATETIME,
    update_time DATETIME,
    UNIQUE KEY uk_upload_part (upload_id, part_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='断点续传已上传分片表';

-- ============================================================
-- 文件管理菜单与按钮权限（ID 3401-3404，位于 simple_sys 库）
-- 与 simple-file 中 @RequirePermission 一一对应
-- ============================================================
USE simple_sys;

INSERT IGNORE INTO t_sys_menu (id, type, parent_id, name, path, component, permission, icon, sort_no, hidden, status, create_time, update_time) VALUES
(3401, 2, 0,    '文件管理', '/file/management', 'file/management/index', 'file:file:list',     'folder',    13, 0, 1, NOW(), NOW()),
(3402, 3, 3401, '文件上传', '',                  '',                      'file:file:upload',   '',          1, 1, 1, NOW(), NOW()),
(3403, 3, 3401, '文件下载', '',                  '',                      'file:file:download', '',          2, 1, 1, NOW(), NOW()),
(3404, 3, 3401, '文件删除', '',                  '',                      'file:file:remove',   '',          3, 1, 1, NOW(), NOW());

INSERT IGNORE INTO t_sys_role_menu (id, role_id, menu_id, create_time, update_time)
SELECT 500000 + m.id, r.id, m.id, NOW(), NOW()
FROM t_sys_role r
CROSS JOIN t_sys_menu m
WHERE r.role_code = 'ADMIN'
  AND m.id BETWEEN 3401 AND 3404;
