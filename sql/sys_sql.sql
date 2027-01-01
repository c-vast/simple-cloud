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

-- ============================================
-- 字典管理：表 + 菜单/按钮权限 + 超管授权
-- ============================================

-- 字典表
CREATE TABLE IF NOT EXISTS t_sys_dict (
  id BIGINT PRIMARY KEY COMMENT '主键',
  dict_type VARCHAR(64) NOT NULL COMMENT '字典类型',
  dict_code VARCHAR(64) NOT NULL COMMENT '字典编码',
  dict_name VARCHAR(64) NOT NULL COMMENT '字典名称',
  dict_value VARCHAR(128) COMMENT '字典值',
  sort_no INT DEFAULT 0 COMMENT '排序',
  status INT DEFAULT 1 COMMENT '状态：1正常 0停用',
  remark VARCHAR(255) COMMENT '备注',
  create_time DATETIME,
  update_time DATETIME,
  UNIQUE KEY uk_type_code (dict_type, dict_code)
) COMMENT='系统字典表';

-- 超管角色（role_code 唯一，已存在则忽略）
INSERT IGNORE INTO t_sys_role (id, role_name, role_code, sort_no, status, remark, create_time, update_time)
VALUES (1, '超级管理员', 'ADMIN', 0, 1, '拥有全部权限', NOW(), NOW());

-- 字典管理菜单（顶级）与按钮权限
-- 权限标识与 SysDictController 的 @RequirePermission 一一对应
INSERT IGNORE INTO t_sys_menu (id, type, parent_id, name, path, component, permission, icon, sort_no, hidden, status, create_time, update_time) VALUES
(3001, 2, 0,    '字典管理', '/system/dict', 'system/dict/index', 'system:dict:list',      'book',   30, 0, 1, NOW(), NOW()),
(3002, 3, 3001, '字典翻译', '',             '',                  'system:dict:translate', '',        1, 1, 1, NOW(), NOW()),
(3003, 3, 3001, '字典新增', '',             '',                  'system:dict:save',      '',        2, 1, 1, NOW(), NOW()),
(3004, 3, 3001, '字典编辑', '',             '',                  'system:dict:update',    '',        3, 1, 1, NOW(), NOW()),
(3005, 3, 3001, '字典删除', '',             '',                  'system:dict:remove',    '',        4, 1, 1, NOW(), NOW()),
(3006, 3, 3001, '刷新缓存', '',             '',                  'system:dict:refresh',   '',        5, 1, 1, NOW(), NOW());

-- 超管通配权限（*:*:* 可绕过所有 @RequirePermission 校验，见 PermissionAspect）
INSERT IGNORE INTO t_sys_menu (id, type, parent_id, name, path, component, permission, icon, sort_no, hidden, status, create_time, update_time)
VALUES (3007, 3, 0, '超管通配权限', '', '', '*:*:*', '', 0, 1, 1, NOW(), NOW());

-- 给超管角色分配字典菜单及按钮（幂等，按 role_code 关联，避免硬编码 role_id）
INSERT IGNORE INTO t_sys_role_menu (id, role_id, menu_id, create_time, update_time)
SELECT 500000 + m.id, r.id, m.id, NOW(), NOW()
FROM t_sys_role r
CROSS JOIN t_sys_menu m
WHERE r.role_code = 'ADMIN'
  AND m.id BETWEEN 3001 AND 3007;

