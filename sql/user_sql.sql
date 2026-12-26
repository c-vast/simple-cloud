CREATE TABLE `t_user`  (
                           `id` bigint unsigned NOT NULL,
                           `username` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
                           `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
                           `nickname` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
                           `email` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '',
                           `mobile` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '',
                           `enable` int(0) NOT NULL,
                           `dept_id` bigint DEFAULT NULL COMMENT '所属部门ID',
                           `create_time` datetime(0) NOT NULL,
                           `update_time` datetime(0) NOT NULL,
                           `deleted` int(0) NOT NULL,
                           PRIMARY KEY (`id`) USING BTREE,
                           KEY `idx_dept_id` (`dept_id`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;
INSERT INTO `t_user` VALUES (1, 'admin', 'admin@124', '管理员', 'hechenghao1998@foxmail.com', '13609510597', 1, NULL, '2026-10-02 13:34:35', '2026-10-02 13:34:35', 0);

