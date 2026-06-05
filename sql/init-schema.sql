-- ============================================
-- 智慧社区服务管理平台 - 数据库初始化脚本
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS smart_community DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE smart_community;

-- ============================================
-- 1. 租户表 (t_tenant)
-- ============================================
CREATE TABLE t_tenant (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '租户ID',
    name        VARCHAR(100) NOT NULL COMMENT '社区名称',
    address     VARCHAR(255) COMMENT '社区地址',
    contact     VARCHAR(50) COMMENT '联系人',
    phone       VARCHAR(20) COMMENT '联系电话',
    status      TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB COMMENT '租户/社区表';

-- ============================================
-- 2. 用户表 (t_user)
-- ============================================
CREATE TABLE t_user (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    tenant_id   BIGINT NOT NULL COMMENT '租户ID',
    username    VARCHAR(50) NOT NULL COMMENT '用户名',
    password    VARCHAR(100) NOT NULL COMMENT '密码(BCrypt)',
    real_name   VARCHAR(50) COMMENT '真实姓名',
    phone       VARCHAR(20) NOT NULL COMMENT '手机号',
    avatar      VARCHAR(255) COMMENT '头像URL',
    status      TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_phone (phone),
    KEY idx_tenant_id (tenant_id)
) ENGINE=InnoDB COMMENT '用户表';

-- ============================================
-- 3. 角色表 (t_role)
-- ============================================
CREATE TABLE t_role (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    tenant_id   BIGINT NOT NULL COMMENT '租户ID',
    role_key    VARCHAR(50) NOT NULL COMMENT '角色标识',
    role_name   VARCHAR(50) NOT NULL COMMENT '角色名称',
    description VARCHAR(200) COMMENT '描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_role_key (tenant_id, role_key)
) ENGINE=InnoDB COMMENT '角色表';

-- ============================================
-- 4. 用户角色关联表 (t_user_role)
-- ============================================
CREATE TABLE t_user_role (
    id      BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    UNIQUE KEY uk_user_role (user_id, role_id)
) ENGINE=InnoDB COMMENT '用户角色关联表';

-- ============================================
-- 5. 权限表 (t_permission)
-- ============================================
CREATE TABLE t_permission (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '权限ID',
    parent_id       BIGINT DEFAULT 0 COMMENT '父权限ID',
    permission_key  VARCHAR(100) NOT NULL COMMENT '权限标识',
    permission_name VARCHAR(50) NOT NULL COMMENT '权限名称',
    type            TINYINT COMMENT '类型：1-菜单 2-按钮 3-接口',
    path            VARCHAR(200) COMMENT '路由路径',
    sort_order      INT DEFAULT 0 COMMENT '排序',
    create_time     DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB COMMENT '权限表';

-- ============================================
-- 6. 角色权限关联表 (t_role_permission)
-- ============================================
CREATE TABLE t_role_permission (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    role_id       BIGINT NOT NULL COMMENT '角色ID',
    permission_id BIGINT NOT NULL COMMENT '权限ID',
    UNIQUE KEY uk_role_perm (role_id, permission_id)
) ENGINE=InnoDB COMMENT '角色权限关联表';

-- ============================================
-- 7. 报修工单表 (t_repair_order) ⭐
-- ============================================
CREATE TABLE t_repair_order (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '工单ID',
    tenant_id     BIGINT NOT NULL COMMENT '租户ID',
    order_no      VARCHAR(32) NOT NULL COMMENT '工单编号',
    user_id       BIGINT NOT NULL COMMENT '报修用户ID',
    category      VARCHAR(50) NOT NULL COMMENT '报修类别：水电/门窗/家电/其他',
    title         VARCHAR(100) NOT NULL COMMENT '报修标题',
    description   TEXT COMMENT '问题描述',
    images        VARCHAR(1000) COMMENT '图片URL(JSON数组)',
    address       VARCHAR(200) COMMENT '报修地址',
    status        TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-待接单 1-已接单 2-维修中 3-待验收 4-已完成 5-已评价',
    worker_id     BIGINT COMMENT '接单物业人员ID',
    accept_time   DATETIME COMMENT '接单时间',
    repair_time   DATETIME COMMENT '维修完成时间',
    complete_time DATETIME COMMENT '验收完成时间',
    rating        TINYINT COMMENT '评分：1-5星',
    comment       VARCHAR(500) COMMENT '评价内容',
    create_time   DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_tenant_id (tenant_id),
    KEY idx_user_id (user_id),
    KEY idx_worker_id (worker_id),
    KEY idx_status (status)
) ENGINE=InnoDB COMMENT '报修工单表';

-- ============================================
-- 8. 工单状态日志表 (t_repair_log)
-- ============================================
CREATE TABLE t_repair_log (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    order_id    BIGINT NOT NULL COMMENT '工单ID',
    tenant_id   BIGINT NOT NULL COMMENT '租户ID',
    from_status TINYINT COMMENT '原状态',
    to_status   TINYINT NOT NULL COMMENT '新状态',
    operator_id BIGINT NOT NULL COMMENT '操作人ID',
    remark      VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_order_id (order_id)
) ENGINE=InnoDB COMMENT '工单状态日志表';

-- ============================================
-- 9. 缴费账单表 (t_bill)
-- ============================================
CREATE TABLE t_bill (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '账单ID',
    tenant_id     BIGINT NOT NULL COMMENT '租户ID',
    bill_no       VARCHAR(32) NOT NULL COMMENT '账单编号',
    user_id       BIGINT NOT NULL COMMENT '用户ID',
    bill_type     VARCHAR(50) NOT NULL COMMENT '账单类型：物业费/水费/电费/燃气费',
    amount        DECIMAL(10,2) NOT NULL COMMENT '应缴金额',
    paid_amount   DECIMAL(10,2) DEFAULT 0 COMMENT '已缴金额',
    status        TINYINT DEFAULT 0 COMMENT '状态：0-未缴 1-已缴 2-部分缴纳',
    bill_month    VARCHAR(7) NOT NULL COMMENT '账单月份：2026-06',
    pay_time      DATETIME COMMENT '缴费时间',
    pay_method    VARCHAR(20) COMMENT '缴费方式',
    create_time   DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_bill_no (bill_no),
    KEY idx_tenant_id (tenant_id),
    KEY idx_user_id (user_id),
    KEY idx_bill_month (bill_month)
) ENGINE=InnoDB COMMENT '缴费账单表';

-- ============================================
-- 10. 公告表 (t_announcement)
-- ============================================
CREATE TABLE t_announcement (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '公告ID',
    tenant_id    BIGINT NOT NULL COMMENT '租户ID',
    title        VARCHAR(200) NOT NULL COMMENT '公告标题',
    content      TEXT NOT NULL COMMENT '公告内容',
    type         TINYINT NOT NULL COMMENT '类型：1-通知 2-活动 3-紧急',
    priority     TINYINT DEFAULT 0 COMMENT '优先级：0-普通 1-重要 2-紧急',
    publish_time DATETIME COMMENT '发布时间',
    expire_time  DATETIME COMMENT '过期时间',
    status       TINYINT DEFAULT 0 COMMENT '状态：0-草稿 1-已发布 2-已撤回',
    publisher_id BIGINT NOT NULL COMMENT '发布人ID',
    create_time  DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_tenant_id (tenant_id),
    KEY idx_status (status),
    KEY idx_publish_time (publish_time)
) ENGINE=InnoDB COMMENT '公告表';

-- ============================================
-- 11. 公告已读表 (t_announcement_read)
-- ============================================
CREATE TABLE t_announcement_read (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    announcement_id BIGINT NOT NULL COMMENT '公告ID',
    user_id         BIGINT NOT NULL COMMENT '用户ID',
    read_time       DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '阅读时间',
    UNIQUE KEY uk_announcement_user (announcement_id, user_id)
) ENGINE=InnoDB COMMENT '公告已读记录表';
