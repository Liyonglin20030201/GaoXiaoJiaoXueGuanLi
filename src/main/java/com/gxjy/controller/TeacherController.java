package com.gxjy.controller;

import com.gxjy.entity.*;
import com.gxjy.dao.StudentMapper;
import com.gxjy.dao.TeacherMapper;
import com.gxjy.service.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/teacher")
public class TeacherController {

    private static final Logger logger = LogManager.getLogger(TeacherController.class);

    @Autowired
    private UserService userService;

    @Autowired
    private TeacherMapper teacherMapper;

    @Autowired
    private CourseService courseService;

    @Autowired
    private TeachingMaterialService teachingMaterialService;

    @Autowired
    private DiscussionService discussionService;

    @Autowired
    private EvaluationService evaluationService;

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private StudentMapper studentMapper;

    @GetMapping("/material/list")
    public String materialList(Model model,
                               org.springframework.security.core.Authentication authentication) {
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        Teacher teacher = teacherMapper.selectByUserId(user.getUserId());
        
        List<TeachingMaterial> materials = teachingMaterialService.getByTeacherId(teacher.getTeacherId());
        List<Course> courses = courseService.getByTeacherId(teacher.getTeacherId());
        
        model.addAttribute("materials", materials);
        model.addAttribute("courses", courses);
        return "teacher/material/list";
    }

    @PostMapping("/material/upload")
    @ResponseBody
    public Map<String, Object> uploadMaterial(@RequestParam Integer courseId,
                                                @RequestParam(required = false) String title,
                                                @RequestParam(required = false) String description,
                                                @RequestParam("file") MultipartFile file,
                                                org.springframework.security.core.Authentication authentication) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String username = authentication.getName();
            User user = userService.getByUsername(username);
            Teacher teacher = teacherMapper.selectByUserId(user.getUserId());
            
            if (teacher == null) {
                result.put("success", false);
                result.put("message", "教师信息不存在");
                return result;
            }
            
            if (file == null || file.isEmpty()) {
                result.put("success", false);
                result.put("message", "请选择要上传的文件");
                return result;
            }
            
            TeachingMaterial material = teachingMaterialService.uploadFile(
                    courseId, teacher.getTeacherId(), title, description, file);
            