-- ============================================
-- 示例字典数据（INSERT IGNORE 靠 uk_type_code 幂等，可重复执行）
-- 用于直接测试 translate 翻译接口，如 /sysDict/translate?dictType=sys_normal_disable&code=1
-- ============================================
INSERT IGNORE INTO t_sys_dict (id, dict_type, dict_code, dict_name, dict_value, sort_no, status, remark, create_time, update_time) VALUES
-- 通用状态（对应各表 status 字段）
(4001, 'sys_normal_disable', '0', '停用', '0', 1, 1, NULL, NOW(), NOW()),
(4002, 'sys_normal_disable', '1', '正常', '1', 2, 1, NULL, NOW(), NOW()),
-- 是/否（字符编码）
(4003, 'sys_yes_no', 'Y', '是', 'Y', 1, 1, NULL, NOW(), NOW()),
(4004, 'sys_yes_no', 'N', '否', 'N', 2, 1, NULL, NOW(), NOW()),
-- 用户性别
(4005, 'sys_user_sex', '0', '女', '0', 1, 1, NULL, NOW(), NOW()),
(4006, 'sys_user_sex', '1', '男', '1', 2, 1, NULL, NOW(), NOW()),
(4007, 'sys_user_sex', '2', '未知', '2', 3, 1, NULL, NOW(), NOW()),
-- 菜单类型（对应 SysMenuDO.type）
(4008, 'sys_menu_type', '1', '目录', '1', 1, 1, NULL, NOW(), NOW()),
(4009, 'sys_menu_type', '2', '菜单', '2', 2, 1, NULL, NOW(), NOW()),
(4010, 'sys_menu_type', '3', '按钮', '3', 3, 1, NULL, NOW(), NOW()),
-- 是否显示（对应 SysMenuDO.hidden）
(4011, 'sys_show_hide', '0', '显示', '0', 1, 1, NULL, NOW(), NOW()),
(4012, 'sys_show_hide', '1', '隐藏', '1', 2, 1, NULL, NOW(), NOW()),
-- 登录类型（示例，含停用项验证 status 过滤）
(4013, 'sys_login_type', '0', '账号密码', '0', 1, 1, NULL, NOW(), NOW()),
(4014, 'sys_login_type', '1', '手机验证码', '1', 2, 1, NULL, NOW(), NOW()),
(4015, 'sys_login_type', '2', '第三方登录', '2', 3, 0, '已停用，translate 会回退为原code', NOW(), NOW());

-- ============================================
-- 用户管理：菜单/按钮权限 + 超管授权
-- 权限标识与 UserController 的 @RequirePermission 一一对应
-- ============================================
INSERT IGNORE INTO t_sys_menu (id, type, parent_id, name, path, component, permission, icon, sort_no, hidden, status, create_time, update_time) VALUES
(3101, 2, 0,    '用户管理', '/system/user', 'system/user/index', 'system:user:list',         'user',   10, 0, 1, NOW(), NOW()),
(3102, 3, 3101, '用户修改', '',             '',                  'system:user:update',       '',        1, 1, 1, NOW(), NOW()),
(3103, 3, 3101, '重置密码', '',             '',                  'system:user:resetPassword','',        2, 1, 1, NOW(), NOW()),
(3104, 3, 3101, '删除用户', '',             '',                  'system:user:remove',       '',        3, 1, 1, NOW(), NOW()),
(3105, 3, 3101, '导入用户', '',             '',                  'system:user:import',       '',        4, 1, 1, NOW(), NOW()),
(3106, 3, 3101, '导出用户', '',             '',                  'system:user:export',       '',        5, 1, 1, NOW(), NOW()),
(3107, 3, 3101, '添加用户', '',             '',                  'system:user:save',         '',        6, 1, 1, NOW(), NOW());

-- 给超管角色分配用户管理菜单及按钮（幂等，按 role_code 关联）
INSERT IGNORE INTO t_sys_role_menu (id, role_id, menu_id, create_time, update_time)
SELECT 500000 + m.id, r.id, m.id, NOW(), NOW()
FROM t_sys_role r
CROSS JOIN t_sys_menu m
WHERE r.role_code = 'ADMIN'
  AND m.id BETWEEN 3101 AND 3107;

