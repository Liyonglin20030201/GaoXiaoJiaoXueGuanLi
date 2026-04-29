package com.gxjy.service;

import com.gxjy.entity.OperationLog;

import java.util.List;
import java.util.Map;

public interface OperationLogService {

    OperationLog getById(Integer logId);

    List<OperationLog> getAll();

    List<OperationLog> getByPage(int page, int limit, String username, String operation,
                                   Integer status, String startTime, String endTime);

    int getCount(String username, String operation, Integer status, String startTime, String endTime);

    void saveLog(Integer userId, String username, String operation, String method,
                  String params, String ip, Integer status, String errorMsg);

    void saveLoginLog(Integer userId, String username, String ip, boolean success);

    void saveScoreModifyLog(Integer userId, String username, String ip,
                             Integer scoreId, Integer studentId, Integer courseId,
                             String oldScore, String newScore, String reason);

    void saveUserDeleteLog(Integer userId, String username, String ip,
                            Integer deletedUserId, String deletedUsername);

    void saveCourseModifyLog(Integer userId, String username, String ip,
                              Integer courseId, String courseName, String action);

    void saveClassroomModifyLog(Integer userId, String username, String ip,
                                 Integer classroomId, String classroomNo, String action);

    List<Map<String, Object>> getStatistics(String startTime, String endTime);

    List<Map<String, Object>> getOperationTypeStatistics(String startTime, String endTime);

    List<Map<String, Object>> getUserStatistics(String startTime, String endTime);

    boolean deleteLogsOlderThan(int days);

    boolean deleteById(Integer logId);

    String exportLogsToCsv(String username, String operation, Integer status,
                            String startTime, String endTime);

    byte[] exportLogsToExcel(String username, String operation, Integer status,
                              String startTime, String endTime);
}