            result.put("success", true);
            result.put("message", "文件上传成功");
            result.put("data", material);
            logger.info("教师上传文件成功：teacherId=" + teacher.getTeacherId() + ", courseId=" + courseId);
            
        } catch (Exception e) {
            logger.error("上传教学资料失败", e);
            result.put("success", false);
            result.put("message", "上传失败：" + e.getMessage());
        }
        
        return result;
    }

    @PostMapping("/material/delete")
    @ResponseBody
    public Map<String, Object> deleteMaterial(@RequestParam Integer materialId,
                                                org.springframework.security.core.Authentication authentication) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String username = authentication.getName();
            User user = userService.getByUsername(username);
            Teacher teacher = teacherMapper.selectByUserId(user.getUserId());
            
            TeachingMaterial material = teachingMaterialService.getById(materialId);
            if (material == null) {
                result.put("success", false);
                result.put("message", "文件不存在");
                return result;
            }
            
            if (!material.getTeacherId().equals(teacher.getTeacherId())) {
                result.put("success", false);
                result.put("message", "无权删除此文件");
                return result;
            }
            
            boolean success = teachingMaterialService.deleteFile(materialId);
            if (success) {
                result.put("success", true);
                result.put("message", "文件删除成功");
                logger.info("教师删除文件成功：materialId=" + materialId);
            } else {
                result.put("success", false);
                result.put("message", "文件删除失败");
            }
            
        } catch (Exception e) {
            logger.error("删除教学资料失败", e);
            result.put("success", false);
            result.put("message", "删除失败：" + e.getMessage());
        }
        
        return result;
    }

    @GetMapping("/material/download/{materialId}")
    public ResponseEntity<Resource> downloadMaterial(@PathVariable Integer materialId,
                                                       org.springframework.security.core.Authentication authentication) {
        try {
            TeachingMaterial material = teachingMaterialService.getById(materialId);
            if (material == null) {
                return ResponseEntity.notFound().build();
            }
            
            String username = authentication.getName();
            User user = userService.getByUsername(username);
            Teacher teacher = teacherMapper.selectByUserId(user.getUserId());
            
            if (!material.getTeacherId().equals(teacher.getTeacherId())) {
                return ResponseEntity.status(403).build();
            }
            
            File file = new File(material.getFilePath());
            if (!file.exists()) {
                logger.error("文件不存在：" + material.getFilePath());
                return ResponseEntity.notFound().build();
            }
            
            teachingMaterialService.incrementDownloadCount(materialId);
            
            Resource resource = new FileSystemResource(file);
            
            String fileName = new String(material.getFileName().getBytes(StandardCharsets.UTF_8), "ISO-8859-1");
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName)
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .contentLength(file.length())
                    .body(resource);
                    
        } catch (Exception e) {
            logger.error("下载教学资料失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/material/get/{materialId}")
    @ResponseBody
    public Map<String, Object> getMaterial(@PathVariable Integer materialId) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            TeachingMaterial material = teachingMaterialService.getById(materialId);
            if (material == null) {
                result.put("success", false);
                result.put("message", "文件不存在");
                return result;
            }
            
            result.put("success", true);
            result.put("data", material);
            
        } catch (Exception e) {
            logger.error("获取教学资料信息失败", e);
            result.put("success", false);
            result.put("message", "获取信息失败：" + e.getMessage());
        }
        
        return result;
    }

    @GetMapping("/discussion/{courseId}")
    public String discussionList(@PathVariable Integer courseId,
                                  Model model,
                                  org.springframework.security.core.Authentication authentication) {
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        
        List<DiscussionPost> posts = discussionService.getPostsByCourseId(courseId);
        Map<String, Object> stats = discussionService.getCourseDiscussionStats(courseId);
        
        model.addAttribute("courseId", courseId);
        model.addAttribute("posts", posts);
        model.addAttribute("stats", stats);
        model.addAttribute("isTeacher", true);
        
        return "teacher/discussion/list";
    }

    @GetMapping("/discussion/post/{postId}")
    public String discussionPost(@PathVariable Integer postId,
                                  Model model,
                                  org.springframework.security.core.Authentication authentication) {
        DiscussionPost post = discussionService.getPostById(postId);
        if (post == null) {
            return "redirect:/teacher/discussion";
        }
        
        List<DiscussionReply> replies = discussionService.getRepliesByPostId(postId);
        
        model.addAttribute("post", post);
        model.addAttribute("replies", replies);
        model.addAttribute("isTeacher", true);
        
        return "teacher/discussion/post";
    }

    @PostMapping("/discussion/post/create")
    @ResponseBody
    public Map<String, Object> createPost(@RequestParam Integer courseId,
                                            @RequestParam String title,
                                            @RequestParam String content,
                                            @RequestParam(required = false) MultipartFile[] attachments,
                                            org.springframework.security.core.Authentication authentication) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String username = authentication.getName();
            User user = userService.getByUsername(username);
            
            if (title == null || title.trim().isEmpty()) {
                result.put("success", false);
                result.put("message", "请输入帖子标题");
                return result;
            }
            
            if (content == null || content.trim().isEmpty()) {
                result.put("success", false);
                result.put("message", "请输入帖子内容");
                return result;
            }
            
            DiscussionPost post = discussionService.createPost(
                    user.getUserId(), courseId, title, content, attachments);
            
            result.put("success", true);
            result.put("message", "帖子发布成功");
            result.put("postId", post.getPostId());
            logger.info("教师发布帖子成功：userId=" + user.getUserId() + ", courseId=" + courseId);
            
        } catch (Exception e) {
            logger.error("发布帖子失败", e);
            result.put("success", false);
            result.put("message", "发布失败：" + e.getMessage());
        }
        
        return result;
    }

    @PostMapping("/discussion/reply/create")
    @ResponseBody
    public Map<String, Object> createReply(@RequestParam Integer postId,
                                             @RequestParam(required = false) Integer parentReplyId,
                                             @RequestParam String content,
                                             @RequestParam(required = false) MultipartFile[] attachments,
                                             org.springframework.security.core.Authentication authentication) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String username = authentication.getName();
            User user = userService.getByUsername(username);
            
            if (content == null || content.trim().isEmpty()) {
                result.put("success", false);
                result.put("message", "请输入回复内容");
                return result;
            }
            
            DiscussionReply reply = discussionService.createReply(
                    user.getUserId(), postId, parentReplyId, content, attachments);
            
            result.put("success", true);
            result.put("message", "回复成功");
            result.put("replyId", reply.getReplyId());
            logger.info("教师回复帖子成功：userId=" + user.getUserId() + ", postId=" + postId);
            
        } catch (Exception e) {
            logger.error("回复帖子失败", e);
            result.put("success", false);
            result.put("message", "回复失败：" + e.getMessage());
        }
        
        return result;
    }

    @PostMapping("/discussion/post/top")
    @ResponseBody
    public Map<String, Object> toggleTop(@RequestParam Integer postId,
                                           org.springframework.security.core.Authentication authentication) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String username = authentication.getName();
            User user = userService.getByUsername(username);
            
            boolean success = discussionService.toggleTopStatus(postId, user.getUserId());
            if (success) {
                result.put("success", true);
                result.put("message", "置顶状态已更新");
                logger.info("教师更新帖子置顶状态：postId=" + postId);
            } else {
                result.put("success", false);
                result.put("message", "更新失败，可能权限不足");
            }
            
        } catch (Exception e) {
            logger.error("更新置顶状态失败", e);
            result.put("success", false);
            result.put("message", "操作失败：" + e.getMessage());
        }
        
        return result;
    }

    @PostMapping("/discussion/post/delete")
    @ResponseBody
    public Map<String, Object> deletePost(@RequestParam Integer postId,
                                            org.springframework.security.core.Authentication authentication) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String username = authentication.getName();
            User user = userService.getByUsername(username);
            
            boolean success = discussionService.deletePost(postId, user.getUserId());
            if (success) {
                result.put("success", true);
                result.put("message", "帖子删除成功");
                logger.info("教师删除帖子：postId=" + postId);
            } else {
                result.put("success", false);
                result.put("message", "删除失败");
            }
            
        } catch (Exception e) {
            logger.error("删除帖子失败", e);
            result.put("success", false);
            result.put("message", "删除失败：" + e.getMessage());
        }
        
        return result;
    }

    @PostMapping("/discussion/reply/delete")
    @ResponseBody
    public Map<String, Object> deleteReply(@RequestParam Integer replyId,
                                             org.springframework.security.core.Authentication authentication) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String username = authentication.getName();
            User user = userService.getByUsername(username);
            
            boolean success = discussionService.deleteReply(replyId, user.getUserId());
            if (success) {
                result.put("success", true);
                result.put("message", "回复删除成功");
                logger.info("教师删除回复：replyId=" + replyId);
            } else {
                result.put("success", false);
                result.put("message", "删除失败");
            }
            
        } catch (Exception e) {
            logger.error("删除回复失败", e);
            result.put("success", false);
            result.put("message", "删除失败：" + e.getMessage());
        }
        
        return result;
    }

    @GetMapping("/discussion/attachment/download/{attachmentId}")
    public ResponseEntity<Resource> downloadAttachment(@PathVariable Integer attachmentId) {
        try {
            DiscussionAttachment attachment = discussionService.getAttachmentById(attachmentId);
            if (attachment == null) {
                return ResponseEntity.notFound().build();
            }
            
            File file = new File(attachment.getFilePath());
            if (!file.exists()) {
                logger.error("文件不存在：" + attachment.getFilePath());
                return ResponseEntity.notFound().build();
            }
            
            discussionService.incrementAttachmentDownloadCount(attachmentId);
            
            Resource resource = new FileSystemResource(file);
            
            String fileName = new String(attachment.getFileName().getBytes(StandardCharsets.UTF_8), "ISO-8859-1");
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName)
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .contentLength(file.length())
                    .body(resource);
                    
        } catch (Exception e) {
            logger.error("下载附件失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/evaluation/stats")
    public String evaluationStats(Model model,
                                   org.springframework.security.core.Authentication authentication) {
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        Teacher teacher = teacherMapper.selectByUserId(user.getUserId());
        
        Map<String, Object> stats = evaluationService.calculateTeacherAverageScore(teacher.getTeacherId());
        
        model.addAttribute("stats", stats);
        model.addAttribute("teacherId", teacher.getTeacherId());
        
        return "teacher/evaluation/stats";
    }

    @GetMapping("/attendance/list")
    public String attendanceList(@RequestParam(defaultValue = "1") int page,
                                  @RequestParam(defaultValue = "10") int limit,
                                  @RequestParam(required = false) Integer courseId,
                                  Model model,
                                  org.springframework.security.core.Authentication authentication) {
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        Teacher teacher = teacherMapper.selectByUserId(user.getUserId());
        
        List<Course> courses = courseService.getByTeacherId(teacher.getTeacherId());
        List<AttendanceSession> sessions = attendanceService.getSessionsByPage(
                page, limit, teacher.getTeacherId(), courseId, null
        );
        int count = attendanceService.getSessionsCount(teacher.getTeacherId(), courseId, null);
        
        model.addAttribute("sessions", sessions);
        model.addAttribute("count", count);
        model.addAttribute("courses", courses);
        model.addAttribute("courseId", courseId);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", limit);
        model.addAttribute("totalPages", (count + limit - 1) / limit);
        
        return "teacher/attendance/list";
    }

    @GetMapping("/attendance/course/{courseId}")
    public String attendanceCourse(@PathVariable Integer courseId,
                                    Model model,
                                    org.springframework.security.core.Authentication authentication) {
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        Teacher teacher = teacherMapper.selectByUserId(user.getUserId());
        
        Course course = courseService.getById(courseId);
        AttendanceSession activeSession = attendanceService.getActiveSessionByCourseId(courseId);
        List<AttendanceSession> sessions = attendanceService.getSessionsByCourseId(courseId);
        
        Map<String, Object> courseStats = attendanceService.getStatisticsByCourseId(courseId);
        
        model.addAttribute("course", course);
        model.addAttribute("activeSession", activeSession);
        model.addAttribute("sessions", sessions);
        model.addAttribute("courseStats", courseStats);
        
        return "teacher/attendance/course";
    }

    @PostMapping("/attendance/session/start")
    @ResponseBody
    public Map<String, Object> startSession(@RequestParam Integer courseId,
                                              @RequestParam(defaultValue = "LOCATION") String checkinType,
                                              @RequestParam(required = false) String longitude,
                                              @RequestParam(required = false) String latitude,
                                              @RequestParam(defaultValue = "100") Integer rangeMeters,
                                              @RequestParam(defaultValue = "30") Integer durationMinutes,
                                              HttpServletRequest request,
                                              org.springframework.security.core.Authentication authentication) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String username = authentication.getName();
            User user = userService.getByUsername(username);
            Teacher teacher = teacherMapper.selectByUserId(user.getUserId());
            
            AttendanceSession existingActive = attendanceService.getActiveSessionByCourseId(courseId);
            if (existingActive != null) {
                result.put("success", false);
                result.put("message", "该课程已有进行中的考勤会话");
                result.put("sessionId", existingActive.getSessionId());
                return result;
            }
            
            AttendanceSession session = attendanceService.createSession(
                    teacher.getTeacherId(), courseId, checkinType,
                    longitude, latitude, rangeMeters, durationMinutes
            );
            
            if (session != null) {
                result.put("success", true);
                result.put("message", "考勤会话已开始");
                result.put("sessionId", session.getSessionId());
                result.put("startTime", session.getStartTime());
                result.put("endTime", session.getEndTime());
                logger.info("教师开始考勤会话：teacherId=" + teacher.getTeacherId() + ", courseId=" + courseId);
            } else {
                result.put("success", false);
                result.put("message", "创建考勤会话失败");
            }
            
        } catch (Exception e) {
            logger.error("开始考勤会话失败", e);
            result.put("success", false);
            result.put("message", "操作失败：" + e.getMessage());
        }
        
        return result;
    }

    @PostMapping("/attendance/session/end")
    @ResponseBody
    public Map<String, Object> endSession(@RequestParam Integer sessionId,
                                            org.springframework.security.core.Authentication authentication) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String username = authentication.getName();
            User user = userService.getByUsername(username);
            Teacher teacher = teacherMapper.selectByUserId(user.getUserId());
            
            AttendanceSession session = attendanceService.getSessionById(sessionId);
            if (session == null) {
                result.put("success", false);
                result.put("message", "考勤会话不存在");
                return result;
            }
            
            if (session.getStatus() != null && session.getStatus() == 1) {
                result.put("success", false);
                result.put("message", "考勤会话已结束");
                return result;
            }
            
            boolean success = attendanceService.endSession(sessionId);
            
            if (success) {
                result.put("success", true);
                result.put("message", "考勤会话已结束，平时成绩已更新");
                logger.info("教师结束考勤会话：sessionId=" + sessionId);
            } else {
                result.put("success", false);
                result.put("message", "结束考勤会话失败");
            }
            
        } catch (Exception e) {
            logger.error("结束考勤会话失败", e);
            result.put("success", false);
            result.put("message", "操作失败：" + e.getMessage());
        }
        
        return result;
    }

    @GetMapping("/attendance/session/{sessionId}")
    public String sessionDetail(@PathVariable Integer sessionId,
                                 Model model,
                                 org.springframework.security.core.Authentication authentication) {
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        
        AttendanceSession session = attendanceService.getSessionById(sessionId);
        List<AttendanceRecord> records = attendanceService.getRecordsBySessionId(sessionId);
        
        model.addAttribute("session", session);
        model.addAttribute("records", records);
        
        return "teacher/attendance/session";
    }

    @PostMapping("/attendance/mark")
    @ResponseBody
    public Map<String, Object> markAttendance(@RequestParam Integer sessionId,
                                                 @RequestParam Integer studentId,
                                                 @RequestParam String status,
                                                 @RequestParam(required = false) String remark,
                                                 org.springframework.security.core.Authentication authentication) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            boolean success = attendanceService.markAttendance(sessionId, studentId, status, remark);
            
            if (success) {
                result.put("success", true);
                result.put("message", "考勤标记成功");
                logger.info("教师标记考勤：sessionId=" + sessionId + ", studentId=" + studentId + ", status=" + status);
            } else {
                result.put("success", false);
                result.put("message", "考勤标记失败");
            }
            
        } catch (Exception e) {
            logger.error("标记考勤失败", e);
            result.put("success", false);
            result.put("message", "操作失败：" + e.getMessage());
        }
        
        return result;
    }

    @PostMapping("/attendance/mark/batch")
    @ResponseBody
    public Map<String, Object> batchMarkAttendance(@RequestParam Integer sessionId,
                                                      @RequestBody List<Map<String, Object>> records,
                                                      org.springframework.security.core.Authentication authentication) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            boolean success = attendanceService.batchMarkAttendance(sessionId, records);
            
            if (success) {
                result.put("success", true);
                result.put("message", "批量标记成功");
                logger.info("教师批量标记考勤：sessionId=" + sessionId);
            } else {
                result.put("success", false);
                result.put("message", "批量标记失败");
            }
            
        } catch (Exception e) {
            logger.error("批量标记考勤失败", e);
            result.put("success", false);
            result.put("message", "操作失败：" + e.getMessage());
        }
        
        return result;
    }

    @GetMapping("/attendance/statistics/{courseId}")
    public String attendanceStatistics(@PathVariable Integer courseId,
                                        Model model,
                                        org.springframework.security.core.Authentication authentication) {
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        
        Course course = courseService.getById(courseId);
        Map<String, Object> courseStats = attendanceService.getStatisticsByCourseId(courseId);
        List<AttendanceSession> sessions = attendanceService.getSessionsByCourseId(courseId);
        
        model.addAttribute("course", course);
        model.addAttribute("courseStats", courseStats);
        model.addAttribute("sessions", sessions);
        
        return "teacher/attendance/statistics";
    }

    @PostMapping("/attendance/student/checkin")
    @ResponseBody
    public Map<String, Object> studentCheckin(@RequestParam Integer sessionId,
                                                @RequestParam(required = false) String longitude,
                                                @RequestParam(required = false) String latitude,
                                                @RequestParam(defaultValue = "LOCATION") String checkinType,
                                                org.springframework.security.core.Authentication authentication) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String username = authentication.getName();
            User user = userService.getByUsername(username);
            
            Student student = studentMapper.selectByUserId(user.getUserId());
            
            if (student == null) {
                result.put("success", false);
                result.put("message", "学生信息不存在");
                return result;
            }
            
            boolean success = attendanceService.studentCheckin(
                    sessionId, student.getStudentId(), longitude, latitude, checkinType
            );
            
            if (success) {
                result.put("success", true);
                result.put("message", "签到成功");
                logger.info("学生签到成功：studentId=" + student.getStudentId() + ", sessionId=" + sessionId);
            } else {
                result.put("success", false);
                result.put("message", "签到失败，可能超出签到范围或会话已结束");
            }
            
        } catch (Exception e) {
            logger.error("学生签到失败", e);
            result.put("success", false);
            result.put("message", "操作失败：" + e.getMessage());
        }
        
        return result;
    }
}
