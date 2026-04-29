-- =====================================================
-- 企业级接口文档自动生成与测试平台 数据库设计
-- 数据库: api_platform
-- 字符集: utf8mb4
-- 作者: API Platform Team
-- 版本: 1.0.0
-- =====================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS api_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE api_platform;

-- -----------------------------------------------------
-- 1. 权限管理模块表
-- -----------------------------------------------------

-- 用户表
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(500) COMMENT '头像URL',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-正常',
    last_login_time DATETIME COMMENT '最后登录时间',
    last_login_ip VARCHAR(50) COMMENT '最后登录IP',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 角色表
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    description VARCHAR(200) COMMENT '角色描述',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    INDEX idx_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 权限表
DROP TABLE IF EXISTS sys_permission;
CREATE TABLE sys_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '权限ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父权限ID',
    permission_name VARCHAR(50) NOT NULL COMMENT '权限名称',
    permission_code VARCHAR(100) COMMENT '权限编码',
    permission_type TINYINT COMMENT '权限类型: 1-菜单, 2-按钮, 3-接口',
    path VARCHAR(200) COMMENT '路由路径',
    component VARCHAR(200) COMMENT '组件路径',
    icon VARCHAR(100) COMMENT '图标',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    INDEX idx_parent_id (parent_id),
    INDEX idx_permission_type (permission_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 用户角色关联表
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_role (user_id, role_id),
    INDEX idx_user_id (user_id),
    INDEX idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 角色权限关联表
DROP TABLE IF EXISTS sys_role_permission;
CREATE TABLE sys_role_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    permission_id BIGINT NOT NULL COMMENT '权限ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_role_permission (role_id, permission_id),
    INDEX idx_role_id (role_id),
    INDEX idx_permission_id (permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- -----------------------------------------------------
-- 2. 接口管理模块表
-- -----------------------------------------------------

-- 项目表
DROP TABLE IF EXISTS api_project;
CREATE TABLE api_project (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '项目ID',
    project_name VARCHAR(100) NOT NULL COMMENT '项目名称',
    project_code VARCHAR(50) NOT NULL UNIQUE COMMENT '项目编码',
    description VARCHAR(500) COMMENT '项目描述',
    base_url VARCHAR(200) COMMENT '基础URL',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-正常',
    owner_id BIGINT COMMENT '负责人ID',
    create_user_id BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    INDEX idx_project_code (project_code),
    INDEX idx_owner_id (owner_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目表';

-- 接口分组表
DROP TABLE IF EXISTS api_group;
CREATE TABLE api_group (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分组ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    group_name VARCHAR(100) NOT NULL COMMENT '分组名称',
    group_code VARCHAR(50) COMMENT '分组编码',
    description VARCHAR(500) COMMENT '分组描述',
    parent_id BIGINT DEFAULT 0 COMMENT '父分组ID',
    sort INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    INDEX idx_project_id (project_id),
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='接口分组表';

-- 接口信息表
DROP TABLE IF EXISTS api_info;
CREATE TABLE api_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '接口ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    group_id BIGINT COMMENT '分组ID',
    api_name VARCHAR(200) NOT NULL COMMENT '接口名称',
    api_method VARCHAR(10) NOT NULL COMMENT '请求方式: GET,POST,PUT,DELETE,PATCH',
    api_path VARCHAR(500) NOT NULL COMMENT '接口路径',
    description VARCHAR(1000) COMMENT '接口描述',
    request_header TEXT COMMENT '请求头(JSON格式)',
    request_params TEXT COMMENT '请求参数(JSON格式)',
    request_body TEXT COMMENT '请求体(JSON格式)',
    response_schema TEXT COMMENT '响应结构(JSON格式)',
    response_example TEXT COMMENT '响应示例(JSON格式)',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-正常, 2-待开发, 3-已废弃',
    version VARCHAR(20) DEFAULT '1.0.0' COMMENT '接口版本',
    tags VARCHAR(500) COMMENT '标签(逗号分隔)',
    create_user_id BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    INDEX idx_project_id (project_id),
    INDEX idx_group_id (group_id),
    INDEX idx_api_method (api_method),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='接口信息表';

-- -----------------------------------------------------
-- 3. 测试管理模块表
-- -----------------------------------------------------

-- 测试用例表
DROP TABLE IF EXISTS test_case;
CREATE TABLE test_case (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '测试用例ID',
    api_id BIGINT NOT NULL COMMENT '接口ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    case_name VARCHAR(200) NOT NULL COMMENT '用例名称',
    description VARCHAR(500) COMMENT '用例描述',
    request_header TEXT COMMENT '请求头(JSON)',
    request_params TEXT COMMENT '请求参数(JSON)',
    request_body TEXT COMMENT '请求体(JSON)',
    expected_status INT COMMENT '期望HTTP状态码',
    expected_response TEXT COMMENT '期望响应内容(JSON)',
    assert_rules TEXT COMMENT '断言规则(JSON)',
    priority TINYINT DEFAULT 2 COMMENT '优先级: 1-高, 2-中, 3-低',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    create_user_id BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    INDEX idx_api_id (api_id),
    INDEX idx_project_id (project_id),
    INDEX idx_priority (priority),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测试用例表';

-- 测试套件表
DROP TABLE IF EXISTS test_suite;
CREATE TABLE test_suite (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '测试套件ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    suite_name VARCHAR(200) NOT NULL COMMENT '套件名称',
    description VARCHAR(500) COMMENT '套件描述',
    case_ids TEXT COMMENT '用例ID列表(JSON数组)',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    create_user_id BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    INDEX idx_project_id (project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测试套件表';

-- 测试执行记录表
DROP TABLE IF EXISTS test_execution;
CREATE TABLE test_execution (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '执行记录ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    api_id BIGINT COMMENT '接口ID',
    case_id BIGINT COMMENT '用例ID',
    suite_id BIGINT COMMENT '套件ID',
    execution_type TINYINT COMMENT '执行类型: 1-单接口, 2-单测试用例, 3-测试套件',
    execution_status TINYINT COMMENT '执行状态: 0-失败, 1-成功, 2-部分成功',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    duration BIGINT COMMENT '执行时长(毫秒)',
    total_count INT COMMENT '总用例数',
    success_count INT COMMENT '成功数',
    fail_count INT COMMENT '失败数',
    error_message TEXT COMMENT '错误信息',
    request_data TEXT COMMENT '请求数据',
    response_data TEXT COMMENT '响应数据',
    create_user_id BIGINT COMMENT '执行人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_project_id (project_id),
    INDEX idx_api_id (api_id),
    INDEX idx_case_id (case_id),
    INDEX idx_execution_status (execution_status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测试执行记录表';

-- 测试报告表
DROP TABLE IF EXISTS test_report;
CREATE TABLE test_report (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '报告ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    report_name VARCHAR(200) NOT NULL COMMENT '报告名称',
    report_type TINYINT COMMENT '报告类型: 1-单接口测试, 2-测试套件, 3-定时任务',
    execution_id BIGINT COMMENT '执行记录ID',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    duration BIGINT COMMENT '执行时长(毫秒)',
    total_count INT DEFAULT 0 COMMENT '总用例数',
    success_count INT DEFAULT 0 COMMENT '成功数',
    fail_count INT DEFAULT 0 COMMENT '失败数',
    skip_count INT DEFAULT 0 COMMENT '跳过数',
    success_rate DECIMAL(5,2) DEFAULT 0.00 COMMENT '成功率(%)',
    report_data TEXT COMMENT '报告详情(JSON)',
    report_url VARCHAR(500) COMMENT '报告链接',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-生成失败, 1-生成成功',
    create_user_id BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_project_id (project_id),
    INDEX idx_execution_id (execution_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测试报告表';

-- -----------------------------------------------------
-- 4. 版本控制模块表
-- -----------------------------------------------------

-- 接口版本历史表
DROP TABLE IF EXISTS api_version_history;
CREATE TABLE api_version_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '版本历史ID',
    api_id BIGINT NOT NULL COMMENT '接口ID',
    version VARCHAR(20) NOT NULL COMMENT '版本号',
    version_name VARCHAR(100) COMMENT '版本名称',
    change_log TEXT COMMENT '变更日志',
    api_snapshot TEXT COMMENT '接口快照(JSON)',
    create_user_id BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_api_id (api_id),
    INDEX idx_version (version),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='接口版本历史表';

-- 项目环境配置表
DROP TABLE IF EXISTS project_environment;
CREATE TABLE project_environment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '环境配置ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    env_name VARCHAR(50) NOT NULL COMMENT '环境名称: dev, test, prod',
    env_code VARCHAR(50) NOT NULL COMMENT '环境编码',
    base_url VARCHAR(500) NOT NULL COMMENT '基础URL',
    headers TEXT COMMENT '环境全局请求头(JSON)',
    variables TEXT COMMENT '环境变量(JSON)',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    create_user_id BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    INDEX idx_project_id (project_id),
    INDEX idx_env_code (env_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目环境配置表';

-- -----------------------------------------------------
-- 5. 初始化数据
-- -----------------------------------------------------

-- 初始化角色
-- 注意：role_code 不包含 ROLE_ 前缀，会在代码中自动添加
INSERT INTO sys_role (id, role_name, role_code, description, sort, status) VALUES
(1, '超级管理员', 'SUPER_ADMIN', '拥有系统所有权限', 1, 1),
(2, '系统管理员', 'ADMIN', '拥有系统管理权限', 2, 1),
(3, '项目管理员', 'PROJECT_ADMIN', '拥有项目管理权限', 3, 1),
(4, '测试工程师', 'TEST_ENGINEER', '拥有接口测试权限', 4, 1),
(5, '普通用户', 'USER', '拥有基本查看权限', 5, 1);

-- 初始化用户(密码: admin123, 使用BCrypt加密)
INSERT INTO sys_user (id, username, password, email, phone, nickname, status) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', 'admin@apiplatform.com', '13800138000', '超级管理员', 1),
(2, 'tester', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', 'tester@apiplatform.com', '13800138001', '测试工程师', 1);

-- 初始化用户角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1),
(2, 4);

-- 初始化权限
INSERT INTO sys_permission (id, parent_id, permission_name, permission_code, permission_type, path, icon, sort, status) VALUES
-- 系统管理
(1, 0, '系统管理', 'system', 1, '/system', 'Setting', 1, 1),
(2, 1, '用户管理', 'system:user', 1, '/system/user', 'User', 1, 1),
(3, 1, '角色管理', 'system:role', 1, '/system/role', 'Team', 2, 1),
(4, 1, '权限管理', 'system:permission', 1, '/system/permission', 'Key', 3, 1),

-- 项目管理
(5, 0, '项目管理', 'project', 1, '/project', 'Folder', 2, 1),
(6, 5, '项目列表', 'project:list', 1, '/project/list', 'List', 1, 1),
(7, 5, '环境配置', 'project:environment', 1, '/project/environment', 'Global', 2, 1),

-- 接口管理
(8, 0, '接口管理', 'api', 1, '/api', 'Api', 3, 1),
(9, 8, '接口列表', 'api:list', 1, '/api/list', 'List', 1, 1),
(10, 8, '接口扫描', 'api:scan', 1, '/api/scan', 'Scan', 2, 1),
(11, 8, '版本管理', 'api:version', 1, '/api/version', 'History', 3, 1),

-- 测试管理
(12, 0, '测试管理', 'test', 1, '/test', 'Document', 4, 1),
(13, 12, '测试用例', 'test:case', 1, '/test/case', 'File', 1, 1),
(14, 12, '测试套件', 'test:suite', 1, '/test/suite', 'Collection', 2, 1),
(15, 12, '执行记录', 'test:execution', 1, '/test/execution', 'PlayCircle', 3, 1),
(16, 12, '测试报告', 'test:report', 1, '/test/report', 'Chart', 4, 1),

-- 在线调试
(17, 0, '在线调试', 'debug', 1, '/debug', 'Debug', 5, 1);

-- 按钮权限
INSERT INTO sys_permission (id, parent_id, permission_name, permission_code, permission_type, sort, status) VALUES
-- 用户管理按钮
(101, 2, '用户查询', 'system:user:query', 2, 1, 1),
(102, 2, '用户新增', 'system:user:add', 2, 2, 1),
(103, 2, '用户编辑', 'system:user:edit', 2, 3, 1),
(104, 2, '用户删除', 'system:user:delete', 2, 4, 1),
(105, 2, '用户分配角色', 'system:user:assign', 2, 5, 1),

-- 角色管理按钮
(201, 3, '角色查询', 'system:role:query', 2, 1, 1),
(202, 3, '角色新增', 'system:role:add', 2, 2, 1),
(203, 3, '角色编辑', 'system:role:edit', 2, 3, 1),
(204, 3, '角色删除', 'system:role:delete', 2, 4, 1),
(205, 3, '角色分配权限', 'system:role:assign', 2, 5, 1),

-- 项目管理按钮
(301, 6, '项目查询', 'project:list:query', 2, 1, 1),
(302, 6, '项目新增', 'project:list:add', 2, 2, 1),
(303, 6, '项目编辑', 'project:list:edit', 2, 3, 1),
(304, 6, '项目删除', 'project:list:delete', 2, 4, 1),

-- 接口管理按钮
(401, 9, '接口查询', 'api:list:query', 2, 1, 1),
(402, 9, '接口新增', 'api:list:add', 2, 2, 1),
(403, 9, '接口编辑', 'api:list:edit', 2, 3, 1),
(404, 9, '接口删除', 'api:list:delete', 2, 4, 1),
(405, 10, '接口扫描', 'api:scan:execute', 2, 1, 1),
(406, 11, '版本对比', 'api:version:compare', 2, 1, 1),
(407, 11, '版本回滚', 'api:version:rollback', 2, 2, 1),

-- 测试管理按钮
(501, 13, '用例查询', 'test:case:query', 2, 1, 1),
(502, 13, '用例新增', 'test:case:add', 2, 2, 1),
(503, 13, '用例编辑', 'test:case:edit', 2, 3, 1),
(504, 13, '用例删除', 'test:case:delete', 2, 4, 1),
(505, 13, '用例执行', 'test:case:run', 2, 5, 1),
(506, 16, '报告查询', 'test:report:query', 2, 1, 1),
(507, 16, '报告导出', 'test:report:export', 2, 2, 1),

-- 在线调试按钮
(601, 17, '发送请求', 'debug:send', 2, 1, 1),
(602, 17, '保存请求', 'debug:save', 2, 2, 1);

-- 初始化超级管理员角色权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, id FROM sys_permission;

-- 初始化测试工程师角色权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 4, id FROM sys_permission WHERE permission_type = 1;
