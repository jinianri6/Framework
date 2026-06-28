-- ================================================================
-- LiteAdmin 数据库初始化脚本
-- 数据库：MySQL 8.0+
-- 字符集：utf8mb4，排序规则：utf8mb4_general_ci
-- ================================================================

-- 创建数据库（如不存在）
CREATE DATABASE IF NOT EXISTS `lite_admin` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `lite_admin`;

-- ================================================================
-- 1. 部门表 sys_dept
-- ================================================================
DROP TABLE IF EXISTS `sys_dept`;
CREATE TABLE `sys_dept` (
    `dept_id`       BIGINT       NOT NULL AUTO_INCREMENT COMMENT '部门ID',
    `parent_id`     BIGINT       DEFAULT 0                  COMMENT '父部门ID',
    `ancestors`     VARCHAR(500) DEFAULT ''                 COMMENT '祖级列表（逗号分隔，如 0,100,200）',
    `dept_name`     VARCHAR(64)  DEFAULT ''                 COMMENT '部门名称',
    `order_num`     INT          DEFAULT 0                  COMMENT '显示顺序',
    `leader`        VARCHAR(64)  DEFAULT NULL               COMMENT '负责人',
    `phone`         VARCHAR(16)  DEFAULT NULL               COMMENT '联系电话',
    `email`         VARCHAR(128) DEFAULT NULL               COMMENT '邮箱',
    `status`        CHAR(1)      DEFAULT '0'               COMMENT '状态（0正常 1停用）',
    `del_flag`      CHAR(1)      DEFAULT '0'               COMMENT '删除标记（0正常 1删除）',
    `create_by`     VARCHAR(64)  DEFAULT ''                 COMMENT '创建者',
    `create_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP  COMMENT '创建时间',
    `update_by`     VARCHAR(64)  DEFAULT ''                 COMMENT '更新者',
    `update_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark`        VARCHAR(500) DEFAULT NULL               COMMENT '备注',
    PRIMARY KEY (`dept_id`),
    KEY `idx_sys_dept_parent_id` (`parent_id`),
    KEY `idx_sys_dept_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='部门表';

-- ================================================================
-- 2. 用户表 sys_user
-- ================================================================
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `user_id`       BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `dept_id`       BIGINT       DEFAULT NULL               COMMENT '部门ID',
    `user_name`     VARCHAR(64)  NOT NULL                   COMMENT '登录名',
    `nick_name`     VARCHAR(64)  DEFAULT ''                 COMMENT '昵称',
    `email`         VARCHAR(128) DEFAULT ''                 COMMENT '邮箱',
    `phonenumber`   VARCHAR(16)  DEFAULT ''                 COMMENT '手机号',
    `sex`           CHAR(1)      DEFAULT '2'               COMMENT '性别（0男 1女 2未知）',
    `avatar`        VARCHAR(256) DEFAULT ''                 COMMENT '头像URL',
    `password`      VARCHAR(256) DEFAULT ''                 COMMENT '密码（BCrypt加密）',
    `status`        CHAR(1)      DEFAULT '0'               COMMENT '状态（0正常 1停用）',
    `del_flag`      CHAR(1)      DEFAULT '0'               COMMENT '删除标记（0正常 1删除）',
    `create_by`     VARCHAR(64)  DEFAULT ''                 COMMENT '创建者',
    `create_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP  COMMENT '创建时间',
    `update_by`     VARCHAR(64)  DEFAULT ''                 COMMENT '更新者',
    `update_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark`        VARCHAR(500) DEFAULT NULL               COMMENT '备注',
    PRIMARY KEY (`user_id`),
    UNIQUE KEY `uk_sys_user_user_name` (`user_name`),
    KEY `idx_sys_user_dept_id` (`dept_id`),
    KEY `idx_sys_user_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户表';

-- ================================================================
-- 3. 角色表 sys_role
-- ================================================================
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
    `role_id`       BIGINT       NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    `role_name`     VARCHAR(64)  NOT NULL                   COMMENT '角色名称',
    `role_key`      VARCHAR(64)  NOT NULL                   COMMENT '权限字符（如 admin）',
    `role_sort`     INT          DEFAULT 0                  COMMENT '显示顺序',
    `data_scope`    CHAR(1)      DEFAULT '1'               COMMENT '数据范围（1全部 2自定义 3本部门 4本部门及以下 5本人）',
    `status`        CHAR(1)      DEFAULT '0'               COMMENT '状态（0正常 1停用）',
    `del_flag`      CHAR(1)      DEFAULT '0'               COMMENT '删除标记（0正常 1删除）',
    `create_by`     VARCHAR(64)  DEFAULT ''                 COMMENT '创建者',
    `create_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP  COMMENT '创建时间',
    `update_by`     VARCHAR(64)  DEFAULT ''                 COMMENT '更新者',
    `update_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark`        VARCHAR(500) DEFAULT NULL               COMMENT '备注',
    PRIMARY KEY (`role_id`),
    UNIQUE KEY `uk_sys_role_role_key` (`role_key`),
    KEY `idx_sys_role_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='角色表';

-- ================================================================
-- 4. 菜单表 sys_menu
-- ================================================================
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu` (
    `menu_id`       BIGINT       NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
    `menu_name`     VARCHAR(64)  NOT NULL                   COMMENT '菜单名称',
    `parent_id`     BIGINT       DEFAULT 0                  COMMENT '父菜单ID（0为根节点）',
    `order_num`     INT          DEFAULT 0                  COMMENT '显示顺序',
    `path`          VARCHAR(256) DEFAULT ''                 COMMENT '路由地址',
    `component`     VARCHAR(256) DEFAULT NULL               COMMENT '组件路径（如 system/user/index）',
    `query`         VARCHAR(256) DEFAULT NULL               COMMENT '路由参数',
    `is_frame`      CHAR(1)      DEFAULT '0'               COMMENT '是否外链（0否 1是）',
    `is_cache`      CHAR(1)      DEFAULT '0'               COMMENT '是否缓存（0否 1是）',
    `menu_type`     CHAR(1)      DEFAULT ''                 COMMENT '菜单类型（M目录 C菜单 F按钮）',
    `visible`       CHAR(1)      DEFAULT '0'               COMMENT '显示状态（0显示 1隐藏）',
    `status`        CHAR(1)      DEFAULT '0'               COMMENT '状态（0正常 1停用）',
    `perms`         VARCHAR(128) DEFAULT NULL               COMMENT '权限标识（如 system:user:list）',
    `icon`          VARCHAR(128) DEFAULT '#'                COMMENT '菜单图标',
    `create_by`     VARCHAR(64)  DEFAULT ''                 COMMENT '创建者',
    `create_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP  COMMENT '创建时间',
    `update_by`     VARCHAR(64)  DEFAULT ''                 COMMENT '更新者',
    `update_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark`        VARCHAR(500) DEFAULT NULL               COMMENT '备注',
    PRIMARY KEY (`menu_id`),
    KEY `idx_sys_menu_parent_id` (`parent_id`),
    KEY `idx_sys_menu_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='菜单表';

-- ================================================================
-- 5. 用户-角色关联表 sys_user_role
-- ================================================================
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (`user_id`, `role_id`),
    KEY `idx_sys_user_role_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户角色关联表';

-- ================================================================
-- 6. 角色-菜单关联表 sys_role_menu
-- ================================================================
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu` (
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `menu_id` BIGINT NOT NULL COMMENT '菜单ID',
    PRIMARY KEY (`role_id`, `menu_id`),
    KEY `idx_sys_role_menu_menu_id` (`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='角色菜单关联表';

-- ================================================================
-- 7. 字典类型表 sys_dict_type
-- ================================================================
DROP TABLE IF EXISTS `sys_dict_type`;
CREATE TABLE `sys_dict_type` (
    `dict_id`       BIGINT       NOT NULL AUTO_INCREMENT COMMENT '字典类型ID',
    `dict_name`     VARCHAR(128) DEFAULT ''                 COMMENT '字典名称',
    `dict_type`     VARCHAR(128) DEFAULT ''                 COMMENT '字典类型（唯一标识）',
    `status`        CHAR(1)      DEFAULT '0'               COMMENT '状态（0正常 1停用）',
    `create_by`     VARCHAR(64)  DEFAULT ''                 COMMENT '创建者',
    `create_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP  COMMENT '创建时间',
    `update_by`     VARCHAR(64)  DEFAULT ''                 COMMENT '更新者',
    `update_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark`        VARCHAR(500) DEFAULT NULL               COMMENT '备注',
    PRIMARY KEY (`dict_id`),
    UNIQUE KEY `uk_sys_dict_type_dict_type` (`dict_type`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='字典类型表';

-- ================================================================
-- 8. 字典数据表 sys_dict_data
-- ================================================================
DROP TABLE IF EXISTS `sys_dict_data`;
CREATE TABLE `sys_dict_data` (
    `dict_code`     BIGINT       NOT NULL AUTO_INCREMENT COMMENT '字典数据ID',
    `dict_sort`     INT          DEFAULT 0                  COMMENT '显示顺序',
    `dict_label`    VARCHAR(128) DEFAULT ''                 COMMENT '字典标签',
    `dict_value`    VARCHAR(128) DEFAULT ''                 COMMENT '字典值',
    `dict_type`     VARCHAR(128) DEFAULT ''                 COMMENT '字典类型（关联 sys_dict_type.dict_type）',
    `css_class`     VARCHAR(128) DEFAULT NULL               COMMENT '样式类名',
    `list_class`     VARCHAR(128) DEFAULT NULL               COMMENT '表格回显样式',
    `is_default`    CHAR(1)      DEFAULT 'N'               COMMENT '是否默认（Y是 N否）',
    `status`        CHAR(1)      DEFAULT '0'               COMMENT '状态（0正常 1停用）',
    `create_by`     VARCHAR(64)  DEFAULT ''                 COMMENT '创建者',
    `create_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP  COMMENT '创建时间',
    `update_by`     VARCHAR(64)  DEFAULT ''                 COMMENT '更新者',
    `update_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark`        VARCHAR(500) DEFAULT NULL               COMMENT '备注',
    PRIMARY KEY (`dict_code`),
    KEY `idx_sys_dict_data_dict_type` (`dict_type`),
    KEY `idx_sys_dict_data_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='字典数据表';

-- ================================================================
-- 9. 操作日志表 sys_oper_log
-- ================================================================
DROP TABLE IF EXISTS `sys_oper_log`;
CREATE TABLE `sys_oper_log` (
    `oper_id`        BIGINT        NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `title`          VARCHAR(128)  DEFAULT ''                 COMMENT '模块标题',
    `business_type`  INT           DEFAULT 0                  COMMENT '业务类型（0其它 1新增 2修改 3删除 ...）',
    `method`         VARCHAR(256)  DEFAULT ''                 COMMENT '方法名称（全限定类名.方法名）',
    `request_method` VARCHAR(16)   DEFAULT ''                 COMMENT '请求方式（GET/POST/PUT/DELETE）',
    `operator_type`  INT           DEFAULT 0                  COMMENT '操作类别（0其它 1后台用户 2手机端用户）',
    `oper_name`      VARCHAR(64)   DEFAULT ''                 COMMENT '操作人员',
    `dept_name`      VARCHAR(64)   DEFAULT ''                 COMMENT '部门名称',
    `oper_url`       VARCHAR(512)  DEFAULT ''                 COMMENT '请求URL',
    `oper_ip`        VARCHAR(64)   DEFAULT ''                 COMMENT '操作IP',
    `oper_location`  VARCHAR(256)  DEFAULT ''                 COMMENT '操作地点',
    `oper_param`     TEXT                                      COMMENT '请求参数',
    `json_result`    TEXT                                      COMMENT '响应JSON',
    `status`         INT           DEFAULT 0                  COMMENT '操作状态（0成功 1失败）',
    `error_msg`      VARCHAR(2000) DEFAULT ''                 COMMENT '错误信息',
    `oper_time`      DATETIME      DEFAULT CURRENT_TIMESTAMP  COMMENT '操作时间',
    PRIMARY KEY (`oper_id`),
    KEY `idx_sys_oper_log_oper_name` (`oper_name`),
    KEY `idx_sys_oper_log_status` (`status`),
    KEY `idx_sys_oper_log_oper_time` (`oper_time`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='操作日志表';

-- ================================================================
-- 10. 登录日志表 sys_logininfor
-- ================================================================
DROP TABLE IF EXISTS `sys_logininfor`;
CREATE TABLE `sys_logininfor` (
    `info_id`        BIGINT       NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `user_name`      VARCHAR(64)  DEFAULT ''                 COMMENT '登录用户名',
    `ipaddr`         VARCHAR(64)  DEFAULT ''                 COMMENT '登录IP',
    `login_location` VARCHAR(256) DEFAULT ''                 COMMENT '登录地点',
    `browser`        VARCHAR(128) DEFAULT ''                 COMMENT '浏览器类型',
    `os`             VARCHAR(128) DEFAULT ''                 COMMENT '操作系统',
    `status`         CHAR(1)      DEFAULT '0'               COMMENT '登录状态（0成功 1失败）',
    `msg`            VARCHAR(256) DEFAULT ''                 COMMENT '提示信息',
    `login_time`     DATETIME     DEFAULT CURRENT_TIMESTAMP  COMMENT '登录时间',
    PRIMARY KEY (`info_id`),
    KEY `idx_sys_logininfor_user_name` (`user_name`),
    KEY `idx_sys_logininfor_login_time` (`login_time`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='登录日志表';


-- ================================================================
-- ↓↓↓ 初始化种子数据 ↓↓↓
-- ================================================================

-- ----------------------------
-- 部门数据
-- ----------------------------
INSERT INTO `sys_dept` (`dept_id`, `parent_id`, `ancestors`, `dept_name`, `order_num`, `leader`, `phone`, `email`, `status`, `del_flag`, `create_by`, `create_time`, `update_by`, `remark`)
VALUES (1, 0, '0', '若依科技', 0, '若依', '18888888888', 'ruoyi@qq.com', '0', '0', 'admin', NOW(), '', '根部门');

-- ----------------------------
-- 用户数据（admin / admin123）
-- ----------------------------
INSERT INTO `sys_user` (`user_id`, `dept_id`, `user_name`, `nick_name`, `email`, `phonenumber`, `sex`, `avatar`, `password`, `status`, `del_flag`, `create_by`, `create_time`, `update_by`, `remark`)
VALUES (1, 1, 'admin', '超级管理员', 'admin@163.com', '18888888888', '0', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '', NOW(), '', '管理员');

-- ----------------------------
-- 角色数据
-- ----------------------------
INSERT INTO `sys_role` (`role_id`, `role_name`, `role_key`, `role_sort`, `data_scope`, `status`, `del_flag`, `create_by`, `create_time`, `update_by`, `remark`)
VALUES (1, '超级管理员', 'admin', 1, '1', '0', '0', 'admin', NOW(), '', '拥有全部权限');

-- ----------------------------
-- 菜单数据
-- ----------------------------
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `query`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `remark`)
VALUES
-- ===== 系统管理（目录）=====
(1,  '系统管理', 0,   1, 'system',   NULL,    NULL, '0', '0', 'M', '0', '0', NULL,             'system',   'admin', NOW(), '', '系统管理目录'),

-- ===== 用户管理（菜单+按钮）=====
(100, '用户管理', 1,   1, 'user',     'system/user/index',     NULL, '0', '1', 'C', '0', '0', 'system:user:list',     'user',     'admin', NOW(), '', '用户管理菜单'),
(101, '用户查询', 100, 1, '',          NULL,                    NULL, '0', '0', 'F', '0', '0', 'system:user:query',    '#',        'admin', NOW(), '', ''),
(102, '用户新增', 100, 2, '',          NULL,                    NULL, '0', '0', 'F', '0', '0', 'system:user:add',      '#',        'admin', NOW(), '', ''),
(103, '用户修改', 100, 3, '',          NULL,                    NULL, '0', '0', 'F', '0', '0', 'system:user:edit',     '#',        'admin', NOW(), '', ''),
(104, '用户删除', 100, 4, '',          NULL,                    NULL, '0', '0', 'F', '0', '0', 'system:user:remove',   '#',        'admin', NOW(), '', ''),
(105, '用户导出', 100, 5, '',          NULL,                    NULL, '0', '0', 'F', '0', '0', 'system:user:export',   '#',        'admin', NOW(), '', ''),
(106, '用户导入', 100, 6, '',          NULL,                    NULL, '0', '0', 'F', '0', '0', 'system:user:import',   '#',        'admin', NOW(), '', ''),
(107, '重置密码', 100, 7, '',          NULL,                    NULL, '0', '0', 'F', '0', '0', 'system:user:resetPwd', '#',        'admin', NOW(), '', ''),

-- ===== 角色管理（菜单+按钮）=====
(200, '角色管理', 1,   2, 'role',     'system/role/index',     NULL, '0', '1', 'C', '0', '0', 'system:role:list',     'peoples',  'admin', NOW(), '', '角色管理菜单'),
(201, '角色查询', 200, 1, '',          NULL,                    NULL, '0', '0', 'F', '0', '0', 'system:role:query',    '#',        'admin', NOW(), '', ''),
(202, '角色新增', 200, 2, '',          NULL,                    NULL, '0', '0', 'F', '0', '0', 'system:role:add',      '#',        'admin', NOW(), '', ''),
(203, '角色修改', 200, 3, '',          NULL,                    NULL, '0', '0', 'F', '0', '0', 'system:role:edit',     '#',        'admin', NOW(), '', ''),
(204, '角色删除', 200, 4, '',          NULL,                    NULL, '0', '0', 'F', '0', '0', 'system:role:remove',   '#',        'admin', NOW(), '', ''),

-- ===== 菜单管理（菜单+按钮）=====
(300, '菜单管理', 1,   3, 'menu',     'system/menu/index',     NULL, '0', '1', 'C', '0', '0', 'system:menu:list',     'tree-table','admin', NOW(), '', '菜单管理菜单'),
(301, '菜单查询', 300, 1, '',          NULL,                    NULL, '0', '0', 'F', '0', '0', 'system:menu:query',    '#',        'admin', NOW(), '', ''),
(302, '菜单新增', 300, 2, '',          NULL,                    NULL, '0', '0', 'F', '0', '0', 'system:menu:add',      '#',        'admin', NOW(), '', ''),
(303, '菜单修改', 300, 3, '',          NULL,                    NULL, '0', '0', 'F', '0', '0', 'system:menu:edit',     '#',        'admin', NOW(), '', ''),
(304, '菜单删除', 300, 4, '',          NULL,                    NULL, '0', '0', 'F', '0', '0', 'system:menu:remove',   '#',        'admin', NOW(), '', ''),

-- ===== 部门管理（菜单+按钮）=====
(400, '部门管理', 1,   4, 'dept',     'system/dept/index',     NULL, '0', '1', 'C', '0', '0', 'system:dept:list',     'tree',     'admin', NOW(), '', '部门管理菜单'),
(401, '部门查询', 400, 1, '',          NULL,                    NULL, '0', '0', 'F', '0', '0', 'system:dept:query',    '#',        'admin', NOW(), '', ''),
(402, '部门新增', 400, 2, '',          NULL,                    NULL, '0', '0', 'F', '0', '0', 'system:dept:add',      '#',        'admin', NOW(), '', ''),
(403, '部门修改', 400, 3, '',          NULL,                    NULL, '0', '0', 'F', '0', '0', 'system:dept:edit',     '#',        'admin', NOW(), '', ''),
(404, '部门删除', 400, 4, '',          NULL,                    NULL, '0', '0', 'F', '0', '0', 'system:dept:remove',   '#',        'admin', NOW(), '', ''),

-- ===== 字典管理（菜单+按钮）=====
(500, '字典管理', 1,   5, 'dict',     'system/dict/type/index', NULL, '0', '1', 'C', '0', '0', 'system:dict:list',     'dict',     'admin', NOW(), '', '字典管理菜单'),
(501, '字典查询', 500, 1, '',          NULL,                    NULL, '0', '0', 'F', '0', '0', 'system:dict:query',    '#',        'admin', NOW(), '', ''),
(502, '字典新增', 500, 2, '',          NULL,                    NULL, '0', '0', 'F', '0', '0', 'system:dict:add',      '#',        'admin', NOW(), '', ''),
(503, '字典修改', 500, 3, '',          NULL,                    NULL, '0', '0', 'F', '0', '0', 'system:dict:edit',     '#',        'admin', NOW(), '', ''),
(504, '字典删除', 500, 4, '',          NULL,                    NULL, '0', '0', 'F', '0', '0', 'system:dict:remove',   '#',        'admin', NOW(), '', ''),

-- ===== 系统监控（目录）=====
(700, '系统监控', 0,   2, 'monitor',  NULL,                    NULL, '0', '0', 'M', '0', '0', NULL,                   'monitor',  'admin', NOW(), '', '系统监控目录'),

-- ===== 操作日志（菜单+按钮）=====
(600, '操作日志', 700, 1, 'operlog',  'monitor/operlog/index',  NULL, '0', '1', 'C', '0', '0', 'system:operlog:list',  'log',      'admin', NOW(), '', '操作日志菜单'),
(601, '日志查询', 600, 1, '',          NULL,                    NULL, '0', '0', 'F', '0', '0', 'system:operlog:query', '#',        'admin', NOW(), '', ''),
(602, '日志删除', 600, 2, '',          NULL,                    NULL, '0', '0', 'F', '0', '0', 'system:operlog:remove','#',        'admin', NOW(), '', ''),
(603, '日志导出', 600, 3, '',          NULL,                    NULL, '0', '0', 'F', '0', '0', 'system:operlog:export','#',        'admin', NOW(), '', ''),

-- ===== 登录日志（菜单+按钮）=====
(800, '登录日志', 700, 2, 'logininfor','monitor/logininfor/index', NULL, '0', '1', 'C', '0', '0', 'system:logininfor:list', 'logininfor', 'admin', NOW(), '', '登录日志菜单'),
(801, '日志查询', 800, 1, '',          NULL,                    NULL, '0', '0', 'F', '0', '0', 'system:logininfor:query', '#',        'admin', NOW(), '', ''),
(802, '日志删除', 800, 2, '',          NULL,                    NULL, '0', '0', 'F', '0', '0', 'system:logininfor:remove','#',        'admin', NOW(), '', ''),
(803, '日志导出', 800, 3, '',          NULL,                    NULL, '0', '0', 'F', '0', '0', 'system:logininfor:export','#',        'admin', NOW(), '', '');

-- ----------------------------
-- 用户-角色关联
-- ----------------------------
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES (1, 1);

-- ----------------------------
-- 角色-菜单关联（admin 角色拥有所有菜单权限）
-- ----------------------------
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, menu_id FROM sys_menu;

-- ----------------------------
-- 字典类型
-- ----------------------------
INSERT INTO `sys_dict_type` (`dict_id`, `dict_name`, `dict_type`, `status`, `create_by`, `create_time`, `update_by`, `remark`) VALUES
(1, '系统开关',     'sys_normal_disable', '0', 'admin', NOW(), '', '通用状态：正常/停用'),
(2, '用户性别',     'sys_user_sex',       '0', 'admin', NOW(), '', '性别：男/女/未知'),
(3, '菜单类型',     'sys_menu_type',      '0', 'admin', NOW(), '', '菜单类型：目录/菜单/按钮'),
(4, '系统状态',     'sys_common_status',  '0', 'admin', NOW(), '', '系统状态：成功/失败');

-- ----------------------------
-- 字典数据
-- ----------------------------
INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`, `remark`) VALUES
-- sys_normal_disable
(1,  1, '正常', '0', 'sys_normal_disable', '', 'success', 'Y', '0', 'admin', NOW(), '', ''),
(2,  2, '停用', '1', 'sys_normal_disable', '', 'danger',  'N', '0', 'admin', NOW(), '', ''),

-- sys_user_sex
(10, 1, '男',   '0', 'sys_user_sex', '', '', 'Y', '0', 'admin', NOW(), '', ''),
(11, 2, '女',   '1', 'sys_user_sex', '', '', 'N', '0', 'admin', NOW(), '', ''),
(12, 3, '未知', '2', 'sys_user_sex', '', '', 'N', '0', 'admin', NOW(), '', ''),

-- sys_menu_type
(20, 1, '目录', 'M', 'sys_menu_type', '', 'primary', 'N', '0', 'admin', NOW(), '', ''),
(21, 2, '菜单', 'C', 'sys_menu_type', '', 'success', 'N', '0', 'admin', NOW(), '', ''),
(22, 3, '按钮', 'F', 'sys_menu_type', '', 'warning', 'N', '0', 'admin', NOW(), '', ''),

-- sys_common_status
(30, 1, '成功', '0', 'sys_common_status', '', 'success', 'Y', '0', 'admin', NOW(), '', ''),
(31, 2, '失败', '1', 'sys_common_status', '', 'danger',  'N', '0', 'admin', NOW(), '', '');
