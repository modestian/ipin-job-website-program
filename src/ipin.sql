CREATE database ipin;
USE ipin;

-- 求职者账号表
DROP TABLE IF EXISTS `tb_applicant`;
CREATE TABLE `tb_applicant` (
  `applicant_id` INT PRIMARY KEY AUTO_INCREMENT,
  `name` VARCHAR(50) NOT NULL,
  `email` VARCHAR(50) NOT NULL UNIQUE,
  `password` VARCHAR(100) NOT NULL,
  `realname` VARCHAR(50) DEFAULT NULL,
  `state` ENUM('启用', '禁用') DEFAULT '启用'
);

-- 求职者个人信息表
DROP TABLE IF EXISTS `tb_applicant_profile`;
CREATE TABLE `tb_applicant_profile` (
  `profile_id` INT PRIMARY KEY AUTO_INCREMENT,
  `applicant_id` INT NOT NULL,
  `intended_position` VARCHAR(100) DEFAULT NULL,
  `expected_salary` VARCHAR(50) DEFAULT NULL,
  `preferred_city` VARCHAR(100) DEFAULT NULL,
  `employment_type` ENUM('全职', '实习', '兼职') DEFAULT NULL,
  `availability` ENUM('随时', '一周内', '两周内', '一个月内') DEFAULT NULL,
  `self_intro` TEXT DEFAULT NULL,
  `avatar` MEDIUMTEXT DEFAULT NULL,
  FOREIGN KEY (`applicant_id`) REFERENCES `tb_applicant`(`applicant_id`) ON DELETE CASCADE
);

-- 用户账号表(包括管理员和企业用户)
DROP TABLE IF EXISTS `tb_users`;
CREATE TABLE `tb_users` (
  `user_id` INT PRIMARY KEY AUTO_INCREMENT,
  `name` VARCHAR(50) NOT NULL,
  `email` VARCHAR(50) NOT NULL UNIQUE,
  `password` VARCHAR(100) NOT NULL,
  `realname` VARCHAR(50) DEFAULT NULL,
  `role` ENUM('管理员', '企业用户') NOT NULL COMMENT '用户角色',
  `state` ENUM('启用', '禁用') DEFAULT '启用' COMMENT '账号状态'
);

-- 企业信息表(与企业用户绑定)
DROP TABLE IF EXISTS `tb_company`;
CREATE TABLE `tb_company` (
  `company_id` INT PRIMARY KEY AUTO_INCREMENT,
  `user_id` INT NOT NULL, -- 外键指向tb_users, 即tb_users.role=2
  `name` VARCHAR(100) NOT NULL UNIQUE,
  `area` VARCHAR(100),
  `size` VARCHAR(50),
  `type` VARCHAR(50),
  `brief` TEXT,
  `company_img` MEDIUMTEXT DEFAULT NULL,
  `view_count` INT DEFAULT 0,
  FOREIGN KEY (`user_id`) REFERENCES `tb_users`(`user_id`) ON DELETE CASCADE
);

-- 职位表
DROP TABLE IF EXISTS `tb_job`;
CREATE TABLE `tb_job` (
  `job_id` INT PRIMARY KEY AUTO_INCREMENT,
  `company_id` INT NOT NULL,
  `name` VARCHAR(100) NOT NULL,
  `hiring_num` INT DEFAULT 1,
  `salary` VARCHAR(50),
  `location` VARCHAR(100),
  `description` TEXT,
  `deadline` DATE,
  `state` ENUM('开放', '关闭') DEFAULT '开放' COMMENT '职位状态',
  `type` VARCHAR(50) DEFAULT NULL,
  FOREIGN KEY (`company_id`) REFERENCES `tb_company`(`company_id`) ON DELETE CASCADE
);

