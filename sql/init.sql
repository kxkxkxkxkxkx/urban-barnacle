-- =============================================
-- 分布式智慧社区医疗健康管理系统 - 数据库初始化脚本
-- =============================================

CREATE DATABASE IF NOT EXISTS `health_community` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `health_community`;

-- =============================================
-- 1. 系统用户表
-- =============================================
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(64) NOT NULL COMMENT '用户名',
    `password` VARCHAR(256) NOT NULL COMMENT '密码(BCrypt加密)',
    `real_name` VARCHAR(64) DEFAULT NULL COMMENT '真实姓名',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
    `avatar` VARCHAR(256) DEFAULT NULL COMMENT '头像URL',
    `status` TINYINT DEFAULT 1 COMMENT '状态 0-禁用 1-启用',
    `role_id` BIGINT DEFAULT NULL COMMENT '角色ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除 0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- =============================================
-- 2. 患者信息表
-- =============================================
DROP TABLE IF EXISTS `patient`;
CREATE TABLE `patient` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '患者ID',
    `name` VARCHAR(64) NOT NULL COMMENT '姓名',
    `gender` TINYINT DEFAULT NULL COMMENT '性别 0-女 1-男',
    `age` INT DEFAULT NULL COMMENT '年龄',
    `birth_date` DATE DEFAULT NULL COMMENT '出生日期',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `id_card` VARCHAR(18) DEFAULT NULL COMMENT '身份证号',
    `address` VARCHAR(256) DEFAULT NULL COMMENT '住址',
    `blood_type` VARCHAR(8) DEFAULT NULL COMMENT '血型',
    `allergy_history` TEXT COMMENT '过敏史',
    `medical_history` TEXT COMMENT '既往病史',
    `community_id` VARCHAR(32) DEFAULT NULL COMMENT '所属社区ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '关联系统用户ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_community_id` (`community_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='患者信息表';

-- =============================================
-- 3. 医生信息表
-- =============================================
DROP TABLE IF EXISTS `doctor`;
CREATE TABLE `doctor` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '医生ID',
    `name` VARCHAR(64) NOT NULL COMMENT '姓名',
    `gender` TINYINT DEFAULT NULL COMMENT '性别',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `title` VARCHAR(32) DEFAULT NULL COMMENT '职称',
    `specialty` VARCHAR(128) DEFAULT NULL COMMENT '专长',
    `description` TEXT COMMENT '简介',
    `department_id` BIGINT DEFAULT NULL COMMENT '科室ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '关联用户ID',
    `community_id` VARCHAR(32) DEFAULT NULL COMMENT '所属社区ID',
    `status` TINYINT DEFAULT 1 COMMENT '状态 0-停诊 1-在诊',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_department_id` (`department_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医生信息表';

-- =============================================
-- 4. 科室表
-- =============================================
DROP TABLE IF EXISTS `department`;
CREATE TABLE `department` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '科室ID',
    `name` VARCHAR(64) NOT NULL COMMENT '科室名称',
    `description` TEXT COMMENT '科室描述',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `location` VARCHAR(128) DEFAULT NULL COMMENT '位置',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父科室ID',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='科室表';

