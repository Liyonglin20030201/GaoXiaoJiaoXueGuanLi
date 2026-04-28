-- 评教项目表（评分维度）
CREATE TABLE IF NOT EXISTS evaluation_item (
    item_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '评教项目ID',
    item_name VARCHAR(100) NOT NULL COMMENT '项目名称',
    item_description VARCHAR(500) COMMENT '项目描述',
    item_weight DECIMAL(3,2) DEFAULT 1.00 COMMENT '项目权重',
    item_type VARCHAR(20) DEFAULT 'SCORE' COMMENT '项目类型：SCORE评分, TEXT文字',
    max_score INT DEFAULT 100 COMMENT '最高分',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态：1启用，0禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评教项目表';

-- 评教主表
CREATE TABLE IF NOT EXISTS evaluation (
    evaluation_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '评教ID',
    student_id INT NOT NULL COMMENT '学生ID',
    course_id INT NOT NULL COMMENT '课程ID',
    teacher_id INT NOT NULL COMMENT '教师ID',
    evaluation_year INT COMMENT '学年',
    semester VARCHAR(20) COMMENT '学期',
    status TINYINT DEFAULT 0 COMMENT '状态：0未完成，1已完成',
    total_score DECIMAL(5,2) COMMENT '总评分',
    submit_time DATETIME COMMENT '提交时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_student_course (student_id, course_id),
    KEY idx_student_id (student_id),
    KEY idx_course_id (course_id),
    KEY idx_teacher_id (teacher_id),
    CONSTRAINT fk_eval_student FOREIGN KEY (student_id) REFERENCES student(student_id),
    CONSTRAINT fk_eval_course FOREIGN KEY (course_id) REFERENCES course(course_id),
    CONSTRAINT fk_eval_teacher FOREIGN KEY (teacher_id) REFERENCES teacher(teacher_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评教主表';

-- 评教结果明细表
CREATE TABLE IF NOT EXISTS evaluation_result (
    result_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '结果ID',
    evaluation_id INT NOT NULL COMMENT '评教ID',
    item_id INT NOT NULL COMMENT '评教项目ID',
    score INT COMMENT '评分',
    text_content TEXT COMMENT '文字反馈内容',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_evaluation_id (evaluation_id),
    KEY idx_item_id (item_id),
    CONSTRAINT fk_result_eval FOREIGN KEY (evaluation_id) REFERENCES evaluation(evaluation_id) ON DELETE CASCADE,
    CONSTRAINT fk_result_item FOREIGN KEY (item_id) REFERENCES evaluation_item(item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评教结果明细表';

-- 培养方案表
CREATE TABLE IF NOT EXISTS training_plan (
    plan_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '培养方案ID',
    major_id INT NOT NULL COMMENT '专业ID',
    plan_name VARCHAR(100) NOT NULL COMMENT '方案名称',
    total_credits INT DEFAULT 160 COMMENT '毕业总学分要求',
    compulsory_credits INT DEFAULT 100 COMMENT '必修学分要求',
    elective_credits INT DEFAULT 60 COMMENT '选修学分要求',
    start_year INT COMMENT '开始学年',
    status TINYINT DEFAULT 1 COMMENT '状态：1启用，0禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_major_id (major_id),
    CONSTRAINT fk_plan_major FOREIGN KEY (major_id) REFERENCES major(major_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='培养方案表';

-- 讨论区帖子表
CREATE TABLE IF NOT EXISTS discussion_post (
    post_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '帖子ID',
    course_id INT NOT NULL COMMENT '课程ID',
    user_id INT NOT NULL COMMENT '发帖用户ID',
    title VARCHAR(200) NOT NULL COMMENT '帖子标题',
    content TEXT NOT NULL COMMENT '帖子内容',
    is_top TINYINT DEFAULT 0 COMMENT '是否置顶：1是，0否',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    reply_count INT DEFAULT 0 COMMENT '回复次数',
    status TINYINT DEFAULT 1 COMMENT '状态：1显示，0隐藏',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_course_id (course_id),
    KEY idx_user_id (user_id),
    KEY idx_create_time (create_time),
    CONSTRAINT fk_post_course FOREIGN KEY (course_id) REFERENCES course(course_id),
    CONSTRAINT fk_post_user FOREIGN KEY (user_id) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='讨论区帖子表';

-- 讨论区回复表
CREATE TABLE IF NOT EXISTS discussion_reply (
    reply_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '回复ID',
    post_id INT NOT NULL COMMENT '帖子ID',
    user_id INT NOT NULL COMMENT '回复用户ID',
    parent_reply_id INT DEFAULT 0 COMMENT '父回复ID（0表示直接回复帖子）',
    content TEXT NOT NULL COMMENT '回复内容',
    status TINYINT DEFAULT 1 COMMENT '状态：1显示，0隐藏',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_post_id (post_id),
    KEY idx_user_id (user_id),
    KEY idx_parent_reply_id (parent_reply_id),
    CONSTRAINT fk_reply_post FOREIGN KEY (post_id) REFERENCES discussion_post(post_id) ON DELETE CASCADE,
    CONSTRAINT fk_reply_user FOREIGN KEY (user_id) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='讨论区回复表';

-- 讨论区附件表
CREATE TABLE IF NOT EXISTS discussion_attachment (
    attachment_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '附件ID',
    post_id INT COMMENT '帖子ID',
    reply_id INT COMMENT '回复ID',
    file_path VARCHAR(500) NOT NULL COMMENT '文件存储路径',
    file_name VARCHAR(200) NOT NULL COMMENT '原文件名',
    file_size BIGINT COMMENT '文件大小（字节）',
    file_type VARCHAR(50) COMMENT '文件类型',
    download_count INT DEFAULT 0 COMMENT '下载次数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    KEY idx_post_id (post_id),
    KEY idx_reply_id (reply_id),
    CONSTRAINT fk_attach_post FOREIGN KEY (post_id) REFERENCES discussion_post(post_id) ON DELETE CASCADE,
    CONSTRAINT fk_attach_reply FOREIGN KEY (reply_id) REFERENCES discussion_reply(reply_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='讨论区附件表';

-- 初始化评教项目数据
INSERT INTO evaluation_item (item_name, item_description, item_weight, item_type, max_score, sort_order) VALUES 
('教学态度', '教师的教学态度是否认真负责', 1.00, 'SCORE', 100, 1),
('授课内容', '授课内容是否清晰、有条理', 1.00, 'SCORE', 100, 2),
('教学方法', '教学方法是否灵活多样', 1.00, 'SCORE', 100, 3),
('师生互动', '课堂师生互动是否充分', 1.00, 'SCORE', 100, 4),
('作业批改', '作业批改是否及时认真', 1.00, 'SCORE', 100, 5),
('综合评价', '对本课程的整体评价', 1.00, 'SCORE', 100, 6),
('建议与意见', '对教师教学的建议或意见', 0.00, 'TEXT', 0, 7);

-- 初始化培养方案示例数据
INSERT INTO training_plan (major_id, plan_name, total_credits, compulsory_credits, elective_credits, start_year) VALUES 
(1, '计算机科学与技术2021级培养方案', 160, 100, 60, 2021),
(2, '软件工程2021级培养方案', 165, 105, 60, 2021);
