CREATE DATABASE IF NOT EXISTS zhongchou DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE zhongchou;

CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码哈希',
    nickname VARCHAR(50) NOT NULL COMMENT '昵称',
    phone VARCHAR(20) NULL COMMENT '手机号',
    email VARCHAR(100) NULL COMMENT '邮箱',
    avatar_url VARCHAR(255) NULL COMMENT '头像',
    role VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色 USER/ADMIN',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态 ACTIVE/DISABLED',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT='用户表';

CREATE TABLE IF NOT EXISTS project_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT='项目分类表';

CREATE TABLE IF NOT EXISTS crowdfunding_project (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    creator_id BIGINT NOT NULL COMMENT '发起人ID',
    category_id BIGINT NULL COMMENT '分类ID',
    title VARCHAR(120) NOT NULL COMMENT '项目标题',
    summary VARCHAR(255) NOT NULL COMMENT '项目摘要',
    cover_url VARCHAR(255) NULL COMMENT '封面图',
    detail TEXT NULL COMMENT '项目详情',
    target_amount DECIMAL(12,2) NOT NULL COMMENT '目标金额',
    current_amount DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '已筹金额',
    supporter_count INT NOT NULL DEFAULT 0 COMMENT '支持人数',
    start_time DATETIME NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT' COMMENT '状态',
    reject_reason VARCHAR(255) NULL COMMENT '驳回原因',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_project_creator (creator_id),
    INDEX idx_project_status (status),
    INDEX idx_project_category (category_id)
) COMMENT='众筹项目表';

CREATE TABLE IF NOT EXISTS project_reward (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT NOT NULL COMMENT '项目ID',
    title VARCHAR(100) NOT NULL COMMENT '回报标题',
    description VARCHAR(500) NOT NULL COMMENT '回报说明',
    amount DECIMAL(12,2) NOT NULL COMMENT '支持金额',
    total_quantity INT NULL COMMENT '总数量，空表示不限量',
    remaining_quantity INT NULL COMMENT '剩余数量',
    delivery_time VARCHAR(100) NULL COMMENT '预计发货时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_reward_project (project_id)
) COMMENT='项目回报档位表';

CREATE TABLE IF NOT EXISTS support_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(40) NOT NULL UNIQUE COMMENT '订单号',
    user_id BIGINT NOT NULL COMMENT '支持用户ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    reward_id BIGINT NOT NULL COMMENT '回报档位ID',
    address_id BIGINT NULL COMMENT '收货地址ID',
    amount DECIMAL(12,2) NOT NULL COMMENT '订单金额',
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING_PAYMENT' COMMENT '订单状态',
    remark VARCHAR(255) NULL COMMENT '备注',
    paid_at DATETIME NULL COMMENT '支付时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_order_user (user_id),
    INDEX idx_order_project (project_id),
    INDEX idx_order_status (status)
) COMMENT='支持订单表';

CREATE TABLE IF NOT EXISTS payment_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    payment_no VARCHAR(40) NOT NULL UNIQUE COMMENT '支付流水号',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    channel VARCHAR(30) NOT NULL DEFAULT 'MOCK' COMMENT '支付渠道',
    amount DECIMAL(12,2) NOT NULL COMMENT '支付金额',
    status VARCHAR(30) NOT NULL DEFAULT 'WAITING' COMMENT '支付状态',
    paid_at DATETIME NULL COMMENT '支付完成时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_payment_order (order_id)
) COMMENT='支付记录表';

CREATE TABLE IF NOT EXISTS user_address (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    receiver_name VARCHAR(50) NOT NULL COMMENT '收货人',
    receiver_phone VARCHAR(20) NOT NULL COMMENT '收货电话',
    province VARCHAR(50) NOT NULL COMMENT '省',
    city VARCHAR(50) NOT NULL COMMENT '市',
    district VARCHAR(50) NOT NULL COMMENT '区县',
    detail_address VARCHAR(255) NOT NULL COMMENT '详细地址',
    is_default TINYINT NOT NULL DEFAULT 0 COMMENT '是否默认',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_address_user (user_id)
) COMMENT='用户地址表';

CREATE TABLE IF NOT EXISTS project_audit_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT NOT NULL COMMENT '项目ID',
    admin_id BIGINT NOT NULL COMMENT '管理员ID',
    result VARCHAR(20) NOT NULL COMMENT '审核结果 APPROVED/REJECTED',
    reason VARCHAR(255) NULL COMMENT '审核说明',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_audit_project (project_id)
) COMMENT='项目审核记录表';

CREATE TABLE IF NOT EXISTS project_update (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT NOT NULL COMMENT '项目ID',
    title VARCHAR(100) NOT NULL COMMENT '动态标题',
    content TEXT NOT NULL COMMENT '动态内容',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_update_project (project_id)
) COMMENT='项目动态表';

CREATE TABLE IF NOT EXISTS project_comment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT NOT NULL COMMENT '项目ID',
    user_id BIGINT NOT NULL COMMENT '评论人ID',
    parent_id BIGINT NULL COMMENT '父评论ID，null为顶级评论',
    reply_to_user_id BIGINT NULL COMMENT '被回复人ID',
    content VARCHAR(1000) NOT NULL COMMENT '评论内容',
    like_count INT NOT NULL DEFAULT 0 COMMENT '点赞数',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_comment_project (project_id),
    INDEX idx_comment_user (user_id),
    INDEX idx_comment_parent (parent_id)
) COMMENT='项目评论表';

CREATE TABLE IF NOT EXISTS comment_like (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    comment_id BIGINT NOT NULL COMMENT '评论ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_comment_user (comment_id, user_id),
    INDEX idx_like_user (user_id)
) COMMENT='评论点赞表';

INSERT INTO sys_user (username, password, nickname, role)
VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '管理员', 'ADMIN'),
('user', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '演示用户', 'USER');

INSERT INTO project_category (name, sort_order)
VALUES
('智能硬件', 10),
('生活家居', 20),
('文创设计', 30),
('数码配件', 40);

