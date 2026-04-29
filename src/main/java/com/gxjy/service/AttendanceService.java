package com.gxjy.service;

import com.gxjy.entity.AttendanceRecord;
import com.gxjy.entity.AttendanceSession;

import java.util.List;
import java.util.Map;

public interface AttendanceService {

    AttendanceSession getSessionById(Integer sessionId);

    AttendanceRecord getRecordById(Integer recordId);

    AttendanceSession createSession(Integer teacherId, Integer courseId, String checkinType,
                                     String longitude, String latitude, Integer rangeMeters,
                                     Integer durationMinutes);

    AttendanceSession createManualSession(Integer teacherId, Integer courseId);

    boolean studentCheckin(Integer sessionId, Integer studentId, String longitude, String latitude,
                            String checkinType);

    boolean markAttendance(Integer sessionId, Integer studentId, String status, String remark);

    boolean batchMarkAttendance(Integer sessionId, List<Map<String, Object>> records);

    boolean endSession(Integer sessionId);

    List<AttendanceSession> getSessionsByTeacherId(Integer teacherId);

    List<AttendanceSession> getSessionsByCourseId(Integer courseId);

    List<AttendanceSession> getSessionsByPage(int page, int limit, Integer teacherId, Integer courseId, Integer status);

    int getSessionsCount(Integer teacherId, Integer courseId, Integer status);

    AttendanceSession getActiveSessionByCourseId(Integer courseId);

    AttendanceSession getLatestSessionByCourseId(Integer courseId);

    List<AttendanceRecord> getRecordsBySessionId(Integer sessionId);

    List<AttendanceRecord> getRecordsByStudentAndCourse(Integer studentId, Integer courseId);

    Map<String, Object> getStatisticsByCourseId(Integer courseId);

    Map<String, Object> getStatisticsByStudentAndCourse(Integer studentId, Integer courseId);

    boolean updateAttendanceToScore(Integer courseId);

    boolean verifyLocation(String teacherLongitude, String teacherLatitude,
                             String studentLongitude, String studentLatitude, Integer rangeMeters);

    double calculateDistance(String lon1, String lat1, String lon2, String lat2);
}
