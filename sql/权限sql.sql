CREATE TABLE t_sys_role (
                            id BIGINT PRIMARY KEY, role_name VARCHAR(64) NOT NULL, role_code VARCHAR(64) NOT NULL,
                            sort_no INT DEFAULT 0, status INT DEFAULT 1, remark VARCHAR(255),
                            create_time DATETIME, update_time DATETIME, UNIQUE KEY uk_role_code (role_code)
);
CREATE TABLE t_sys_menu (
                            id BIGINT PRIMARY KEY, type INT NOT NULL COMMENT '1目录 2菜单 3按钮',
                            parent_id BIGINT DEFAULT 0, name VARCHAR(64) NOT NULL, path VARCHAR(128),
                            component VARCHAR(128), permission VARCHAR(128), icon VARCHAR(64),
                            sort_no INT DEFAULT 0, hidden INT DEFAULT 0, status INT DEFAULT 1,
                            create_time DATETIME, update_time DATETIME
);
CREATE TABLE t_sys_dept (
                            id BIGINT PRIMARY KEY, parent_id BIGINT DEFAULT 0, dept_name VARCHAR(64) NOT NULL,
                            sort_no INT DEFAULT 0, leader VARCHAR(64), phone VARCHAR(32), status INT DEFAULT 1,
                            deleted INT DEFAULT 0, create_time DATETIME, update_time DATETIME
);
CREATE TABLE t_sys_user_role (
                                 id BIGINT PRIMARY KEY, user_id BIGINT NOT NULL, role_id BIGINT NOT NULL,
                                 create_time DATETIME, update_time DATETIME, UNIQUE KEY uk_user_role (user_id, role_id)
);
CREATE TABLE t_sys_role_menu (
                                 id BIGINT PRIMARY KEY, role_id BIGINT NOT NULL, menu_id BIGINT NOT NULL,
                                 create_time DATETIME, update_time DATETIME, UNIQUE KEY uk_role_menu (role_id, menu_id)
);
CREATE TABLE t_sys_role_dept (
                                 id BIGINT PRIMARY KEY, role_id BIGINT NOT NULL, dept_id BIGINT NOT NULL,
                                 create_time DATETIME, update_time DATETIME, UNIQUE KEY uk_role_dept (role_id, dept_id)
);
