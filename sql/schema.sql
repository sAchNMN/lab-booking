-- ============================================================
--  实验室设备预约系统 - 数据库脚本
--  数据库：lab_booking    字符集：utf8mb4
--  说明：两个后端（Spring Boot 版 / 原生 Servlet 版）共用这一套库表
--  执行方式：mysql -uroot -p < schema.sql
-- ============================================================

DROP DATABASE IF EXISTS lab_booking;
CREATE DATABASE lab_booking DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE lab_booking;

-- ------------------------------------------------------------
-- 1. 用户表
-- ------------------------------------------------------------
CREATE TABLE sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(50)  NOT NULL COMMENT '登录账号',
    password    VARCHAR(100) NOT NULL COMMENT 'BCrypt 密文',
    real_name   VARCHAR(50)  NOT NULL COMMENT '真实姓名',
    role        TINYINT      NOT NULL DEFAULT 0 COMMENT '0 学生 1 管理员',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
    student_no  VARCHAR(30)  DEFAULT NULL COMMENT '学号/工号',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1 正常 0 禁用',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '用户表';

-- ------------------------------------------------------------
-- 2. 设备分类
-- ------------------------------------------------------------
CREATE TABLE category (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    name        VARCHAR(50) NOT NULL COMMENT '分类名称',
    sort        INT         NOT NULL DEFAULT 0 COMMENT '排序号，越小越靠前',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '设备分类表';

-- ------------------------------------------------------------
-- 3. 设备表
-- ------------------------------------------------------------
CREATE TABLE device (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    code        VARCHAR(30)  NOT NULL COMMENT '设备编号',
    name        VARCHAR(100) NOT NULL COMMENT '设备名称',
    category_id BIGINT       NOT NULL COMMENT '所属分类',
    location    VARCHAR(100) DEFAULT NULL COMMENT '存放位置',
    status      TINYINT      NOT NULL DEFAULT 0 COMMENT '0 可预约 1 维修中 2 停用',
    description VARCHAR(500) DEFAULT NULL COMMENT '设备说明',
    image       VARCHAR(255) DEFAULT NULL COMMENT '图片地址',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_code (code),
    KEY idx_category (category_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '设备表';

-- ------------------------------------------------------------
-- 4. 预约单（核心表）
--    status: 0 待审批 1 已通过 2 已驳回 3 已取消 4 已完成
--    version: 乐观锁版本号，防止并发重复审批
-- ------------------------------------------------------------
CREATE TABLE booking (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    device_id    BIGINT      NOT NULL COMMENT '设备 id',
    user_id      BIGINT      NOT NULL COMMENT '申请人 id',
    start_time   DATETIME    NOT NULL COMMENT '开始时间',
    end_time     DATETIME    NOT NULL COMMENT '结束时间',
    purpose      VARCHAR(500) DEFAULT NULL COMMENT '使用用途',
    status       TINYINT     NOT NULL DEFAULT 0 COMMENT '0待审 1通过 2驳回 3取消 4完成',
    version      INT         NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
    audit_remark VARCHAR(255) DEFAULT NULL COMMENT '审批意见',
    create_time  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    -- 冲突检测的核心索引：按设备 + 状态 + 时间范围查询
    KEY idx_device_time (device_id, status, start_time, end_time),
    KEY idx_user (user_id),
    KEY idx_create_time (create_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '预约单表';

-- ------------------------------------------------------------
-- 5. 审批流水（每次状态变更落一条，保证可追溯）
-- ------------------------------------------------------------
CREATE TABLE approval_log (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    booking_id  BIGINT      NOT NULL COMMENT '预约单 id',
    operator_id BIGINT      NOT NULL COMMENT '操作人 id',
    action      VARCHAR(20) NOT NULL COMMENT 'SUBMIT/APPROVE/REJECT/CANCEL/FINISH',
    remark      VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_booking (booking_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '审批流水表';

-- ------------------------------------------------------------
-- 6. 评价（扩展功能）
-- ------------------------------------------------------------
CREATE TABLE review (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    booking_id  BIGINT       NOT NULL,
    user_id     BIGINT       NOT NULL,
    device_id   BIGINT       NOT NULL,
    score       TINYINT      NOT NULL DEFAULT 5 COMMENT '1-5 分',
    content     VARCHAR(500) DEFAULT NULL,
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_booking (booking_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '设备评价表';

-- ------------------------------------------------------------
-- 7. 公告（扩展功能）
-- ------------------------------------------------------------
CREATE TABLE notice (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    title       VARCHAR(100) NOT NULL,
    content     VARCHAR(1000) DEFAULT NULL,
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '系统公告表';

-- ============================================================
--  初始化数据
-- ============================================================

-- 密码统一为 123456，BCrypt 密文（已校验可正常登录）
INSERT INTO sys_user (id, username, password, real_name, role, phone, student_no, status) VALUES
(1, 'admin',   '$2a$10$Dn5GDDoYseaZz/RoyG55iuc6uM/6L67jmwGF0E9SfV4VS3b2vafRq', '系统管理员', 1, '13800000001', 'T2026001', 1),
(2, 'student', '$2a$10$Dn5GDDoYseaZz/RoyG55iuc6uM/6L67jmwGF0E9SfV4VS3b2vafRq', '张三',       0, '13800000002', '2023010101', 1),
(3, 'lisi',    '$2a$10$Dn5GDDoYseaZz/RoyG55iuc6uM/6L67jmwGF0E9SfV4VS3b2vafRq', '李四',       0, '13800000003', '2023010102', 1),
(4, 'wangwu',  '$2a$10$Dn5GDDoYseaZz/RoyG55iuc6uM/6L67jmwGF0E9SfV4VS3b2vafRq', '王五',       0, '13800000004', '2023010103', 1);

INSERT INTO category (id, name, sort) VALUES
(1, '电子仪器', 1),
(2, '光学仪器', 2),
(3, '计算机设备', 3),
(4, '机械加工设备', 4);

INSERT INTO device (id, code, name, category_id, location, status, description) VALUES
(1, 'LAB-OSC-001', '数字示波器',       1, '实验楼 A301', 0, '带宽 100MHz，双通道，配探头两套'),
(2, 'LAB-SIG-001', '信号发生器',       1, '实验楼 A301', 0, '支持正弦/方波/三角波，频率 0-20MHz'),
(3, 'LAB-MUL-001', '数字万用表',       1, '实验楼 A302', 0, '六位半精度，支持温湿度测量'),
(4, 'LAB-MIC-001', '光学显微镜',       2, '实验楼 B205', 0, '放大倍数 40X-1000X，含载玻片套装'),
(5, 'LAB-SPE-001', '分光光度计',       2, '实验楼 B206', 1, '波长范围 190-1100nm，维修中'),
(6, 'LAB-PC-001',  '图形工作站',       3, '机房 C101',   0, 'RTX 4090 / 64G 内存，用于深度学习实验'),
(7, 'LAB-PC-002',  '图形工作站',       3, '机房 C101',   0, 'RTX 4090 / 64G 内存，用于深度学习实验'),
(8, 'LAB-3DP-001', '3D 打印机',        4, '工程训练中心', 2, '停用待报废');

INSERT INTO booking (id, device_id, user_id, start_time, end_time, purpose, status, version, audit_remark, create_time) VALUES
(1, 1, 2, '2026-12-05 09:00:00', '2026-12-05 11:00:00', '电子技术实验课，小组 4 人', 0, 0, NULL, '2026-12-01 10:12:00'),
(2, 4, 3, '2026-12-06 14:00:00', '2026-12-06 16:00:00', '生物切片观察实验',         1, 1, '同意，请按时归还', '2026-12-01 15:30:00'),
(3, 6, 4, '2026-12-04 08:30:00', '2026-12-04 12:00:00', '深度学习课程设计训练',     2, 1, '该时段机房有统一课程安排，请改约', '2026-12-01 16:05:00'),
(4, 2, 2, '2026-12-08 13:00:00', '2026-12-08 15:00:00', '通信原理实验',             3, 1, NULL, '2026-12-02 09:20:00'),
(5, 3, 3, '2026-11-28 09:00:00', '2026-11-28 10:00:00', '电路测量实验',             4, 2, '已归还，设备完好', '2026-11-27 14:00:00');

INSERT INTO approval_log (booking_id, operator_id, action, remark, create_time) VALUES
(1, 2, 'SUBMIT',  '提交预约申请：数字示波器', '2026-12-01 10:12:00'),
(2, 3, 'SUBMIT',  '提交预约申请：光学显微镜', '2026-12-01 15:30:00'),
(2, 1, 'APPROVE', '同意，请按时归还',         '2026-12-01 16:00:00'),
(3, 4, 'SUBMIT',  '提交预约申请：图形工作站', '2026-12-01 16:05:00'),
(3, 1, 'REJECT',  '该时段机房有统一课程安排，请改约', '2026-12-01 17:20:00'),
(4, 2, 'SUBMIT',  '提交预约申请：信号发生器', '2026-12-02 09:20:00'),
(4, 2, 'CANCEL',  '用户取消预约',             '2026-12-02 09:40:00'),
(5, 3, 'SUBMIT',  '提交预约申请：数字万用表', '2026-11-27 14:00:00'),
(5, 1, 'APPROVE', '同意',                     '2026-11-27 15:00:00'),
(5, 1, 'FINISH',  '已归还，设备完好',         '2026-11-28 10:10:00');

INSERT INTO notice (title, content) VALUES
('设备预约须知', '请提前一天提交预约申请，使用完毕请按时归还并保持设备整洁。'),
('寒假期间实验室开放安排', '寒假期间实验楼 A 栋正常开放，B 栋仅工作日开放，请合理安排预约时间。');