-- =============================================
-- 5. 健康档案表
-- =============================================
DROP TABLE IF EXISTS `health_record`;
CREATE TABLE `health_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '档案ID',
    `patient_id` BIGINT NOT NULL COMMENT '患者ID',
    `doctor_id` BIGINT DEFAULT NULL COMMENT '医生ID',
    `diagnosis` TEXT COMMENT '诊断结果',
    `symptoms` TEXT COMMENT '症状描述',
    `treatment` TEXT COMMENT '治疗方案',
    `advice` TEXT COMMENT '医嘱建议',
    `check_report` TEXT COMMENT '检查报告(JSON)',
    `visit_date` DATE DEFAULT NULL COMMENT '就诊日期',
    `height` VARCHAR(16) DEFAULT NULL COMMENT '身高(cm)',
    `weight` VARCHAR(16) DEFAULT NULL COMMENT '体重(kg)',
    `blood_pressure` VARCHAR(32) DEFAULT NULL COMMENT '血压',
    `blood_sugar` VARCHAR(32) DEFAULT NULL COMMENT '血糖',
    `heart_rate` VARCHAR(16) DEFAULT NULL COMMENT '心率',
    `temperature` VARCHAR(16) DEFAULT NULL COMMENT '体温',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_patient_id` (`patient_id`),
    KEY `idx_doctor_id` (`doctor_id`),
    KEY `idx_visit_date` (`visit_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='健康档案表';

-- =============================================
-- 6. 预约挂号表
-- =============================================
DROP TABLE IF EXISTS `appointment`;
CREATE TABLE `appointment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '预约ID',
    `patient_id` BIGINT NOT NULL COMMENT '患者ID',
    `doctor_id` BIGINT NOT NULL COMMENT '医生ID',
    `department_id` BIGINT DEFAULT NULL COMMENT '科室ID',
    `appoint_date` DATE NOT NULL COMMENT '预约日期',
    `start_time` TIME DEFAULT NULL COMMENT '开始时间',
    `end_time` TIME DEFAULT NULL COMMENT '结束时间',
    `time_slot` TINYINT DEFAULT 1 COMMENT '时间段 1-上午 2-下午',
    `status` TINYINT DEFAULT 1 COMMENT '状态 0-已取消 1-已预约 2-已签到 3-已完成',
    `description` VARCHAR(256) DEFAULT NULL COMMENT '病情描述',
    `remark` VARCHAR(256) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_patient_id` (`patient_id`),
    KEY `idx_doctor_id` (`doctor_id`),
    KEY `idx_appoint_date` (`appoint_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约挂号表';

-- =============================================
-- 7. 药品表
-- =============================================
DROP TABLE IF EXISTS `medicine`;
CREATE TABLE `medicine` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '药品ID',
    `name` VARCHAR(128) NOT NULL COMMENT '药品名称',
    `code` VARCHAR(64) DEFAULT NULL COMMENT '药品编码',
    `category` VARCHAR(64) DEFAULT NULL COMMENT '药品分类',
    `specification` VARCHAR(64) DEFAULT NULL COMMENT '规格',
    `manufacturer` VARCHAR(128) DEFAULT NULL COMMENT '生产厂家',
    `price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '单价',
    `stock` INT DEFAULT 0 COMMENT '库存数量',
    `unit` VARCHAR(16) DEFAULT NULL COMMENT '单位',
    `description` TEXT COMMENT '药品描述',
    `efficacy` TEXT COMMENT '功效说明',
    `status` TINYINT DEFAULT 1 COMMENT '状态 0-下架 1-上架',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品表';

-- =============================================
-- 8. 处方表
-- =============================================
DROP TABLE IF EXISTS `prescription`;
CREATE TABLE `prescription` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '处方ID',
    `record_id` BIGINT DEFAULT NULL COMMENT '关联档案ID',
    `patient_id` BIGINT NOT NULL COMMENT '患者ID',
    `doctor_id` BIGINT NOT NULL COMMENT '医生ID',
    `medicine_id` BIGINT NOT NULL COMMENT '药品ID',
    `medicine_name` VARCHAR(128) DEFAULT NULL COMMENT '药品名称',
    `dosage` VARCHAR(64) DEFAULT NULL COMMENT '用量',
    `usage_method` VARCHAR(64) DEFAULT NULL COMMENT '用法',
    `frequency` VARCHAR(32) DEFAULT NULL COMMENT '频次',
    `days` INT DEFAULT 1 COMMENT '天数',
    `quantity` INT DEFAULT 0 COMMENT '数量',
    `remark` VARCHAR(256) DEFAULT NULL COMMENT '备注',
    `status` TINYINT DEFAULT 1 COMMENT '状态 0-已作废 1-有效',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_patient_id` (`patient_id`),
    KEY `idx_record_id` (`record_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='处方表';

-- =============================================
-- 9. 社区表
-- =============================================
DROP TABLE IF EXISTS `community`;
CREATE TABLE `community` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '社区ID',
    `name` VARCHAR(128) NOT NULL COMMENT '社区名称',
    `address` VARCHAR(256) DEFAULT NULL COMMENT '地址',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `admin_name` VARCHAR(64) DEFAULT NULL COMMENT '管理员姓名',
    `description` TEXT COMMENT '描述',
    `area` DOUBLE DEFAULT NULL COMMENT '面积(平方米)',
    `resident_count` INT DEFAULT 0 COMMENT '居民数量',
    `status` TINYINT DEFAULT 1 COMMENT '状态',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社区表';

-- =============================================
-- 10. 健康科普文章表
-- =============================================
DROP TABLE IF EXISTS `health_article`;
CREATE TABLE `health_article` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '文章ID',
    `title` VARCHAR(256) NOT NULL COMMENT '标题',
    `content` LONGTEXT COMMENT '内容',
    `summary` VARCHAR(512) DEFAULT NULL COMMENT '摘要',
    `cover_image` VARCHAR(256) DEFAULT NULL COMMENT '封面图片',
    `category` VARCHAR(32) DEFAULT 'health' COMMENT '分类: health-科普 notice-公告',
    `author_id` BIGINT DEFAULT NULL COMMENT '作者ID',
    `view_count` INT DEFAULT 0 COMMENT '浏览次数',
    `like_count` INT DEFAULT 0 COMMENT '点赞数',
    `status` TINYINT DEFAULT 1 COMMENT '状态 0-草稿 1-发布',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='健康科普文章表';

-- =============================================
-- 初始化测试数据
-- =============================================

-- 插入默认管理员 (密码: admin123)
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `phone`, `email`, `status`)
VALUES ('superadmin', '$2a$10$FqF2I14A8qi6Juw8C9sIveytYce8eBChIQEb3UiIqZPtw7OpSMtky', '系统管理员', '13800138000', 'admin@health.com', 1);

-- 插入默认医生账号 (密码: doctor123)
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `phone`, `email`, `status`)
VALUES ('doctor01', '$2a$10$FqF2I14A8qi6Juw8C9sIveytYce8eBChIQEb3UiIqZPtw7OpSMtky', '张医生', '13800138001', 'doctor01@health.com', 1);

-- 插入科室
INSERT INTO `department` (`name`, `description`, `phone`, `location`, `sort`) VALUES
('内科', '内科疾病诊疗', '010-1001', '门诊楼2层', 1),
('外科', '外科手术及治疗', '010-1002', '门诊楼3层', 2),
('儿科', '儿童疾病诊疗', '010-1003', '门诊楼1层', 3),
('妇产科', '妇产科疾病诊疗', '010-1004', '门诊楼4层', 4),
('中医科', '中医药诊疗', '010-1005', '门诊楼5层', 5),
('口腔科', '口腔疾病诊疗', '010-1006', '门诊楼2层', 6);

-- 插入医生
INSERT INTO `doctor` (`name`, `gender`, `phone`, `title`, `specialty`, `department_id`, `status`) VALUES
('张伟', 1, '13800138001', '主任医师', '心内科疾病诊疗', 1, 1),
('李芳', 0, '13800138002', '副主任医师', '儿科常见病', 3, 1);

-- 插入社区
INSERT INTO `community` (`name`, `address`, `phone`, `admin_name`, `description`, `resident_count`) VALUES
('阳光社区', '北京市海淀区阳光路100号', '010-2001', '王管理', '阳光社区卫生服务站', 5000),
('翠园社区', '北京市朝阳区翠园路200号', '010-2002', '刘管理', '翠园社区卫生服务中心', 8000);

-- 插入药品
INSERT INTO `medicine` (`name`, `code`, `category`, `specification`, `manufacturer`, `price`, `stock`, `unit`, `efficacy`) VALUES
('阿莫西林胶囊', 'AMX-001', '抗生素', '0.25g*24粒', '华北制药', 12.50, 1000, '盒', '用于敏感菌所致的感染'),
('布洛芬缓释胶囊', 'BLF-001', '解热镇痛', '0.3g*20粒', '中美史克', 18.00, 500, '盒', '缓解头痛/牙痛/关节痛'),
('维生素C片', 'VSC-001', '维生素', '100mg*100片', '东北制药', 8.50, 2000, '瓶', '增强免疫力');

-- 插入健康科普文章
INSERT INTO `health_article` (`title`, `content`, `summary`, `category`, `status`) VALUES
('夏季防暑降温小常识', '夏季高温天气，大家要注意防暑降温...', '夏季防暑降温的实用建议', 'health', 1),
('高血压患者日常注意事项', '高血压是一种常见慢性病...', '高血压患者的饮食与生活建议', 'health', 1),
('关于开展社区义诊活动的通知', '本月15日将在阳光社区开展免费义诊...', '社区义诊活动通知', 'notice', 1);
