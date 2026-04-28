package com.gxjy.controller;

import com.gxjy.entity.*;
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

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/student")
public class StudentCourseController {

    private static final Logger logger = LogManager.getLogger(StudentCourseController.class);

    @Autowired
    private CourseService courseService;

    @Autowired
    private CourseSelectionService courseSelectionService;

    @Autowired
    private ScoreService scoreService;

    @Autowired
    private UserService userService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private TeachingMaterialService teachingMaterialService;

    @Autowired
    private EvaluationService evaluationService;

    @Autowired
    private com.gxjy.dao.EvaluationTrackingMapper evaluationTrackingMapper;

    @Autowired
    private AcademicProgressService academicProgressService;

    @Autowired
    private DiscussionService discussionService;

    @GetMapping("/course/list")
    public String courseList(@RequestParam(defaultValue = "1") int page,
                             @RequestParam(defaultValue = "10") int limit,
                             @RequestParam(required = false) String keyword,
                             Model model) {
        List<Course> courses = courseService.getAvailableCourses(page, limit, keyword);
        int total = courseService.getAvailableCoursesCount(keyword);
        
        model.addAttribute("courses", courses);
        model.addAttribute("page", page);
        model.addAttribute("limit", limit);
        model.addAttribute("total", total);
        model.addAttribute("keyword", keyword);
        model.addAttribute("totalPages", (total + limit - 1) / limit);
        
        return "student/course/list";
    }

    @GetMapping("/course/selected")
    public String selectedCourses(@RequestParam(defaultValue = "1") int page,
                                   @RequestParam(defaultValue = "10") int limit,
                                   @RequestParam(required = false) String keyword,
                                   Model model,
                                   org.springframework.security.core.Authentication authentication) {
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        Student student = studentService.getByUserId(user.getUserId());
        
        List<CourseSelection> selections = courseSelectionService.getByStudentIdWithCourse(student.getStudentId());
        
        model.addAttribute("selections", selections);
        return "student/course/selected";
    }

    @PostMapping("/course/select")
    @ResponseBody
    public Map<String, Object> selectCourse(@RequestParam Integer courseId,
                                             org.springframework.security.core.Authentication authentication) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String username = authentication.getName();
            User user = userService.getByUsername(username);
            Student student = studentService.getByUserId(user.getUserId());
            
            if (student == null) {
                result.put("success", false);
                result.put("message", "学生信息不存在");
                return result;
            }
            
