package com.gxjy.service.impl;

import com.gxjy.dao.OperationLogMapper;
import com.gxjy.entity.OperationLog;
import com.gxjy.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class OperationLogServiceImpl implements OperationLogService {

    @Autowired
    private OperationLogMapper operationLogMapper;

    @Override
    public OperationLog getById(Integer logId) {
        return operationLogMapper.selectByPrimaryKey(logId);
    }

    @Override
    public List<OperationLog> getAll() {
        return operationLogMapper.selectAll();
    }

    @Override
    public List<OperationLog> getByPage(int page, int limit, String username, String operation,
                                          Integer status, String startTime, String endTime) {
        int offset = (page - 1) * limit;
        return operationLogMapper.selectByPage(offset, limit, username, operation, status, startTime, endTime);
    }

    @Override
    public int getCount(String username, String operation, Integer status, String startTime, String endTime) {
        return operationLogMapper.selectCount(username, operation, status, startTime, endTime);
    }

    @Override
    @Transactional
    public void saveLog(Integer userId, String username, String operation, String method,
                         String params, String ip, Integer status, String errorMsg) {
        OperationLog log = new OperationLog();
        log.setUserId(userId);
        log.setUsername(username);
        log.setOperation(operation);
        log.setMethod(method);
        log.setParams(params);
        log.setIp(ip);
        log.setStatus(status);
        log.setErrorMsg(errorMsg);
        log.setOperationTime(new Date());
        
        operationLogMapper.insertSelective(log);
    }

    @Override
    @Transactional
    public void saveLoginLog(Integer userId, String username, String ip, boolean success) {
        saveLog(userId, username, 
                success ? "用户登录-成功" : "用户登录-失败",
                "LOGIN", null, ip,
                success ? 1 : 0,
                success ? null : "登录失败");
    }

    @Override
    @Transactional
    public void saveScoreModifyLog(Integer userId, String username, String ip,
                                     Integer scoreId, Integer studentId, Integer courseId,
                                     String oldScore, String newScore, String reason) {
        StringBuilder params = new StringBuilder();
        params.append("scoreId=").append(scoreId);
        params.append(", studentId=").append(studentId);
        params.append(", courseId=").append(courseId);
        params.append(", 原成绩=").append(oldScore);
        params.append(", 新成绩=").append(newScore);
        if (reason != null) {
            params.append(", 原因=").append(reason);
        }

        saveLog(userId, username, "修改成绩", "SCORE_MODIFY",
                params.toString(), ip, 1, null);
    }

    @Override
    @Transactional
    public void saveUserDeleteLog(Integer userId, String username, String ip,
                                    Integer deletedUserId, String deletedUsername) {
        String params = "deletedUserId=" + deletedUserId + ", deletedUsername=" + deletedUsername;

        saveLog(userId, username, "删除用户账号", "USER_DELETE",
                params, ip, 1, null);
    }

    @Override
    @Transactional
    public void saveCourseModifyLog(Integer userId, String username, String ip,
                                      Integer courseId, String courseName, String action) {
        String params = "courseId=" + courseId + ", courseName=" + courseName;

        String operation = "新增课程";
        if ("UPDATE".equals(action)) {
            operation = "修改课程";
        } else if ("DELETE".equals(action)) {
            operation = "删除课程";
        }

        saveLog(userId, username, operation, "COURSE_" + action,
                params, ip, 1, null);
    }

    @Override
    @Transactional
    public void saveClassroomModifyLog(Integer userId, String username, String ip,
                                         Integer classroomId, String classroomNo, String action) {
        String params = "classroomId=" + classroomId + ", classroomNo=" + classroomNo;

        String operation = "新增教室";
        if ("UPDATE".equals(action)) {
            operation = "修改教室信息";
        } else if ("DELETE".equals(action)) {
            operation = "删除教室";
        }

        saveLog(userId, username, operation, "CLASSROOM_" + action,
                params, ip, 1, null);
    }

    @Override
    public List<Map<String, Object>> getStatistics(String startTime, String endTime) {
        List<Map<String, Object>> result = new ArrayList<>();
        
        List<OperationLog> logs = operationLogMapper.selectByPage(
                0, 10000, null, null, null, startTime, endTime
        );

        if (logs == null || logs.isEmpty()) {
            return result;
        }

        Map<String, Integer> operationCount = new LinkedHashMap<>();
        int successCount = 0;
        int failCount = 0;

        for (OperationLog log : logs) {
            String operation = log.getOperation();
            if (operation != null) {
                operationCount.put(operation, operationCount.getOrDefault(operation, 0) + 1);
            }

            if (log.getStatus() != null && log.getStatus() == 1) {
                successCount++;
            } else {
                failCount++;
            }
        }

        Map<String, Object> totalStats = new HashMap<>();
        totalStats.put("total", logs.size());
        totalStats.put("success", successCount);
        totalStats.put("fail", failCount);
        result.add(totalStats);

        for (Map.Entry<String, Integer> entry : operationCount.entrySet()) {
            Map<String, Object> opStat = new HashMap<>();
            opStat.put("operation", entry.getKey());
            opStat.put("count", entry.getValue());
            result.add(opStat);
        }

        return result;
    }

    @Override
    public List<Map<String, Object>> getOperationTypeStatistics(String startTime, String endTime) {
        List<OperationLog> logs = operationLogMapper.selectByPage(
                0, 10000, null, null, null, startTime, endTime
        );

        List<Map<String, Object>> result = new ArrayList<>();
        if (logs == null || logs.isEmpty()) {
            return result;
        }

        Map<String, Integer> typeCount = new LinkedHashMap<>();
        for (OperationLog log : logs) {
            String method = log.getMethod();
            if (method != null) {
                typeCount.put(method, typeCount.getOrDefault(method, 0) + 1);
            }
        }

        for (Map.Entry<String, Integer> entry : typeCount.entrySet()) {
            Map<String, Object> stat = new HashMap<>();
            stat.put("type", entry.getKey());
            stat.put("count", entry.getValue());
            result.add(stat);
        }

        return result;
    }

    @Override
    public List<Map<String, Object>> getUserStatistics(String startTime, String endTime) {
        List<OperationLog> logs = operationLogMapper.selectByPage(
                0, 10000, null, null, null, startTime, endTime
        );

        List<Map<String, Object>> result = new ArrayList<>();
        if (logs == null || logs.isEmpty()) {
            return result;
        }

        Map<String, Integer> userCount = new LinkedHashMap<>();
        for (OperationLog log : logs) {
            String username = log.getUsername();
            if (username != null) {
                userCount.put(username, userCount.getOrDefault(username, 0) + 1);
            }
        }

        List<Map.Entry<String, Integer>> sortedEntries = new ArrayList<>(userCount.entrySet());
        sortedEntries.sort((e1, e2) -> e2.getValue().compareTo(e1.getValue()));

        int limit = Math.min(10, sortedEntries.size());
        for (int i = 0; i < limit; i++) {
            Map.Entry<String, Integer> entry = sortedEntries.get(i);
            Map<String, Object> stat = new HashMap<>();
            stat.put("username", entry.getKey());
            stat.put("count", entry.getValue());
            result.add(stat);
        }

        return result;
    }

    @Override
    @Transactional
    public boolean deleteLogsOlderThan(int days) {
        return operationLogMapper.deleteByTime(days) > 0;
    }

    @Override
    @Transactional
    public boolean deleteById(Integer logId) {
        return operationLogMapper.deleteByPrimaryKey(logId) > 0;
    }

    @Override
    public String exportLogsToCsv(String username, String operation, Integer status,
                                    String startTime, String endTime) {
        List<OperationLog> logs = operationLogMapper.selectByPage(
                0, 10000, username, operation, status, startTime, endTime
        );

        StringBuilder csv = new StringBuilder();
        csv.append("日志ID,用户ID,用户名,操作,方法,参数,IP地址,状态,错误信息,操作时间\n");

        if (logs != null && !logs.isEmpty()) {
            for (OperationLog log : logs) {
                csv.append(escapeCsv(log.getLogId())).append(",");
                csv.append(escapeCsv(log.getUserId())).append(",");
                csv.append(escapeCsv(log.getUsername())).append(",");
                csv.append(escapeCsv(log.getOperation())).append(",");
                csv.append(escapeCsv(log.getMethod())).append(",");
                csv.append(escapeCsv(log.getParams())).append(",");
                csv.append(escapeCsv(log.getIp())).append(",");
                csv.append(escapeCsv(log.getStatus() != null && log.getStatus() == 1 ? "成功" : "失败")).append(",");
                csv.append(escapeCsv(log.getErrorMsg())).append(",");
                csv.append(escapeCsv(log.getOperationTime())).append("\n");
            }
        }

        return csv.toString();
    }

    @Override
    public byte[] exportLogsToExcel(String username, String operation, Integer status,
                                      String startTime, String endTime) {
        List<OperationLog> logs = operationLogMapper.selectByPage(
                0, 10000, username, operation, status, startTime, endTime
        );

        String csv = exportLogsToCsv(username, operation, status, startTime, endTime);
        try {
            return csv.getBytes("UTF-8");
        } catch (Exception e) {
            return csv.getBytes();
        }
    }

    private String escapeCsv(Object obj) {
        if (obj == null) {
            return "";
        }
        String str = obj.toString();
        if (str.contains(",") || str.contains("\"") || str.contains("\n")) {
            return "\"" + str.replace("\"", "\"\"") + "\"";
        }
        return str;
    }
}
