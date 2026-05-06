-- 学生信息管理系统 数据库初始化脚本
-- 设置字符集
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS student_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE student_db;

-- =====================================================
-- 用户表
-- =====================================================
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) COMMENT '昵称',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    avatar VARCHAR(255) COMMENT '头像',
    role VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色: ADMIN/USER',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- =====================================================
-- 班级表
-- =====================================================
CREATE TABLE IF NOT EXISTS class_info (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '班级ID',
    class_name VARCHAR(100) NOT NULL COMMENT '班级名称',
    major VARCHAR(100) COMMENT '专业',
    grade INT COMMENT '年级',
    counselor VARCHAR(50) COMMENT '辅导员',
    description TEXT COMMENT '班级描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_class_name (class_name),
    INDEX idx_grade (grade)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='班级表';

-- =====================================================
-- 学生表
-- =====================================================
CREATE TABLE IF NOT EXISTS student (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '学生ID',
    student_no VARCHAR(50) NOT NULL UNIQUE COMMENT '学号',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender VARCHAR(10) DEFAULT '男' COMMENT '性别',
    birth_date DATE COMMENT '出生日期',
    phone VARCHAR(20) COMMENT '联系电话',
    email VARCHAR(100) COMMENT '邮箱',
    address VARCHAR(255) COMMENT '家庭住址',
    class_id BIGINT COMMENT '班级ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_student_no (student_no),
    INDEX idx_class_id (class_id),
    INDEX idx_name (name),
    CONSTRAINT fk_student_class FOREIGN KEY (class_id) REFERENCES class_info(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学生表';

-- =====================================================
-- 课程表
-- =====================================================
CREATE TABLE IF NOT EXISTS course (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '课程ID',
    course_code VARCHAR(50) NOT NULL UNIQUE COMMENT '课程代码',
    course_name VARCHAR(100) NOT NULL COMMENT '课程名称',
    credit DECIMAL(3,1) DEFAULT 0 COMMENT '学分',
    hours INT DEFAULT 0 COMMENT '学时',
    teacher VARCHAR(50) COMMENT '授课教师',
    semester VARCHAR(50) COMMENT '学期',
    description TEXT COMMENT '课程描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_course_code (course_code),
    INDEX idx_course_name (course_name),
    INDEX idx_semester (semester)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='课程表';

-- =====================================================
-- 选课/成绩表
-- =====================================================
CREATE TABLE IF NOT EXISTS enrollment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '选课ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    course_id BIGINT NOT NULL COMMENT '课程ID',
    score DECIMAL(5,2) COMMENT '成绩',
    grade_level VARCHAR(20) COMMENT '等级: 优秀/良好/中等/及格/不及格',
    enroll_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '选课时间',
    score_time DATETIME COMMENT '成绩录入时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_student_course (student_id, course_id),
    INDEX idx_student_id (student_id),
    INDEX idx_course_id (course_id),
    CONSTRAINT fk_enrollment_student FOREIGN KEY (student_id) REFERENCES student(id) ON DELETE CASCADE,
    CONSTRAINT fk_enrollment_course FOREIGN KEY (course_id) REFERENCES course(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='选课成绩表';

-- =====================================================
-- 初始化数据
-- =====================================================

-- 管理员账户 (密码: 123456, BCrypt加密)
INSERT INTO sys_user (username, password, nickname, role, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '系统管理员', 'ADMIN', 1);

-- 初始化班级数据
INSERT INTO class_info (class_name, major, grade, counselor, description) VALUES
('计算机科学与技术2021级1班', '计算机科学与技术', 2021, '张老师', '计算机学院优秀班级'),
('软件工程2021级1班', '软件工程', 2021, '李老师', '软件学院重点班级'),
('信息安全2022级1班', '信息安全', 2022, '王老师', '网络安全方向'),
('人工智能2022级1班', '人工智能', 2022, '刘老师', 'AI技术研发方向'),
('数据科学2023级1班', '数据科学与大数据技术', 2023, '陈老师', '大数据分析方向');

-- 初始化学生数据
INSERT INTO student (student_no, name, gender, birth_date, phone, email, class_id) VALUES
('2021001001', '张三', '男', '2002-03-15', '13800138001', 'zhangsan@edu.cn', 1),
('2021001002', '李四', '女', '2002-05-20', '13800138002', 'lisi@edu.cn', 1),
('2021001003', '王五', '男', '2002-07-10', '13800138003', 'wangwu@edu.cn', 1),
('2021002001', '赵六', '女', '2002-09-25', '13800138004', 'zhaoliu@edu.cn', 2),
('2021002002', '孙七', '男', '2002-11-08', '13800138005', 'sunqi@edu.cn', 2),
('2022003001', '周八', '女', '2003-01-12', '13800138006', 'zhouba@edu.cn', 3),
('2022003002', '吴九', '男', '2003-04-18', '13800138007', 'wujiu@edu.cn', 3),
('2022004001', '郑十', '女', '2003-06-22', '13800138008', 'zhengshi@edu.cn', 4),
('2023005001', '刘一', '男', '2004-02-28', '13800138009', 'liuyi@edu.cn', 5),
('2023005002', '陈二', '女', '2004-08-15', '13800138010', 'chener@edu.cn', 5);

-- 初始化课程数据
INSERT INTO course (course_code, course_name, credit, hours, teacher, semester, description) VALUES
('CS101', '程序设计基础', 4.0, 64, '王教授', '2023-2024-1', 'C语言程序设计入门课程'),
('CS102', '数据结构', 4.0, 64, '李教授', '2023-2024-1', '数据结构与算法基础'),
('CS201', '操作系统', 3.5, 56, '张教授', '2023-2024-2', '操作系统原理与实践'),
('CS202', '计算机网络', 3.5, 56, '刘教授', '2023-2024-2', '计算机网络基础'),
('CS301', '数据库原理', 3.0, 48, '陈教授', '2024-2025-1', '数据库系统原理'),
('CS302', '软件工程', 3.0, 48, '赵教授', '2024-2025-1', '软件开发方法论'),
('AI101', '人工智能导论', 3.0, 48, '孙教授', '2024-2025-1', 'AI基础理论'),
('AI201', '机器学习', 4.0, 64, '周教授', '2024-2025-2', '机器学习算法与应用');

-- 初始化选课数据（含部分成绩）
INSERT INTO enrollment (student_id, course_id, score, grade_level, score_time) VALUES
(1, 1, 92.5, '优秀', NOW()),
(1, 2, 88.0, '良好', NOW()),
(1, 3, 85.5, '良好', NOW()),
(2, 1, 95.0, '优秀', NOW()),
(2, 2, 78.0, '中等', NOW()),
(3, 1, 72.5, '中等', NOW()),
(3, 2, 65.0, '及格', NOW()),
(4, 1, 88.5, '良好', NOW()),
(4, 4, 91.0, '优秀', NOW()),
(5, 2, 82.0, '良好', NOW()),
(6, 5, NULL, NULL, NULL),
(7, 5, NULL, NULL, NULL),
(8, 7, 89.0, '良好', NOW()),
(9, 7, NULL, NULL, NULL),
(10, 7, 94.5, '优秀', NOW());