-- ============================================
-- 统一操作审计日志表（simple_sys 库，由 simple-system 统一落库与定时清理）
-- simple-user / simple-system 的审计日志均汇聚至此表
-- 清理策略由 simple-system 定时任务执行，可配置：
--   audit.log.retention-days（默认 90 天）、audit.log.clean-cron（默认每天 03:00）
-- ============================================
CREATE TABLE IF NOT EXISTS t_sys_operation_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    operator_id BIGINT COMMENT '操作人ID',
    operator VARCHAR(64) COMMENT '操作人账号',
    ip VARCHAR(64) COMMENT '客户端IP',
    method VARCHAR(16) COMMENT 'HTTP方法',
    uri VARCHAR(256) COMMENT '请求URI',
    module VARCHAR(64) COMMENT '操作模块',
    action VARCHAR(64) COMMENT '操作动作',
    params TEXT COMMENT '脱敏后的请求参数',
    success TINYINT(1) DEFAULT 1 COMMENT '是否成功',
    error VARCHAR(1024) COMMENT '失败原因',
    cost_ms BIGINT COMMENT '耗时(ms)',
    create_time DATETIME DEFAULT NOW() COMMENT '操作时间',
    KEY idx_create_time (create_time),
    KEY idx_operator_id (operator_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作审计日志';

-- 审计日志查询菜单权限（ID 3201，与用户管理 3101-3106 隔离）
INSERT IGNORE INTO t_sys_menu (id, type, parent_id, name, path, component, permission, icon, sort_no, hidden, status, create_time, update_time) VALUES
(3201, 2, 0,    '操作日志', '/system/operationLog', 'system/operationLog/index', 'system:operationLog:list',   'log', 11, 0, 1, NOW(), NOW()),
(3202, 3, 3201, '导出日志', '',                     '',                          'system:operationLog:export', '',    1, 1, 1, NOW(), NOW());

INSERT IGNORE INTO t_sys_role_menu (id, role_id, menu_id, create_time, update_time)
SELECT 500000 + m.id, r.id, m.id, NOW(), NOW()
FROM t_sys_role r
CROSS JOIN t_sys_menu m
WHERE r.role_code = 'ADMIN'
  AND m.id IN (3201, 3202);

-- ============================================
-- 角色管理：菜单/按钮权限 + 超管授权
-- 权限标识与 SysRoleController 的 @RequirePermission 一一对应
-- ============================================
INSERT IGNORE INTO t_sys_menu (id, type, parent_id, name, path, component, permission, icon, sort_no, hidden, status, create_time, update_time) VALUES
(3501, 2, 0,    '角色管理', '/system/role', 'system/role/index', 'system:role:list',        'shield',          20, 0, 1, NOW(), NOW()),
(3502, 3, 3501, '角色新增', '',             '',                  'system:role:save',        '',                 1, 1, 1, NOW(), NOW()),
(3503, 3, 3501, '角色编辑', '',             '',                  'system:role:update',      '',                 2, 1, 1, NOW(), NOW()),
(3504, 3, 3501, '角色删除', '',             '',                  'system:role:remove',      '',                 3, 1, 1, NOW(), NOW()),
(3505, 3, 3501, '分配用户', '',             '',                  'system:role:assignUsers', '',                 4, 1, 1, NOW(), NOW()),
(3506, 3, 3501, '分配菜单', '',             '',                  'system:role:assignMenus', '',                 5, 1, 1, NOW(), NOW()),
(3507, 3, 3501, '分配数据权限部门', '',     '',                  'system:role:assignDepts', '',                 6, 1, 1, NOW(), NOW());

-- 部门管理：菜单/按钮权限 + 超管授权
-- 权限标识与 SysDeptController 的 @RequirePermission 一一对应
INSERT IGNORE INTO t_sys_menu (id, type, parent_id, name, path, component, permission, icon, sort_no, hidden, status, create_time, update_time) VALUES
(3601, 2, 0,    '部门管理', '/system/dept', 'system/dept/index', 'system:dept:list',   'office-building', 21, 0, 1, NOW(), NOW()),
(3602, 3, 3601, '部门新增', '',             '',                  'system:dept:save',   '',                 1, 1, 1, NOW(), NOW()),
(3603, 3, 3601, '部门编辑', '',             '',                  'system:dept:update', '',                 2, 1, 1, NOW(), NOW()),
(3604, 3, 3601, '部门删除', '',             '',                  'system:dept:remove', '',                 3, 1, 1, NOW(), NOW());

-- 菜单管理：菜单/按钮权限 + 超管授权
-- 权限标识与 SysMenuController 的 @RequirePermission 一一对应
INSERT IGNORE INTO t_sys_menu (id, type, parent_id, name, path, component, permission, icon, sort_no, hidden, status, create_time, update_time) VALUES
(3701, 2, 0,    '菜单管理', '/system/menu', 'system/menu/index', 'system:menu:list',   'menu', 22, 0, 1, NOW(), NOW()),
(3702, 3, 3701, '菜单新增', '',             '',                  'system:menu:save',   '',      1, 1, 1, NOW(), NOW()),
(3703, 3, 3701, '菜单编辑', '',             '',                  'system:menu:update', '',      2, 1, 1, NOW(), NOW()),
(3704, 3, 3701, '菜单删除', '',             '',                  'system:menu:remove', '',      3, 1, 1, NOW(), NOW());

-- 给超管角色分配角色/部门/菜单管理菜单及按钮（幂等，按 role_code 关联）
INSERT IGNORE INTO t_sys_role_menu (id, role_id, menu_id, create_time, update_time)
SELECT 500000 + m.id, r.id, m.id, NOW(), NOW()
FROM t_sys_role r
CROSS JOIN t_sys_menu m
WHERE r.role_code = 'ADMIN'
  AND (m.id BETWEEN 3501 AND 3507
    OR m.id BETWEEN 3601 AND 3604
    OR m.id BETWEEN 3701 AND 3704);