-- 简历基本信息表
DROP TABLE IF EXISTS `tb_resume_basic`;
CREATE TABLE `tb_resume_basic` (
  `resume_id` INT PRIMARY KEY AUTO_INCREMENT,
  `applicant_id` INT NOT NULL,
  `realname` VARCHAR(50) NOT NULL,
  `gender` ENUM('男','女','其他') NOT NULL,
  `birthday` DATE,
  `current_location` VARCHAR(255),
  `resident_location` VARCHAR(255),
  `phone` VARCHAR(50),
  `email` VARCHAR(50),
  `intention` VARCHAR(100),
  `experience_summary` TEXT,
  `avatar` VARCHAR(255),
  `view_count` INT DEFAULT 0,
  FOREIGN KEY (`applicant_id`) REFERENCES `tb_applicant`(`applicant_id`) ON DELETE CASCADE
);

-- 求职申请表(防重复 + 状态)
DROP TABLE IF EXISTS `tb_jobapply`;
CREATE TABLE `tb_jobapply` (
  `apply_id` INT PRIMARY KEY AUTO_INCREMENT,
  `job_id` INT NOT NULL,
  `applicant_id` INT NOT NULL,
  `resume_id` INT NOT NULL,
  `apply_date` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `apply_state` INT DEFAULT 0, -- 0=待处理, 1=通过, 2=拒绝
  `is_active` BOOLEAN DEFAULT TRUE, -- 是否撤销
  `handle_date` TIMESTAMP NULL,
  `comment` VARCHAR(255),
  UNIQUE (`job_id`, `applicant_id`),
  FOREIGN KEY (`job_id`) REFERENCES `tb_job`(`job_id`) ON DELETE CASCADE,
  FOREIGN KEY (`applicant_id`) REFERENCES `tb_applicant`(`applicant_id`) ON DELETE CASCADE,
  FOREIGN KEY (`resume_id`) REFERENCES `tb_resume_basic`(`resume_id`) ON DELETE CASCADE
);

-- 简历·教育经历表
DROP TABLE IF EXISTS `tb_resume_education`;
CREATE TABLE `tb_resume_education` (
  `edu_id` INT PRIMARY KEY AUTO_INCREMENT,
  `resume_id` INT NOT NULL,
  `school` VARCHAR(100),
  `major` VARCHAR(100),
  `degree` VARCHAR(50),
  `start_date` DATE,
  `end_date` DATE,
  FOREIGN KEY (`resume_id`) REFERENCES `tb_resume_basic`(`resume_id`) ON DELETE CASCADE
);

-- 简历·项目/工作经历表
DROP TABLE IF EXISTS `tb_resume_experience`;
CREATE TABLE `tb_resume_experience` (
  `exp_id` INT PRIMARY KEY AUTO_INCREMENT,
  `resume_id` INT NOT NULL,
  `title` VARCHAR(100),
  `company` VARCHAR(100),
  `description` TEXT,
  `start_date` DATE,
  `end_date` DATE,
  FOREIGN KEY (`resume_id`) REFERENCES `tb_resume_basic`(`resume_id`) ON DELETE CASCADE
);

-- 简历·技能表
DROP TABLE IF EXISTS `tb_resume_skills`;
CREATE TABLE `tb_resume_skills` (
  `skill_id` INT PRIMARY KEY AUTO_INCREMENT,
  `resume_id` INT NOT NULL,
  `skill_name` VARCHAR(100),
  `level` VARCHAR(50),
  FOREIGN KEY (`resume_id`) REFERENCES `tb_resume_basic`(`resume_id`) ON DELETE CASCADE
);

-- 插入数据
-- tb_applicant 三条数据
INSERT INTO tb_applicant (name, email, password, realname, state) VALUES
('applicant1', 'applicant1@example.com', 'pass1', '张三', '启用'),
('applicant2', 'applicant2@example.com', 'pass2', '李四', '启用'),
('applicant3', 'applicant3@example.com', 'pass3', '王五', '禁用');

-- tb_applicant_profile 三条数据，关联上述 applicant_id 1~3
INSERT INTO tb_applicant_profile (applicant_id, intended_position, expected_salary, preferred_city, employment_type, availability, self_intro) VALUES
(1, '软件工程师', '15k-20k', '北京', '全职', '随时', '我是应届毕业生'),
(2, '测试工程师', '10k-12k', '上海', '实习', '一周内', '有测试经验'),
(3, '产品经理', '20k-25k', '广州', '兼职', '两周内', '5年产品经验');

