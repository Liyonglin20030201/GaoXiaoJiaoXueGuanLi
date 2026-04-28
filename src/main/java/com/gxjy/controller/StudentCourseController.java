package com.gxjy.controller;

import com.gxjy.entity.Course;
import com.gxjy.entity.CourseSelection;
import com.gxjy.entity.Score;
import com.gxjy.entity.Student;
import com.gxjy.entity.TeachingMaterial;
import com.gxjy.entity.User;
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
        
        List<Score> scores = scoreService.getByStudentIdWithCourse(student.getStudentId());
        
        model.addAttribute("scores", scores);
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
}
