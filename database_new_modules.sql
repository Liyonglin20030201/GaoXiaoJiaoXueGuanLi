-- ============================================
-- 新增功能模块数据库表
-- 1. 教室资源管理
-- 2. 课堂考勤管理
-- 3. 系统操作日志（已存在）
-- ============================================

-- ============================================
-- 1. 教室资源管理
-- ============================================

-- 教室信息表
CREATE TABLE IF NOT EXISTS `classroom` (
    `classroom_id` INT(11) NOT NULL AUTO_INCREMENT COMMENT '教室ID',
    `classroom_no` VARCHAR(50) NOT NULL COMMENT '教室编号',
    `building` VARCHAR(100) DEFAULT NULL COMMENT '教学楼',
    `floor` VARCHAR(20) DEFAULT NULL COMMENT '楼层',
    `capacity` INT(11) NOT NULL DEFAULT 0 COMMENT '容量',
    `equipment_type` VARCHAR(100) DEFAULT NULL COMMENT '设备类型（MULTIMEDIA-多媒体，LAB-实验室，ORDINARY-普通）',
    `description` TEXT COMMENT '描述',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态：0-禁用，1-可用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`classroom_id`),
    UNIQUE KEY `uk_classroom_no` (`classroom_no`),
    KEY `idx_building` (`building`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教室信息表';

-- 教室排课/使用记录表
CREATE TABLE IF NOT EXISTS `classroom_schedule` (
    `schedule_id` INT(11) NOT NULL AUTO_INCREMENT COMMENT '排课记录ID',
    `classroom_id` INT(11) NOT NULL COMMENT '教室ID',
    `course_id` INT(11) NOT NULL COMMENT '课程ID',
    `teacher_id` INT(11) NOT NULL COMMENT '教师ID',
    `day_of_week` VARCHAR(20) NOT NULL COMMENT '星期几（MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY）',
    `start_section` VARCHAR(20) NOT NULL COMMENT '开始节次（1, 2, 3, 4, 5, 6, 7, 8, 9, 10）',
    `end_section` VARCHAR(20) NOT NULL COMMENT '结束节次',
    `start_date` DATE DEFAULT NULL COMMENT '开始日期',
    `end_date` DATE DEFAULT NULL COMMENT '结束日期',
    `weeks` VARCHAR(200) DEFAULT 'ALL' COMMENT '上课周次（逗号分隔，如：1,2,3,4,5 或 ALL）',
    `semester` VARCHAR(50) DEFAULT NULL COMMENT '学期',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态：0-无效，1-有效',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`schedule_id`),
    KEY `idx_classroom_id` (`classroom_id`),
    KEY `idx_course_id` (`course_id`),
    KEY `idx_teacher_id` (`teacher_id`),
    KEY `idx_day_of_week` (`day_of_week`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教室排课记录表';

-- ============================================
-- 2. 课堂考勤管理
-- ============================================

-- 考勤会话表（每次签到创建一个会话）
CREATE TABLE IF NOT EXISTS `attendance_session` (
    `session_id` INT(11) NOT NULL AUTO_INCREMENT COMMENT '会话ID',
    `course_id` INT(11) NOT NULL COMMENT '课程ID',
    `teacher_id` INT(11) NOT NULL COMMENT '教师ID',
    `session_type` VARCHAR(50) DEFAULT 'NORMAL' COMMENT '会话类型（NORMAL-正常签到，MAKEUP-补签）',
    `checkin_type` VARCHAR(50) NOT NULL COMMENT '签到类型（LOCATION-位置签到，MANUAL-手动标记，QRCODE-二维码签到）',
    `longitude` VARCHAR(50) DEFAULT NULL COMMENT '经度（教师位置）',
    `latitude` VARCHAR(50) DEFAULT NULL COMMENT '纬度（教师位置）',
    `range_meters` INT(11) DEFAULT 100 COMMENT '签到范围（米）',
    `start_time` DATETIME NOT NULL COMMENT '开始时间',
    `end_time` DATETIME DEFAULT NULL COMMENT '预计结束时间',
    `actual_end_time` DATETIME DEFAULT NULL COMMENT '实际结束时间',
    `qr_code` VARCHAR(100) DEFAULT NULL COMMENT '二维码标识（QRCODE签到时使用）',
    `total_count` INT(11) DEFAULT 0 COMMENT '总人数',
    `present_count` INT(11) DEFAULT 0 COMMENT '出勤人数',
    `absent_count` INT(11) DEFAULT 0 COMMENT '缺勤人数',
    `late_count` INT(11) DEFAULT 0 COMMENT '迟到人数',
    `leave_count` INT(11) DEFAULT 0 COMMENT '请假人数',
    `status` TINYINT(1) DEFAULT 0 COMMENT '状态：0-进行中，1-已结束',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`session_id`),
    KEY `idx_course_id` (`course_id`),
    KEY `idx_teacher_id` (`teacher_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤会话表';

-- 考勤记录表
CREATE TABLE IF NOT EXISTS `attendance_record` (
    `record_id` INT(11) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `session_id` INT(11) NOT NULL COMMENT '会话ID',
    `student_id` INT(11) NOT NULL COMMENT '学生ID',
    `course_id` INT(11) NOT NULL COMMENT '课程ID',
    `status` VARCHAR(20) NOT NULL COMMENT '状态（PRESENT-出勤，ABSENT-缺勤，LATE-迟到，LEAVE-请假）',
    `checkin_type` VARCHAR(50) DEFAULT NULL COMMENT '签到类型',
    `checkin_time` DATETIME DEFAULT NULL COMMENT '签到时间',
    `longitude` VARCHAR(50) DEFAULT NULL COMMENT '经度（学生位置）',
    `latitude` VARCHAR(50) DEFAULT NULL COMMENT '纬度（学生位置）',
    `distance` INT(11) DEFAULT NULL COMMENT '与教师位置的距离（米）',
    `device_info` VARCHAR(500) DEFAULT NULL COMMENT '设备信息',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `score_impact` DECIMAL(5,2) DEFAULT 0.00 COMMENT '对平时成绩的影响（加分/扣分）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`record_id`),
    UNIQUE KEY `uk_session_student` (`session_id`, `student_id`),
    KEY `idx_session_id` (`session_id`),
    KEY `idx_student_id` (`student_id`),
    KEY `idx_course_id` (`course_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤记录表';

-- ============================================
-- 3. 插入示例数据
-- ============================================

-- 插入示例教室
INSERT INTO `classroom` (`classroom_no`, `building`, `floor`, `capacity`, `equipment_type`, `description`, `status`) VALUES
('A101', '教学楼A', '1层', 60, 'MULTIMEDIA', '多媒体教室，配有投影仪、音响系统', 1),
('A102', '教学楼A', '1层', 80, 'MULTIMEDIA', '大型多媒体教室', 1),
('A201', '教学楼A', '2层', 50, 'ORDINARY', '普通教室', 1),
('B101', '教学楼B', '1层', 40, 'LAB', '计算机实验室，配有40台电脑', 1),
('B201', '教学楼B', '2层', 45, 'LAB', '物理实验室', 1),
('C101', '教学楼C', '1层', 120, 'MULTIMEDIA', '报告厅，配有专业音响和大屏幕', 1);

-- ============================================
-- 4. 系统操作日志表（如果不存在则创建）
-- ============================================

CREATE TABLE IF NOT EXISTS `operation_log` (
    `log_id` INT(11) NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `user_id` INT(11) DEFAULT NULL COMMENT '用户ID',
    `username` VARCHAR(50) DEFAULT NULL COMMENT '用户名',
    `operation` VARCHAR(200) DEFAULT NULL COMMENT '操作描述',
    `method` VARCHAR(100) DEFAULT NULL COMMENT '方法类型',
    `params` TEXT COMMENT '请求参数',
    `ip` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态：0-失败，1-成功',
    `error_msg` TEXT COMMENT '错误信息',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`log_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_username` (`username`),
    KEY `idx_operation` (`operation`),
    KEY `idx_method` (`method`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统操作日志表';
