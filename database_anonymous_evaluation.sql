-- ============================================
-- 评教功能匿名化改造
-- ============================================

-- 1. 创建评教追踪表（用于系统内部追踪学生评教状态）
-- 此表仅用于系统内部校验，不对外暴露
CREATE TABLE IF NOT EXISTS `evaluation_tracking` (
    `tracking_id` INT(11) NOT NULL AUTO_INCREMENT COMMENT '追踪记录ID',
    `student_id` INT(11) NOT NULL COMMENT '学生ID（仅用于系统内部校验）',
    `course_id` INT(11) NOT NULL COMMENT '课程ID',
    `teacher_id` INT(11) NOT NULL COMMENT '教师ID',
    `evaluation_id` INT(11) DEFAULT NULL COMMENT '评教记录ID（提交后关联）',
    `status` TINYINT(1) DEFAULT 0 COMMENT '状态：0-待评教，1-已完成',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`tracking_id`),
    UNIQUE KEY `uk_student_course` (`student_id`, `course_id`),
    KEY `idx_student_id` (`student_id`),
    KEY `idx_course_id` (`course_id`),
    KEY `idx_teacher_id` (`teacher_id`),
    KEY `idx_evaluation_id` (`evaluation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评教追踪表（系统内部使用）';

-- 2. 修改evaluation表结构，移除student_id，添加anonymous_code
-- 注意：如果已有数据，请先备份！

-- 2.1 检查是否有现有数据，如果有则先迁移到tracking表
-- （需要手动执行，或者先备份数据）

-- 2.2 添加anonymous_code字段
ALTER TABLE `evaluation` ADD COLUMN `anonymous_code` VARCHAR(50) DEFAULT NULL COMMENT '匿名标识（如：EVAL-20240428-1234）' AFTER `evaluation_id`;

-- 2.3 （可选）如果需要完全移除student_id字段，请执行以下语句
-- 注意：这会永久删除student_id列，请确保已迁移数据或不需要历史数据
-- ALTER TABLE `evaluation` DROP COLUMN `student_id`;

-- 2.4 为anonymous_code添加唯一索引
ALTER TABLE `evaluation` ADD UNIQUE KEY `uk_anonymous_code` (`anonymous_code`);

-- 3. 将现有evaluation记录迁移到evaluation_tracking表（如果有数据）
-- 注意：这只是一个示例，实际迁移需要根据你的数据情况调整
-- INSERT INTO `evaluation_tracking` (`student_id`, `course_id`, `teacher_id`, `evaluation_id`, `status`, `create_time`)
-- SELECT `student_id`, `course_id`, `teacher_id`, `evaluation_id`, `status`, `create_time`
-- FROM `evaluation`;

-- 4. 创建新的评教记录的示例（使用新的匿名化方式）
-- 系统创建评教追踪记录：
-- INSERT INTO evaluation_tracking (student_id, course_id, teacher_id, status) VALUES (?, ?, ?, 0);

-- 学生提交评教时：
-- 1. 生成匿名码：EVAL-20240428-1234
-- 2. 插入evaluation表（不带student_id）
-- 3. 更新evaluation_tracking表关联evaluation_id和status

-- 5. 验证修改
-- 查看表结构
DESCRIBE `evaluation`;
DESCRIBE `evaluation_tracking`;
