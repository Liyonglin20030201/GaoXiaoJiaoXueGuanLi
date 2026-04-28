package com.gxjy.controller;

import com.gxjy.entity.Course;
import com.gxjy.entity.Teacher;
import com.gxjy.entity.TeachingMaterial;
import com.gxjy.entity.User;
import com.gxjy.dao.TeacherMapper;
import com.gxjy.service.CourseService;
import com.gxjy.service.TeachingMaterialService;
import com.gxjy.service.UserService;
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
}