            boolean success = courseSelectionService.selectCourse(student.getStudentId(), courseId);
            if (success) {
                result.put("success", true);
                result.put("message", "选课成功");
            } else {
                result.put("success", false);
                result.put("message", "选课失败，可能已选课或课程已满");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "选课异常：" + e.getMessage());
        }
        
        return result;
    }

    @PostMapping("/course/drop")
    @ResponseBody
    public Map<String, Object> dropCourse(@RequestParam Integer courseId,
                                           org.springframework.security.core.Authentication authentication) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String username = authentication.getName();
            User user = userService.getByUsername(username);
            Student student = studentService.getByUserId(user.getUserId());
            
            if (student == null) {
                result.put("success", false);
                result.put("message", "学生信息不存在");
                return result;
            }
            
            boolean success = courseSelectionService.dropCourse(student.getStudentId(), courseId);
            if (success) {
                result.put("success", true);
                result.put("message", "退课成功");
            } else {
                result.put("success", false);
                result.put("message", "退课失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "退课异常：" + e.getMessage());
        }
        
        return result;
    }

    @GetMapping("/score/list")
    public String scoreList(@RequestParam(defaultValue = "1") int page,
                            @RequestParam(defaultValue = "10") int limit,
                            @RequestParam(required = false) String keyword,
                            Model model,
                            org.springframework.security.core.Authentication authentication) {
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        Student student = studentService.getByUserId(user.getUserId());
        
        List<Score> allScores = scoreService.getByStudentIdWithCourse(student.getStudentId());
        
        List<Score> visibleScores = new java.util.ArrayList<>();
        List<Score> pendingEvaluationScores = new java.util.ArrayList<>();
        
        for (Score score : allScores) {
            if (score.getCourse() != null && score.getCourse().getCourseId() != null) {
                boolean hasCompleted = evaluationService.hasStudentCompletedEvaluation(
                        student.getStudentId(), score.getCourse().getCourseId());
                
                if (hasCompleted) {
                    visibleScores.add(score);
                } else {
                    pendingEvaluationScores.add(score);
                }
            } else {
                visibleScores.add(score);
            }
        }
        
        model.addAttribute("scores", visibleScores);
        model.addAttribute("pendingEvaluationScores", pendingEvaluationScores);
        model.addAttribute("hasPendingEvaluation", !pendingEvaluationScores.isEmpty());
        model.addAttribute("pendingCount", pendingEvaluationScores.size());
        
        return "student/score/list";
    }

    @GetMapping("/schedule")
    public String schedule(Model model,
                           org.springframework.security.core.Authentication authentication) {
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        Student student = studentService.getByUserId(user.getUserId());
        
        List<CourseSelection> selections = courseSelectionService.getByStudentIdWithCourse(student.getStudentId());
        
        model.addAttribute("selections", selections);
        return "student/schedule";
    }

    @GetMapping("/material/list")
    public String materialList(Model model,
                                org.springframework.security.core.Authentication authentication) {
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        Student student = studentService.getByUserId(user.getUserId());
        
        List<TeachingMaterial> materials = teachingMaterialService.getByStudentId(student.getStudentId());
        
        model.addAttribute("materials", materials);
        return "student/material/list";
    }

    @GetMapping("/material/download/{materialId}")
    public ResponseEntity<Resource> downloadMaterial(@PathVariable Integer materialId,
                                                       org.springframework.security.core.Authentication authentication) {
        try {
            TeachingMaterial material = teachingMaterialService.getById(materialId);
            if (material == null || material.getStatus() != 1) {
                return ResponseEntity.notFound().build();
            }
            
            String username = authentication.getName();
            User user = userService.getByUsername(username);
            Student student = studentService.getByUserId(user.getUserId());
            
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

    @GetMapping("/evaluation/pending")
    public String pendingEvaluations(Model model,
                                       org.springframework.security.core.Authentication authentication) {
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        Student student = studentService.getByUserId(user.getUserId());
        
        List<EvaluationTracking> pendingEvaluations = evaluationService.getPendingEvaluationsByStudentId(student.getStudentId());
        List<EvaluationItem> evaluationItems = evaluationService.getActiveEvaluationItems();
        
        model.addAttribute("pendingEvaluations", pendingEvaluations);
        model.addAttribute("evaluationItems", evaluationItems);
        model.addAttribute("pendingCount", evaluationService.countPendingEvaluations(student.getStudentId()));
        
        return "student/evaluation/pending";
    }

    @GetMapping("/evaluation/form/{trackingId}")
    public String evaluationForm(@PathVariable Integer trackingId,
                                  Model model,
                                  org.springframework.security.core.Authentication authentication) {
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        Student student = studentService.getByUserId(user.getUserId());
        
        EvaluationTracking tracking = evaluationTrackingMapper.selectByPrimaryKey(trackingId);
        
        if (tracking == null || !tracking.getStudentId().equals(student.getStudentId())) {
            return "redirect:/student/evaluation/pending";
        }
        
        if (tracking.getStatus() != null && tracking.getStatus() == 1) {
            model.addAttribute("tracking", tracking);
            if (tracking.getEvaluationId() != null) {
                model.addAttribute("results", evaluationService.getEvaluationResults(tracking.getEvaluationId()));
            }
            return "student/evaluation/completed";
        }
        
        List<EvaluationItem> evaluationItems = evaluationService.getActiveEvaluationItems();
        
        model.addAttribute("tracking", tracking);
        model.addAttribute("evaluationItems", evaluationItems);
        
        return "student/evaluation/form";
    }

    @PostMapping("/evaluation/submit")
    @ResponseBody
    public Map<String, Object> submitEvaluation(@RequestParam Integer trackingId,
                                                  @RequestParam Map<String, Object> params,
                                                  org.springframework.security.core.Authentication authentication) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String username = authentication.getName();
            User user = userService.getByUsername(username);
            Student student = studentService.getByUserId(user.getUserId());
            
            EvaluationTracking tracking = evaluationTrackingMapper.selectByPrimaryKey(trackingId);
            if (tracking == null || !tracking.getStudentId().equals(student.getStudentId())) {
                result.put("success", false);
                result.put("message", "无权进行此评教");
                return result;
            }
            
            if (tracking.getStatus() != null && tracking.getStatus() == 1) {
                result.put("success", false);
                result.put("message", "评教已完成，不能重复提交");
                return result;
            }
            
            List<EvaluationItem> items = evaluationService.getActiveEvaluationItems();
            java.util.List<Map<String, Object>> results = new java.util.ArrayList<>();
            
            for (EvaluationItem item : items) {
                Map<String, Object> itemResult = new HashMap<>();
                itemResult.put("itemId", item.getItemId());
                
                if ("SCORE".equals(item.getItemType())) {
                    Object scoreObj = params.get("score_" + item.getItemId());
                    Integer score = 0;
                    if (scoreObj != null) {
                        if (scoreObj instanceof String) {
                            try {
                                score = Integer.parseInt((String) scoreObj);
                            } catch (Exception e) {
                                score = 0;
                            }
                        } else if (scoreObj instanceof Number) {
                            score = ((Number) scoreObj).intValue();
                        }
                    }
                    itemResult.put("score", score);
                } else {
                    Object contentObj = params.get("text_" + item.getItemId());
                    String content = contentObj != null ? contentObj.toString() : "";
                    itemResult.put("textContent", content);
                }
                results.add(itemResult);
            }
            
            boolean success = evaluationService.submitEvaluation(trackingId, results);
            if (success) {
                result.put("success", true);
                result.put("message", "评教提交成功");
                logger.info("学生评教提交成功：studentId=" + student.getStudentId() + ", trackingId=" + trackingId);
            } else {
                result.put("success", false);
                result.put("message", "评教提交失败");
            }
            
        } catch (Exception e) {
            logger.error("提交评教失败", e);
            result.put("success", false);
            result.put("message", "提交失败：" + e.getMessage());
        }
        
        return result;
    }

    @GetMapping("/evaluation/completed")
    public String completedEvaluations(Model model,
                                         org.springframework.security.core.Authentication authentication) {
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        Student student = studentService.getByUserId(user.getUserId());
        
        List<EvaluationTracking> completedEvaluations = evaluationService.getCompletedEvaluationsByStudentId(student.getStudentId());
        
        model.addAttribute("completedEvaluations", completedEvaluations);
        model.addAttribute("completedCount", evaluationService.countCompletedEvaluations(student.getStudentId()));
        
        return "student/evaluation/completed_list";
    }

    @GetMapping("/progress")
    public String academicProgress(Model model,
                                    org.springframework.security.core.Authentication authentication) {
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        Student student = studentService.getByUserId(user.getUserId());
        
        Map<String, Object> progress = academicProgressService.getStudentProgress(student.getStudentId());
        Map<String, Object> requirements = academicProgressService.getGraduationRequirements(student.getStudentId());
        Map<String, Object> courseStats = academicProgressService.getCourseTypeStatistics(student.getStudentId());
        
        model.addAttribute("progress", progress);
        model.addAttribute("requirements", requirements);
        model.addAttribute("courseStats", courseStats);
        model.addAttribute("isGraduationEligible", academicProgressService.isGraduationEligible(student.getStudentId()));
        
        return "student/progress/index";
    }

    @GetMapping("/progress/data")
    @ResponseBody
    public Map<String, Object> getProgressData(org.springframework.security.core.Authentication authentication) {
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        Student student = studentService.getByUserId(user.getUserId());
        
        return academicProgressService.getStudentProgress(student.getStudentId());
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
        
        return "student/discussion/list";
    }

    @GetMapping("/discussion/post/{postId}")
    public String discussionPost(@PathVariable Integer postId,
                                  Model model,
                                  org.springframework.security.core.Authentication authentication) {
        DiscussionPost post = discussionService.getPostById(postId);
        if (post == null) {
            return "redirect:/student/discussion";
        }
        
        List<DiscussionReply> replies = discussionService.getRepliesByPostId(postId);
        List<DiscussionAttachment> attachments = null;
        
        model.addAttribute("post", post);
        model.addAttribute("replies", replies);
        model.addAttribute("attachments", attachments);
        
        return "student/discussion/post";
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
            logger.info("学生发布帖子成功：userId=" + user.getUserId() + ", courseId=" + courseId);
            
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
            logger.info("学生回复帖子成功：userId=" + user.getUserId() + ", postId=" + postId);
            
        } catch (Exception e) {
            logger.error("回复帖子失败", e);
            result.put("success", false);
            result.put("message", "回复失败：" + e.getMessage());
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
}
