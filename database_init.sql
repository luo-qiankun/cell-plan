-- 创建数据库
CREATE DATABASE IF NOT EXISTS health_report_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE health_report_db;

-- 创建体检报告表
CREATE TABLE IF NOT EXISTS health_reports (
    id BIGINT PRIMARY KEY,
    original_filename VARCHAR(2000) NOT NULL COMMENT '原始文件名',
    file_id VARCHAR(255) NOT NULL COMMENT '文件ID（AI服务返回的文件ID）',
    report_file_name VARCHAR(500) COMMENT '生成的报告文件名',
    name VARCHAR(100) COMMENT '姓名',
    gender VARCHAR(10) COMMENT '性别',
    age VARCHAR(20) COMMENT '年龄',
    height VARCHAR(20) COMMENT '身高',
    weight VARCHAR(20) COMMENT '体重',
    blood_pressure VARCHAR(50) COMMENT '血压',
    contact VARCHAR(100) COMMENT '联系方式',
    address VARCHAR(200) COMMENT '地址',
    examination_date VARCHAR(50) COMMENT '检查日期',
    markdown_content LONGTEXT COMMENT 'Markdown格式的分析结果',
    non_intervention_consequences LONGTEXT COMMENT '不干预的后果（AI分析返回）',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_name (name),
    INDEX idx_created_at (created_at),
    INDEX idx_file_id (file_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='体检报告表';

-- 插入一些示例数据（可选）
INSERT INTO health_reports (
    original_filename, file_id, report_file_name, name, gender, age, 
    height, weight, blood_pressure, contact, address, examination_date,
    markdown_content, non_intervention_consequences
) VALUES 
(
    '示例报告1.pdf', 'file_001', 'health_report_张三_20250101_120000.pdf',
    '张三', '男', '35', '175cm', '70kg', '120/80mmHg', 
    '13800138000', '北京市朝阳区', '2024-12-01',
    '## 体检分析结果\n\n### 血压分析\n血压正常，建议保持良好生活习惯\n\n### 血脂分析\n血脂略高，建议低脂饮食\n\n### 血糖分析\n血糖正常\n\n### 肝功能分析\n肝功能正常\n\n### 肾功能分析\n肾功能正常\n\n### 心电图分析\n心电图正常\n\n### 胸片分析\n胸片正常\n\n### 总体建议\n建议定期体检',
    NULL
),
(
    '示例报告2.pdf', 'file_002', 'health_report_李四_20250101_130000.pdf',
    '李四', '女', '28', '165cm', '55kg', '110/70mmHg',
    '13900139000', '上海市浦东新区', '2024-12-02',
    '## 体检分析结果\n\n### 血压分析\n血压偏低，注意营养补充\n\n### 血脂分析\n血脂正常\n\n### 血糖分析\n血糖正常\n\n### 肝功能分析\n肝功能正常\n\n### 肾功能分析\n肾功能正常\n\n### 心电图分析\n心电图正常\n\n### 胸片分析\n胸片正常\n\n### 总体建议\n整体健康状况良好',
    NULL
);

-- 创建文件信息表（用于 MinIO 文件管理）
CREATE TABLE IF NOT EXISTS file_info (
    id BIGINT PRIMARY KEY,
    original_filename VARCHAR(255) NOT NULL COMMENT '原始文件名',
    object_name VARCHAR(500) NOT NULL UNIQUE COMMENT 'MinIO 中的对象名称（路径）',
    bucket_name VARCHAR(100) NOT NULL COMMENT '存储桶名称',
    file_size BIGINT COMMENT '文件大小（字节）',
    content_type VARCHAR(100) COMMENT '文件类型（MIME类型）',
    description VARCHAR(500) COMMENT '文件描述或备注',
    business_id VARCHAR(100) COMMENT '业务ID（用于关联其他业务实体，可为空）',
    is_processed BIT DEFAULT 0 COMMENT '是否已处理（0-未处理，1-已处理，兼容旧逻辑）',
    process_status TINYINT DEFAULT 0 COMMENT '处理状态（0-未处理，1-待处理，2-已处理）',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_object_name (object_name),
    INDEX idx_bucket_name (bucket_name),
    INDEX idx_original_filename (original_filename),
    INDEX idx_business_id (business_id),
    INDEX idx_is_processed (is_processed),
    INDEX idx_process_status (process_status),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文件信息表';

-- 创建用户基础表
CREATE TABLE IF NOT EXISTS `user` (
    id BIGINT NOT NULL COMMENT '主键',
    crm_id VARCHAR(100) NOT NULL COMMENT 'CRM唯一id',
    username VARCHAR(50) DEFAULT NULL COMMENT '登录账号',
    password_hash CHAR(60) DEFAULT NULL COMMENT '密码',
    email VARCHAR(100) DEFAULT NULL COMMENT '邮箱（可选）',
    mobile VARCHAR(20) DEFAULT NULL COMMENT '手机号（可选）',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_crm_id (crm_id),
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_email (email),
    UNIQUE KEY uk_mobile (mobile),
    INDEX idx_crm_id (crm_id),
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_mobile (mobile)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户基础表';

-- 创建健康体检结果表
CREATE TABLE IF NOT EXISTS `health_check` (
    `id` BIGINT NOT NULL COMMENT '主键',
    `user_id` BIGINT NOT NULL COMMENT '用户id',
    `height` VARCHAR(200) DEFAULT NULL COMMENT '身高',
    `weight` VARCHAR(200) DEFAULT NULL COMMENT '体重',
    `bmi` VARCHAR(200) DEFAULT NULL COMMENT '身体质量指数',
    `systolic_bp` VARCHAR(200) DEFAULT NULL COMMENT '收缩压',
    `diastolic_bp` VARCHAR(200) DEFAULT NULL COMMENT '舒张压',
    `pulse` VARCHAR(200) DEFAULT NULL COMMENT '脉搏',
    `wbc` VARCHAR(200) DEFAULT NULL COMMENT '白细胞计数',
    `rbc` VARCHAR(200) DEFAULT NULL COMMENT '红细胞计数',
    `hgb` VARCHAR(200) DEFAULT NULL COMMENT '血红蛋白',
    `plt` VARCHAR(200) DEFAULT NULL COMMENT '血小板计数',
    `hct` VARCHAR(200) DEFAULT NULL COMMENT '红细胞压积',
    `proteinuria` VARCHAR(200) DEFAULT NULL COMMENT '尿蛋白',
    `glucose_in_urine` VARCHAR(200) DEFAULT NULL COMMENT '尿糖',
    `occult_blood_urine` VARCHAR(200) DEFAULT NULL COMMENT '尿潜血',
    `ketone_bodies` VARCHAR(200) DEFAULT NULL COMMENT '尿酮体',
    `alt` VARCHAR(200) DEFAULT NULL COMMENT '谷丙转氨酶',
    `ast` VARCHAR(200) DEFAULT NULL COMMENT '谷草转氨酶',
    `tbil` VARCHAR(200) DEFAULT NULL COMMENT '总胆红素',
    `alb` VARCHAR(200) DEFAULT NULL COMMENT '白蛋白',
    `tp` VARCHAR(200) DEFAULT NULL COMMENT '总蛋白',
    `crea` VARCHAR(200) DEFAULT NULL COMMENT '血肌酐',
    `bun` VARCHAR(200) DEFAULT NULL COMMENT '尿素氮',
    `ua` VARCHAR(200) DEFAULT NULL COMMENT '尿酸',
    `tc` VARCHAR(200) DEFAULT NULL COMMENT '总胆固醇',
    `tg` VARCHAR(200) DEFAULT NULL COMMENT '甘油三酯',
    `hdl_c` VARCHAR(200) DEFAULT NULL COMMENT '高密度脂蛋白',
    `ldl_c` VARCHAR(200) DEFAULT NULL COMMENT '低密度脂蛋白',
    `fpg` VARCHAR(200) DEFAULT NULL COMMENT '空腹血糖',
    `hba1c` VARCHAR(200) DEFAULT NULL COMMENT '糖化血红蛋白',
    `ecg` TEXT COMMENT '心电图结果描述',
    `thyroid_us` TEXT COMMENT '甲状腺超声描述',
    `abdomen_us` TEXT COMMENT '腹部超声描述',
    `echo` TEXT COMMENT '心脏超声描述',
    `carotid_us` TEXT COMMENT '颈动脉超声描述',
    `chest_ct` TEXT COMMENT '胸部CT描述',
    `afp` VARCHAR(200) DEFAULT NULL COMMENT '甲胎蛋白',
    `cea` VARCHAR(200) DEFAULT NULL COMMENT '癌胚抗原',
    `psa` VARCHAR(200) DEFAULT NULL COMMENT '前列腺特异抗原',
    `ca125` VARCHAR(200) DEFAULT NULL COMMENT 'CA125结果',
    `ca19_9` VARCHAR(200) DEFAULT NULL COMMENT 'CA19-9',
    `tct` VARCHAR(200) DEFAULT NULL COMMENT '宫颈TCT检测结果',
    `hpv` VARCHAR(200) DEFAULT NULL COMMENT 'HPV检测结果',
    `t4` VARCHAR(200) DEFAULT NULL COMMENT '甲状腺素',
    `ft4` VARCHAR(200) DEFAULT NULL COMMENT '游离甲状腺素',
    `t3` VARCHAR(200) DEFAULT NULL COMMENT '三碘甲状腺原氨酸',
    `ft3` VARCHAR(200) DEFAULT NULL COMMENT '游离三碘甲状腺原氨酸',
    `tsh` VARCHAR(200) DEFAULT NULL COMMENT '促甲状腺激素',
    `tpo_ab` VARCHAR(200) DEFAULT NULL COMMENT '甲状腺过氧化物酶抗体',
    `tg_ab` VARCHAR(200) DEFAULT NULL COMMENT '甲状腺球蛋白抗体',
    `hcy` VARCHAR(200) DEFAULT NULL COMMENT '血同型半胱氨酸',
    `ddm` VARCHAR(200) DEFAULT NULL COMMENT 'D-二聚体',
    `lpa` VARCHAR(200) DEFAULT NULL COMMENT '脂蛋白a',
    `hbs_ag` VARCHAR(200) DEFAULT NULL COMMENT '乙肝表面抗原',
    `hbs_ab` VARCHAR(200) DEFAULT NULL COMMENT '乙肝表面抗体',
    `hbe_ag` VARCHAR(200) DEFAULT NULL COMMENT '乙肝e抗原',
    `hbe_ab` VARCHAR(200) DEFAULT NULL COMMENT '乙肝e抗体',
    `hbc_ab` VARCHAR(200) DEFAULT NULL COMMENT '乙肝核心抗体',
    `hcv_ab` VARCHAR(200) DEFAULT NULL COMMENT '丙肝抗体',
    `hiv_ab` VARCHAR(200) DEFAULT NULL COMMENT '艾滋病抗体',
    `tp_ab` VARCHAR(200) DEFAULT NULL COMMENT '梅毒抗体',
    `iga` VARCHAR(200) DEFAULT NULL COMMENT '免疫球蛋白A',
    `igg` VARCHAR(200) DEFAULT NULL COMMENT '免疫球蛋白G',
    `igm` VARCHAR(200) DEFAULT NULL COMMENT '免疫球蛋白M',
    `c3` VARCHAR(200) DEFAULT NULL COMMENT '补体C3',
    `c4` VARCHAR(200) DEFAULT NULL COMMENT '补体C4',
    `crp` VARCHAR(200) DEFAULT NULL COMMENT 'C反应蛋白',
    `esr` VARCHAR(200) DEFAULT NULL COMMENT '红细胞沉降率',
    `pct` VARCHAR(200) DEFAULT NULL COMMENT '降钙素原',
    `aso` VARCHAR(200) DEFAULT NULL COMMENT '抗链球菌溶血素O',
    `fer` VARCHAR(200) DEFAULT NULL COMMENT '铁蛋白',
    `report_time` VARCHAR(200) DEFAULT NULL COMMENT '体检报告日期',
    `ai_analyzed` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否已进行AI分析（0-否，1-是）',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX idx_user_id (`user_id`),
    INDEX idx_report_time (`report_time`),
    INDEX idx_created_at (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='健康体检结果表';

-- 创建细胞方案表
CREATE TABLE IF NOT EXISTS `cell_plan` (
    `id` BIGINT NOT NULL COMMENT '主键（雪花ID）',
    `user_id` BIGINT NOT NULL COMMENT '用户id',
    `requirement_list_id` VARCHAR(255) DEFAULT NULL COMMENT '需求清单id',
    `prescription_time` DATETIME NOT NULL COMMENT '方案开具时间',
    `plan_details` TEXT COMMENT '方案详情',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY uk_requirement_list_id (`requirement_list_id`),
    INDEX idx_user_id (`user_id`),
    INDEX idx_prescription_time (`prescription_time`),
    INDEX idx_created_at (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='细胞方案表';

-- 如果表已存在，添加requirement_list_id字段和唯一索引（用于已有数据库的迁移）
-- 注意：MySQL 不支持 IF NOT EXISTS，如果字段已存在会报错，需要手动检查
-- 执行前请先检查：SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'cell_plan' AND COLUMN_NAME = 'requirement_list_id';
-- 如果查询结果为空，再执行以下语句：

-- ALTER TABLE `cell_plan` 
-- ADD COLUMN `requirement_list_id` VARCHAR(255) DEFAULT NULL COMMENT '需求清单id';

-- ALTER TABLE `cell_plan` 
-- ADD UNIQUE INDEX uk_requirement_list_id (`requirement_list_id`);

-- 创建用户疾病类型中间表（如未由 JPA 自动创建）
CREATE TABLE IF NOT EXISTS `user_disease_type` (
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `disease_type` VARCHAR(50) NOT NULL COMMENT '疾病类型',
    INDEX idx_udt_user_id (`user_id`),
    INDEX idx_udt_disease_type (`disease_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户疾病类型中间表';

-- 创建用户顾问中间表（如未由 JPA 自动创建）
CREATE TABLE IF NOT EXISTS `user_advisor` (
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `advisor_id` BIGINT NOT NULL COMMENT '顾问ID',
    INDEX idx_ua_user_id (`user_id`),
    INDEX idx_ua_advisor_id (`advisor_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户顾问中间表';

-- 已有数据库迁移：为 user 表补充 role 字段索引（提升角色筛选性能）
-- 如果字段不存在，先添加字段：
-- ALTER TABLE `user` ADD COLUMN `role` VARCHAR(20) DEFAULT NULL COMMENT '角色';
-- 添加索引（如果不存在）：
-- ALTER TABLE `user` ADD INDEX idx_role (`role`);

-- 已有数据库迁移：为 user_disease_type 中间表补充索引
-- ALTER TABLE `user_disease_type` ADD INDEX idx_udt_user_id (`user_id`);
-- ALTER TABLE `user_disease_type` ADD INDEX idx_udt_disease_type (`disease_type`);

-- 已有数据库迁移：为 user_advisor 中间表补充索引
-- ALTER TABLE `user_advisor` ADD INDEX idx_ua_user_id (`user_id`);
-- ALTER TABLE `user_advisor` ADD INDEX idx_ua_advisor_id (`advisor_id`);

-- 已有数据库迁移：health_check 表新增 ai_analyzed 字段
-- 如果字段不存在，执行以下语句：
ALTER TABLE `health_check`
    ADD COLUMN `ai_analyzed` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否已进行AI分析（0-否，1-是）'
    AFTER `report_time`;
-- 将已有数据全部设为未分析（否）
UPDATE `health_check` SET `ai_analyzed` = 0 WHERE `ai_analyzed` IS NULL;

-- 创建用户身体趋势AI分析结果表
CREATE TABLE IF NOT EXISTS `user_body_trend_analysis` (
    `id` BIGINT NOT NULL COMMENT '主键（雪花ID）',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `analysis_result` LONGTEXT NOT NULL COMMENT 'AI分析结果',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX idx_ubta_user_id (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户身体趋势AI分析结果表';
