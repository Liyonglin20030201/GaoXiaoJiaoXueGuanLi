package com.gxjy.controller;

import com.gxjy.dao.CourseMapper;
import com.gxjy.dao.CourseSelectionMapper;
import com.gxjy.dao.UserMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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
}
