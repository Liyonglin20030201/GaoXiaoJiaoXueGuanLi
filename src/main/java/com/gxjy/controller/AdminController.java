package com.gxjy.controller;

import com.gxjy.dao.CourseMapper;
import com.gxjy.dao.CourseSelectionMapper;
import com.gxjy.dao.UserMapper;
import com.gxjy.entity.Classroom;
import com.gxjy.entity.ClassroomSchedule;
import com.gxjy.entity.OperationLog;
import com.gxjy.entity.User;
import com.gxjy.service.ClassroomService;
import com.gxjy.service.OperationLogService;
import com.gxjy.service.UserService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private static final Logger logger = LogManager.getLogger(AdminController.class);

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private CourseSelectionMapper courseSelectionMapper;

    @Autowired
    private ClassroomService classroomService;

    @Autowired
    private OperationLogService operationLogService;

    @Autowired
    private UserService userService;

    @Value("${jdbc.url:jdbc:mysql://localhost:3306/gxjy_management}")
    private String jdbcUrl;

    @Value("${jdbc.username:root}")
    private String jdbcUsername;

    @Value("${jdbc.password:root}")
    private String jdbcPassword;

    @GetMapping("/statistics")
    @ResponseBody
    public Map<String, Object> getStatistics() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            int studentCount = userMapper.selectCount(null, 3);
            int teacherCount = userMapper.selectCount(null, 2);
            int courseCount = courseMapper.selectCount(null, null, null);
            int selectionCount = courseSelectionMapper.selectTotalCount();
            
            Map<String, Integer> data = new HashMap<>();
            data.put("studentCount", studentCount);
            data.put("teacherCount", teacherCount);
            data.put("courseCount", courseCount);
            data.put("selectionCount", selectionCount);
            
            result.put("success", true);
            result.put("data", data);
        } catch (Exception e) {
            logger.error("获取统计数据失败", e);
            result.put("success", false);
            result.put("message", "获取统计数据失败：" + e.getMessage());
        }
        
        return result;
    }

    @GetMapping("/backup")
    @ResponseBody
    public Map<String, Object> backupDatabase(HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String dbName = extractDbName(jdbcUrl);
            
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
            String timestamp = sdf.format(new Date());
            String backupFileName = dbName + "_" + timestamp + ".sql";
            
            String backupDir = System.getProperty("java.io.tmpdir") + File.separator + "db_backup";
            File dir = new File(backupDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            String backupFilePath = backupDir + File.separator + backupFileName;
            
            String mysqldumpPath = findMysqldump();
            
            ProcessBuilder processBuilder = new ProcessBuilder(
                    mysqldumpPath,
                    "-u" + jdbcUsername,
                    "-p" + jdbcPassword,
                    "--default-character-set=utf8mb4",
                    "--single-transaction",
                    "--routines",
                    "--triggers",
                    "--events",
                    dbName
            );
            
            processBuilder.redirectOutput(new File(backupFilePath));
            processBuilder.redirectErrorStream(true);
            
            Process process = processBuilder.start();
            
            int exitCode = process.waitFor();
            
            if (exitCode == 0) {
                File backupFile = new File(backupFilePath);
                if (backupFile.exists() && backupFile.length() > 0) {
                    result.put("success", true);
                    result.put("message", "数据库备份成功");
                    result.put("fileName", backupFileName);
                    result.put("filePath", backupFilePath);
                    result.put("fileSize", backupFile.length());
                    logger.info("数据库备份成功：" + backupFilePath);
                } else {
                    result.put("success", false);
                    result.put("message", "备份文件生成失败");
                }
            } else {
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(process.getErrorStream(), StandardCharsets.UTF_8));
                StringBuilder errorMsg = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    errorMsg.append(line).append("\n");
                }
                logger.error("数据库备份失败，错误码：" + exitCode + "，错误信息：" + errorMsg.toString());
                result.put("success", false);
                result.put("message", "数据库备份失败：mysqldump执行错误");
            }
            
        } catch (Exception e) {
            logger.error("数据库备份异常", e);
            result.put("success", false);
            result.put("message", "数据库备份异常：" + e.getMessage());
        }
        
        return result;
    }

    @GetMapping("/backup/download")
    public ResponseEntity<Resource> downloadBackup(@RequestParam String filePath,
                                                   @RequestParam String fileName) {
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                return ResponseEntity.notFound().build();
            }
            
            Resource resource = new FileSystemResource(file);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + 
                            new String(fileName.getBytes(StandardCharsets.UTF_8), "ISO-8859-1"))
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .contentLength(file.length())
                    .body(resource);
                    
        } catch (Exception e) {
            logger.error("下载备份文件失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    private String extractDbName(String url) {
        String dbName = "gxjy_management";
        try {
            if (url != null && url.contains("/")) {
                int startIndex = url.lastIndexOf("/") + 1;
                int endIndex = url.indexOf("?");
                if (endIndex == -1) {
                    endIndex = url.length();
                }
                if (startIndex < endIndex) {
                    dbName = url.substring(startIndex, endIndex);
                }
            }
        } catch (Exception e) {
            logger.warn("解析数据库名失败，使用默认值", e);
        }
        return dbName;
    }

    private String findMysqldump() {
        String[] paths = {
            "mysqldump",
            "C:\\Program Files\\MySQL\\MySQL Server 8.0\\bin\\mysqldump.exe",
            "C:\\Program Files\\MySQL\\MySQL Server 5.7\\bin\\mysqldump.exe",
            "/usr/bin/mysqldump",
            "/usr/local/bin/mysqldump"
        };
        
        for (String path : paths) {
            File file = new File(path);
            if (file.exists() || path.equals("mysqldump")) {
                return path;
            }
        }
        
        return "mysqldump";
    }

    @GetMapping("/classroom/list")
    public String classroomList(@RequestParam(defaultValue = "1") int page,
                                 @RequestParam(defaultValue = "10") int limit,
                                 @RequestParam(required = false) String keyword,
                                 @RequestParam(required = false) String building,
                                 @RequestParam(required = false) String equipmentType,
                                 @RequestParam(required = false) Integer status,
                                 Model model) {
        List<Classroom> classrooms = classroomService.getByPage(page, limit, keyword, building, equipmentType, status);
        int count = classroomService.getCount(keyword, building, equipmentType, status);
        List<String> buildings = classroomService.getAllBuildings();
        
        model.addAttribute("classrooms", classrooms);
        model.addAttribute("count", count);
        model.addAttribute("buildings", buildings);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", limit);
        model.addAttribute("totalPages", (count + limit - 1) / limit);
        
        return "admin/classroom/list";
    }

    @GetMapping("/classroom/add")
    public String classroomAdd(Model model) {
        List<String> buildings = classroomService.getAllBuildings();
        model.addAttribute("buildings", buildings);
        return "admin/classroom/form";
    }

    @GetMapping("/classroom/edit/{classroomId}")
    public String classroomEdit(@PathVariable Integer classroomId, Model model) {
        Classroom classroom = classroomService.getById(classroomId);
        List<String> buildings = classroomService.getAllBuildings();
        
        model.addAttribute("classroom", classroom);
        model.addAttribute("buildings", buildings);
        return "admin/classroom/form";
    }

    @PostMapping("/classroom/save")
    @ResponseBody
    public Map<String, Object> classroomSave(@ModelAttribute Classroom classroom,
                                               HttpServletRequest request,
                                               org.springframework.security.core.Authentication authentication) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String username = authentication.getName();
            User user = userService.getByUsername(username);
            String clientIp = getClientIp(request);
            
            boolean success;
            String action;
            
            if (classroom.getClassroomId() == null) {
                success = classroomService.save(classroom);
                action = "SAVE";
                logger.info("管理员新增教室：" + classroom.getClassroomNo());
            } else {
                success = classroomService.update(classroom);
                action = "UPDATE";
                logger.info("管理员修改教室：" + classroom.getClassroomId());
            }
            
            if (success) {
                operationLogService.saveClassroomModifyLog(
                        user.getUserId(), user.getRealName() != null ? user.getRealName() : username,
                        clientIp, classroom.getClassroomId(), classroom.getClassroomNo(), action
                );
                
                result.put("success", true);
                result.put("message", "保存成功");
            } else {
                result.put("success", false);
                result.put("message", "保存失败");
            }
            
        } catch (Exception e) {
            logger.error("保存教室信息失败", e);
            result.put("success", false);
            result.put("message", "保存失败：" + e.getMessage());
        }
        
        return result;
    }

    @PostMapping("/classroom/delete")
    @ResponseBody
    public Map<String, Object> classroomDelete(@RequestParam Integer classroomId,
                                                 HttpServletRequest request,
                                                 org.springframework.security.core.Authentication authentication) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String username = authentication.getName();
            User user = userService.getByUsername(username);
            String clientIp = getClientIp(request);
            
            Classroom classroom = classroomService.getById(classroomId);
            
            boolean success = classroomService.delete(classroomId);
            
            if (success) {
                operationLogService.saveClassroomModifyLog(
                        user.getUserId(), user.getRealName() != null ? user.getRealName() : username,
                        clientIp, classroomId, classroom != null ? classroom.getClassroomNo() : null, "DELETE"
                );
                
                result.put("success", true);
                result.put("message", "删除成功");
                logger.info("管理员删除教室：" + classroomId);
            } else {
                result.put("success", false);
                result.put("message", "删除失败，教室可能已被使用");
            }
            
        } catch (Exception e) {
            logger.error("删除教室失败", e);
            result.put("success", false);
            result.put("message", "删除失败：" + e.getMessage());
        }
        
        return result;
    }

    @GetMapping("/classroom/free")
    public String freeClassroomList(@RequestParam(defaultValue = "1") int page,
                                      @RequestParam(required = false) String building,
                                      @RequestParam(required = false) String dayOfWeek,
                                      @RequestParam(required = false) String startSection,
                                      @RequestParam(required = false) String endSection,
                                      @RequestParam(required = false) String weeks,
                                      Model model) {
        List<String> buildings = classroomService.getAllBuildings();
        
        List<Classroom> freeClassrooms = null;
        if (dayOfWeek != null && !dayOfWeek.isEmpty()
                && startSection != null && !startSection.isEmpty()
                && endSection != null && !endSection.isEmpty()) {
            freeClassrooms = classroomService.getFreeClassrooms(
                    building, dayOfWeek, startSection, endSection, weeks
            );
        }
        
        model.addAttribute("buildings", buildings);
        model.addAttribute("freeClassrooms", freeClassrooms);
        model.addAttribute("building", building);
        model.addAttribute("dayOfWeek", dayOfWeek);
        model.addAttribute("startSection", startSection);
        model.addAttribute("endSection", endSection);
        model.addAttribute("weeks", weeks);
        
        return "admin/classroom/free";
    }

    @GetMapping("/classroom/schedule/list")
    public String scheduleList(@RequestParam(defaultValue = "1") int page,
                                @RequestParam(defaultValue = "10") int limit,
                                @RequestParam(required = false) Integer classroomId,
                                @RequestParam(required = false) Integer courseId,
                                @RequestParam(required = false) String semester,
                                Model model) {
        List<ClassroomSchedule> schedules = classroomService.getSchedulesByPage(page, limit, classroomId, courseId, semester);
        int count = classroomService.getSchedulesCount(classroomId, courseId, semester);
        List<Classroom> classrooms = classroomService.getAll();
        
        model.addAttribute("schedules", schedules);
        model.addAttribute("count", count);
        model.addAttribute("classrooms", classrooms);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", limit);
        model.addAttribute("totalPages", (count + limit - 1) / limit);
        
        return "admin/classroom/schedule";
    }

    @PostMapping("/classroom/schedule/save")
    @ResponseBody
    public Map<String, Object> scheduleSave(@ModelAttribute ClassroomSchedule schedule,
                                              HttpServletRequest request,
                                              org.springframework.security.core.Authentication authentication) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            boolean success;
            
            if (schedule.getScheduleId() == null) {
                success = classroomService.saveSchedule(schedule);
            } else {
                success = classroomService.updateSchedule(schedule);
            }
            
            if (success) {
                result.put("success", true);
                result.put("message", "保存成功");
            } else {
                result.put("success", false);
                result.put("message", "教室时间冲突，请检查排课时间");
            }
            
        } catch (Exception e) {
            logger.error("保存排课信息失败", e);
            result.put("success", false);
            result.put("message", "保存失败：" + e.getMessage());
        }
        
        return result;
    }

    @PostMapping("/classroom/schedule/delete")
    @ResponseBody
    public Map<String, Object> scheduleDelete(@RequestParam Integer scheduleId) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            boolean success = classroomService.deleteSchedule(scheduleId);
            
            if (success) {
                result.put("success", true);
                result.put("message", "删除成功");
            } else {
                result.put("success", false);
                result.put("message", "删除失败");
            }
            
        } catch (Exception e) {
            logger.error("删除排课失败", e);
            result.put("success", false);
            result.put("message", "删除失败：" + e.getMessage());
        }
        
        return result;
    }

    @GetMapping("/log/list")
    public String logList(@RequestParam(defaultValue = "1") int page,
                           @RequestParam(defaultValue = "10") int limit,
                           @RequestParam(required = false) String username,
                           @RequestParam(required = false) String operation,
                           @RequestParam(required = false) Integer status,
                           @RequestParam(required = false) String startTime,
                           @RequestParam(required = false) String endTime,
                           Model model) {
        List<OperationLog> logs = operationLogService.getByPage(page, limit, username, operation, status, startTime, endTime);
        int count = operationLogService.getCount(username, operation, status, startTime, endTime);
        
        model.addAttribute("logs", logs);
        model.addAttribute("count", count);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", limit);
        model.addAttribute("totalPages", (count + limit - 1) / limit);
        model.addAttribute("username", username);
        model.addAttribute("operation", operation);
        model.addAttribute("status", status);
        model.addAttribute("startTime", startTime);
        model.addAttribute("endTime", endTime);
        
        return "admin/log/list";
    }

    @GetMapping("/log/detail/{logId}")
    public String logDetail(@PathVariable Integer logId, Model model) {
        OperationLog log = operationLogService.getById(logId);
        model.addAttribute("log", log);
        return "admin/log/detail";
    }

    @GetMapping("/log/statistics")
    public String logStatistics(@RequestParam(required = false) String startTime,
                                 @RequestParam(required = false) String endTime,
                                 Model model) {
        List<Map<String, Object>> operationStats = operationLogService.getOperationTypeStatistics(startTime, endTime);
        List<Map<String, Object>> userStats = operationLogService.getUserStatistics(startTime, endTime);
        
        model.addAttribute("operationStats", operationStats);
        model.addAttribute("userStats", userStats);
        model.addAttribute("startTime", startTime);
        model.addAttribute("endTime", endTime);
        
        return "admin/log/statistics";
    }

    @GetMapping("/log/export")
    public ResponseEntity<Resource> exportLogs(@RequestParam(required = false) String username,
                                                 @RequestParam(required = false) String operation,
                                                 @RequestParam(required = false) Integer status,
                                                 @RequestParam(required = false) String startTime,
                                                 @RequestParam(required = false) String endTime,
                                                 HttpServletRequest request,
                                                 org.springframework.security.core.Authentication authentication) {
        try {
            String usernameStr = authentication.getName();
            User user = userService.getByUsername(usernameStr);
            String clientIp = getClientIp(request);
            
            operationLogService.saveLog(
                    user.getUserId(), user.getRealName() != null ? user.getRealName() : usernameStr,
                    "导出操作日志", "LOG_EXPORT", null, clientIp, 1, null
            );
            
            String csvContent = operationLogService.exportLogsToCsv(username, operation, status, startTime, endTime);
            
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
            String fileName = "operation_logs_" + sdf.format(new Date()) + ".csv";
            
            ByteArrayResource resource = new ByteArrayResource(
                    ("\uFEFF" + csvContent).getBytes(StandardCharsets.UTF_8)
            );
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" +
                            new String(fileName.getBytes(StandardCharsets.UTF_8), "ISO-8859-1"))
                    .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                    .contentLength(resource.contentLength())
                    .body(resource);
                    
        } catch (Exception e) {
            logger.error("导出日志失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