-- tb_users 三条数据
INSERT INTO tb_users (name, email, password, realname, role, state) VALUES
('admin1', 'admin1@example.com', 'adminpass1', '管理员甲', '管理员', '启用'),
('companyUser1', 'company1@example.com', 'comppass1', '企业用户乙', '企业用户', '启用'),
('companyUser2', 'company2@example.com', 'comppass2', '企业用户丙', '企业用户', '禁用');

-- tb_company 三条数据，关联 tb_users 的 user_id 2,3,1（用户顺序插入，id通常从1开始）
INSERT INTO tb_company (user_id, name, area, size, type, brief, view_count) VALUES
(2, '公司A', '北京', '100-500人', '互联网', '一家互联网公司', 100),
(3, '公司B', '上海', '50-100人', '金融', '金融科技公司', 200),
(1, '公司C', '广州', '500-1000人', '制造业', '制造业公司', 50);

-- tb_job 三条数据，关联 tb_company 的 company_id 1~3
INSERT INTO tb_job (company_id, name, hiring_num, salary, location, description, deadline, state, type) VALUES
(1, 'Java开发工程师', 3, '15k-25k', '北京', '负责Java后端开发', '2025-12-31', '开放', '全职'),
(2, '测试工程师', 2, '10k-15k', '上海', '负责测试工作', '2025-11-30', '开放', '全职'),
(3, '产品经理', 1, '20k-30k', '广州', '负责产品规划与设计', '2025-10-31', '关闭', '兼职');

-- tb_resume_basic 三条数据，关联 tb_applicant 的 applicant_id 1~3
INSERT INTO tb_resume_basic (applicant_id, realname, gender, birthday, current_location, resident_location, phone, email, intention, experience_summary, avatar, view_count) VALUES
(1, '张三', '男', '1995-05-10', '北京', '北京', '13800000001', 'applicant1@example.com', 'Java开发', '三年Java开发经验', NULL, 10),
(2, '李四', '女', '1997-08-20', '上海', '江苏', '13900000002', 'applicant2@example.com', '软件测试', '两年测试经验', NULL, 5),
(3, '王五', '男', '1994-12-15', '广州', '广东', '13700000003', 'applicant3@example.com', '产品经理', '五年产品经验', NULL, 8);

-- tb_jobapply 三条数据，关联 tb_job 的 job_id 和 tb_applicant 的 applicant_id 和 tb_resume_basic 的 resume_id
INSERT INTO tb_jobapply (job_id, applicant_id, resume_id, apply_state, is_active, comment) VALUES
(1, 1, 1, 0, TRUE, '应聘Java工程师'),
(2, 2, 2, 1, TRUE, '应聘测试工程师'),
(3, 3, 3, 2, FALSE, '申请产品经理岗位，已被拒');

-- tb_resume_education 三条数据，关联 tb_resume_basic 的 resume_id 1~3
INSERT INTO tb_resume_education (resume_id, school, major, degree, start_date, end_date) VALUES
(1, '清华大学', '计算机科学与技术', '本科', '2013-09-01', '2017-07-01'),
(2, '上海交通大学', '软件工程', '硕士', '2015-09-01', '2017-07-01'),
(3, '中山大学', '管理学', '本科', '2010-09-01', '2014-07-01');

-- tb_resume_experience 三条数据，关联 tb_resume_basic 的 resume_id 1~3
INSERT INTO tb_resume_experience (resume_id, title, company, description, start_date, end_date) VALUES
(1, 'Java开发工程师', '百度', '负责后端系统开发', '2017-07-01', '2020-06-30'),
(2, '测试工程师', '腾讯', '负责自动化测试', '2017-08-01', '2019-12-31'),
(3, '产品经理', '阿里巴巴', '负责产品规划与设计', '2014-08-01', '2019-07-31');

-- tb_resume_skills 三条数据，关联 tb_resume_basic 的 resume_id 1~3
INSERT INTO tb_resume_skills (resume_id, skill_name, level) VALUES
(1, 'Java', '精通'),
(2, 'Selenium', '熟练'),
(3, '产品设计', '专家');