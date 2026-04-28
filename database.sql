-- 创建数据库
CREATE DATABASE IF NOT EXISTS gxjy_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE gxjy_management;

-- 院系表
CREATE TABLE IF NOT EXISTS department (
    dept_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '院系ID',
    dept_name VARCHAR(100) NOT NULL COMMENT '院系名称',
    dept_code VARCHAR(20) NOT NULL COMMENT '院系代码',
    dept_description VARCHAR(500) COMMENT '院系描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_dept_code (dept_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='院系表';

-- 专业表
CREATE TABLE IF NOT EXISTS major (
    major_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '专业ID',
    major_name VARCHAR(100) NOT NULL COMMENT '专业名称',
    major_code VARCHAR(20) NOT NULL COMMENT '专业代码',
    dept_id INT NOT NULL COMMENT '所属院系ID',
    major_description VARCHAR(500) COMMENT '专业描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_major_code (major_code),
    KEY idx_dept_id (dept_id),
    CONSTRAINT fk_major_dept FOREIGN KEY (dept_id) REFERENCES department(dept_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='专业表';

-- 用户角色表
CREATE TABLE IF NOT EXISTS user_role (
    role_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code VARCHAR(20) NOT NULL COMMENT '角色代码',
    role_description VARCHAR(200) COMMENT '角色描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色表';

-- 用户表（管理员、教师、学生通用）
CREATE TABLE IF NOT EXISTS users (
    user_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名（账号）',
    password VARCHAR(255) NOT NULL COMMENT '密码（加密）',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    gender TINYINT COMMENT '性别：1男，2女',
    phone VARCHAR(20) COMMENT '联系电话',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(255) COMMENT '头像路径',
    role_id INT NOT NULL COMMENT '角色ID',
    status TINYINT DEFAULT 1 COMMENT '状态：1正常，0禁用',
    last_login_time DATETIME COMMENT '最后登录时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_username (username),
    KEY idx_role_id (role_id),
    CONSTRAINT fk_user_role FOREIGN KEY (role_id) REFERENCES user_role(role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 学生扩展信息表
CREATE TABLE IF NOT EXISTS student (
    student_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '学生ID',
    user_id INT NOT NULL COMMENT '关联用户表ID',
    student_no VARCHAR(20) NOT NULL COMMENT '学号',
    major_id INT NOT NULL COMMENT '专业ID',
    class_name VARCHAR(50) COMMENT '班级',
    grade INT COMMENT '年级',
    enrollment_date DATE COMMENT '入学日期',
    address VARCHAR(255) COMMENT '家庭住址',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_student_no (student_no),
    KEY idx_user_id (user_id),
    KEY idx_major_id (major_id),
    CONSTRAINT fk_student_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_student_major FOREIGN KEY (major_id) REFERENCES major(major_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生扩展信息表';

-- 教师扩展信息表
CREATE TABLE IF NOT EXISTS teacher (
    teacher_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '教师ID',
    user_id INT NOT NULL COMMENT '关联用户表ID',
    teacher_no VARCHAR(20) NOT NULL COMMENT '工号',
    dept_id INT NOT NULL COMMENT '所属院系ID',
    title VARCHAR(50) COMMENT '职称',
    position VARCHAR(50) COMMENT '职务',
    degree VARCHAR(50) COMMENT '学历',
    research_direction VARCHAR(255) COMMENT '研究方向',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_teacher_no (teacher_no),
    KEY idx_user_id (user_id),
    KEY idx_dept_id (dept_id),
    CONSTRAINT fk_teacher_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_teacher_dept FOREIGN KEY (dept_id) REFERENCES department(dept_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教师扩展信息表';

-- 课程表
CREATE TABLE IF NOT EXISTS course (
    course_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '课程ID',
    course_name VARCHAR(100) NOT NULL COMMENT '课程名称',
    course_code VARCHAR(20) NOT NULL COMMENT '课程代码',
    teacher_id INT NOT NULL COMMENT '授课教师ID',
    credits INT NOT NULL COMMENT '学分',
    hours INT NOT NULL COMMENT '学时',
    max_students INT DEFAULT 50 COMMENT '最大选课人数',
    current_students INT DEFAULT 0 COMMENT '当前选课人数',
    course_time VARCHAR(100) COMMENT '上课时间（如：周一1-2节）',
    course_place VARCHAR(100) COMMENT '上课地点',
    course_description TEXT COMMENT '课程描述',
    semester VARCHAR(50) COMMENT '学期',
    status TINYINT DEFAULT 1 COMMENT '状态：1可选择，0已关闭',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_course_code (course_code),
    KEY idx_teacher_id (teacher_id),
    CONSTRAINT fk_course_teacher FOREIGN KEY (teacher_id) REFERENCES teacher(teacher_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';

-- 选课表
CREATE TABLE IF NOT EXISTS course_selection (
    selection_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '选课ID',
    student_id INT NOT NULL COMMENT '学生ID',
    course_id INT NOT NULL COMMENT '课程ID',
    selection_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '选课时间',
    status TINYINT DEFAULT 1 COMMENT '状态：1已选，0已退选',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_student_id (student_id),
    KEY idx_course_id (course_id),
    UNIQUE KEY uk_student_course (student_id, course_id),
    CONSTRAINT fk_selection_student FOREIGN KEY (student_id) REFERENCES student(student_id),
    CONSTRAINT fk_selection_course FOREIGN KEY (course_id) REFERENCES course(course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='选课表';

-- 成绩表
CREATE TABLE IF NOT EXISTS score (
    score_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '成绩ID',
    selection_id INT NOT NULL COMMENT '选课ID',
    student_id INT NOT NULL COMMENT '学生ID',
    course_id INT NOT NULL COMMENT '课程ID',
    usual_score DECIMAL(5,2) COMMENT '平时成绩',
    final_score DECIMAL(5,2) COMMENT '期末成绩',
    total_score DECIMAL(5,2) COMMENT '总评成绩',
    score_level VARCHAR(10) COMMENT '成绩等级（优秀、良好、中等、及格、不及格）',
    is_pass TINYINT COMMENT '是否及格：1是，0否',
    input_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '录入时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_student_id (student_id),
    KEY idx_course_id (course_id),
    KEY idx_selection_id (selection_id),
    CONSTRAINT fk_score_selection FOREIGN KEY (selection_id) REFERENCES course_selection(selection_id),
    CONSTRAINT fk_score_student FOREIGN KEY (student_id) REFERENCES student(student_id),
    CONSTRAINT fk_score_course FOREIGN KEY (course_id) REFERENCES course(course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩表';

-- 课程通知表
CREATE TABLE IF NOT EXISTS course_notice (
    notice_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '通知ID',
    course_id INT NOT NULL COMMENT '课程ID',
    teacher_id INT NOT NULL COMMENT '发布教师ID',
    title VARCHAR(200) NOT NULL COMMENT '通知标题',
    content TEXT NOT NULL COMMENT '通知内容',
    is_top TINYINT DEFAULT 0 COMMENT '是否置顶：1是，0否',
    status TINYINT DEFAULT 1 COMMENT '状态：1显示，0隐藏',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_course_id (course_id),
    KEY idx_teacher_id (teacher_id),
    CONSTRAINT fk_notice_course FOREIGN KEY (course_id) REFERENCES course(course_id),
    CONSTRAINT fk_notice_teacher FOREIGN KEY (teacher_id) REFERENCES teacher(teacher_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程通知表';

-- 教学资料表
CREATE TABLE IF NOT EXISTS teaching_material (
    material_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '资料ID',
    course_id INT NOT NULL COMMENT '课程ID',
    teacher_id INT NOT NULL COMMENT '上传教师ID',
    title VARCHAR(200) NOT NULL COMMENT '资料标题',
    description VARCHAR(500) COMMENT '资料描述',
    file_path VARCHAR(500) NOT NULL COMMENT '文件存储路径',
    file_name VARCHAR(200) NOT NULL COMMENT '原文件名',
    file_size BIGINT COMMENT '文件大小（字节）',
    file_type VARCHAR(50) COMMENT '文件类型',
    download_count INT DEFAULT 0 COMMENT '下载次数',
    status TINYINT DEFAULT 1 COMMENT '状态：1可用，0禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_course_id (course_id),
    KEY idx_teacher_id (teacher_id),
    CONSTRAINT fk_material_course FOREIGN KEY (course_id) REFERENCES course(course_id),
    CONSTRAINT fk_material_teacher FOREIGN KEY (teacher_id) REFERENCES teacher(teacher_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教学资料表';

-- 操作日志表
CREATE TABLE IF NOT EXISTS operation_log (
    log_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    user_id INT COMMENT '操作用户ID',
    username VARCHAR(50) COMMENT '操作用户名',
    operation VARCHAR(100) COMMENT '操作描述',
    method VARCHAR(200) COMMENT '执行方法',
    params TEXT COMMENT '请求参数',
    ip VARCHAR(50) COMMENT 'IP地址',
    status TINYINT DEFAULT 1 COMMENT '状态：1成功，0失败',
    error_msg TEXT COMMENT '错误信息',
    operation_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    KEY idx_user_id (user_id),
    KEY idx_operation_time (operation_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 数据备份表
CREATE TABLE IF NOT EXISTS data_backup (
    backup_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '备份ID',
    backup_name VARCHAR(200) COMMENT '备份名称',
    backup_path VARCHAR(500) COMMENT '备份文件路径',
    backup_size BIGINT COMMENT '备份大小',
    backup_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '备份时间',
    operator_id INT COMMENT '操作人ID',
    operator_name VARCHAR(50) COMMENT '操作人姓名',
    description VARCHAR(500) COMMENT '备份描述',
    KEY idx_backup_time (backup_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据备份表';

-- 初始化角色数据
INSERT INTO user_role (role_name, role_code, role_description) VALUES 
('管理员', 'ADMIN', '系统管理员，拥有最高权限'),
('教师', 'TEACHER', '教师角色，可管理课程、成绩等'),
('学生', 'STUDENT', '学生角色，可选课、查成绩等');

-- 初始化院系数据
INSERT INTO department (dept_name, dept_code, dept_description) VALUES 
('计算机科学与技术学院', 'CS', '计算机科学与技术相关专业'),
('电子工程学院', 'EE', '电子工程相关专业'),
('管理学院', 'MANAGEMENT', '管理类相关专业'),
('外国语学院', 'FOREIGN', '外国语相关专业');

-- 初始化专业数据
INSERT INTO major (major_name, major_code, dept_id, major_description) VALUES 
('计算机科学与技术', 'CS001', 1, '计算机科学与技术专业'),
('软件工程', 'CS002', 1, '软件工程专业'),
('电子信息工程', 'EE001', 2, '电子信息工程专业'),
('通信工程', 'EE002', 2, '通信工程专业'),
('工商管理', 'MG001', 3, '工商管理专业'),
('市场营销', 'MG002', 3, '市场营销专业');

-- 初始化管理员账号（密码：123456，BCrypt加密）
INSERT INTO users (username, password, real_name, gender, phone, email, role_id, status) VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '系统管理员', 1, '13800138000', 'admin@gxjy.edu', 1, 1);

-- 初始化教师账号
INSERT INTO users (username, password, real_name, gender, phone, email, role_id, status) VALUES 
('teacher1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '张老师', 1, '13800138001', 'zhang@gxjy.edu', 2, 1),
('teacher2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '李老师', 2, '13800138002', 'li@gxjy.edu', 2, 1);

-- 初始化学生账号
INSERT INTO users (username, password, real_name, gender, phone, email, role_id, status) VALUES 
('student1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '张三', 1, '13900139001', 'zhangsan@student.edu', 3, 1),
('student2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '李四', 2, '13900139002', 'lisi@student.edu', 3, 1);

-- 初始化教师扩展信息
INSERT INTO teacher (user_id, teacher_no, dept_id, title, position, degree, research_direction) VALUES 
(2, 'T001', 1, '教授', '系主任', '博士', '人工智能、机器学习'),
(3, 'T002', 1, '副教授', '教研室主任', '硕士', '软件工程、大数据');

-- 初始化学生扩展信息
INSERT INTO student (user_id, student_no, major_id, class_name, grade, enrollment_date) VALUES 
(4, 'S2021001', 1, '计科2101班', 2021, '2021-09-01'),
(5, 'S2021002', 2, '软件2101班', 2021, '2021-09-01');

-- 初始化课程数据
INSERT INTO course (course_name, course_code, teacher_id, credits, hours, max_students, course_time, course_place, course_description, semester) VALUES 
('数据结构与算法', 'CS101', 1, 4, 64, 50, '周一1-2节,周三3-4节', '教学楼A101', '本课程主要介绍数据结构的基本概念、常用数据结构及其算法实现。', '2023-2024学年第二学期'),
('Java程序设计', 'CS102', 2, 3, 48, 50, '周二5-6节,周四1-2节', '教学楼A102', '本课程介绍Java语言的基本语法、面向对象编程、异常处理、集合框架等内容。', '2023-2024学年第二学期'),
('数据库原理与应用', 'CS103', 1, 3, 48, 50, '周三5-6节,周五1-2节', '教学楼A103', '本课程介绍数据库系统的基本原理、关系数据库设计、SQL语言等内容。', '2023-2024学年第二学期');
