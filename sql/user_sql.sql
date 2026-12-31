CREATE DATABASE IF NOT EXISTS simple_user DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE simple_user;

CREATE TABLE IF NOT EXISTS `t_user`  (
                           `id` bigint unsigned NOT NULL,
                           `username` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
                           `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
                           `nickname` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
                           `email` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '',
                           `mobile` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '',
                           `enable` int(0) NOT NULL,
                           `dept_id` bigint DEFAULT NULL COMMENT '所属部门ID',
                           `avatar_file_id` bigint DEFAULT NULL COMMENT '头像文件ID（关联 simple_file.t_file_info.id）',
                           `create_time` datetime(0) NOT NULL,
                           `update_time` datetime(0) NOT NULL,
                           `deleted` int(0) NOT NULL,
                           PRIMARY KEY (`id`) USING BTREE,
                           KEY `idx_dept_id` (`dept_id`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- 已初始化的库补齐头像字段（可重复执行）
SET @avatar_col_stmt = (SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS
           WHERE TABLE_SCHEMA = 'simple_user' AND TABLE_NAME = 't_user' AND COLUMN_NAME = 'avatar_file_id'),
    'SELECT 1',
    'ALTER TABLE `t_user` ADD COLUMN `avatar_file_id` bigint DEFAULT NULL COMMENT ''头像文件ID（关联 simple_file.t_file_info.id）'''));
PREPARE avatar_col_stmt FROM @avatar_col_stmt;
EXECUTE avatar_col_stmt;
DEALLOCATE PREPARE avatar_col_stmt;

INSERT IGNORE INTO `t_user` (`id`, `username`, `password`, `nickname`, `email`, `mobile`, `enable`, `dept_id`, `create_time`, `update_time`, `deleted`)
VALUES (1, 'admin', 'admin@124', '管理员', 'hechenghao1998@foxmail.com', '13609510597', 1, NULL, '2026-10-02 13:34:35', '2026-10-02 13:34:35', 0);
