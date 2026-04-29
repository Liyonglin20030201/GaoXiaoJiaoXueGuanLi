package com.gxjy.service.impl;

import com.gxjy.dao.AttendanceRecordMapper;
import com.gxjy.dao.AttendanceSessionMapper;
import com.gxjy.dao.CourseSelectionMapper;
import com.gxjy.dao.ScoreMapper;
import com.gxjy.entity.AttendanceRecord;
import com.gxjy.entity.AttendanceSession;
import com.gxjy.entity.CourseSelection;
import com.gxjy.entity.Score;
import com.gxjy.service.AttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class AttendanceServiceImpl implements AttendanceService {

    @Autowired
    private AttendanceSessionMapper attendanceSessionMapper;

    @Autowired
    private AttendanceRecordMapper attendanceRecordMapper;

    @Autowired
    private CourseSelectionMapper courseSelectionMapper;

    @Autowired
    private ScoreMapper scoreMapper;

    @Override
    public AttendanceSession getSessionById(Integer sessionId) {
        return attendanceSessionMapper.selectByPrimaryKey(sessionId);
    }

    @Override
    public AttendanceRecord getRecordById(Integer recordId) {
        return attendanceRecordMapper.selectByPrimaryKey(recordId);
    }

    @Override
    @Transactional
    public AttendanceSession createSession(Integer teacherId, Integer courseId, String checkinType,
                                             String longitude, String latitude, Integer rangeMeters,
                                             Integer durationMinutes) {
        List<AttendanceSession> activeSessions = attendanceSessionMapper.selectActiveByCourseId(courseId);
        if (activeSessions != null && !activeSessions.isEmpty()) {
            return null;
        }

        AttendanceSession session = new AttendanceSession();
        session.setCourseId(courseId);
        session.setTeacherId(teacherId);
        session.setSessionType("NORMAL");
        session.setCheckinType(checkinType);
        session.setLongitude(longitude);
        session.setLatitude(latitude);
        session.setRangeMeters(rangeMeters != null ? rangeMeters : 100);
        session.setStartTime(new Date());
        
        if (durationMinutes != null && durationMinutes > 0) {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.MINUTE, durationMinutes);
            session.setEndTime(cal.getTime());
        }
        
        session.setStatus(0);
        session.setCreateTime(new Date());
        session.setUpdateTime(new Date());

        attendanceSessionMapper.insert(session);

        List<CourseSelection> selections = courseSelectionMapper.selectByCourseIdWithStudent(courseId);
        if (selections != null && !selections.isEmpty()) {
            List<AttendanceRecord> records = new ArrayList<>();
            for (CourseSelection selection : selections) {
                if (selection.getStudentId() != null) {
                    AttendanceRecord record = new AttendanceRecord();
                    record.setSessionId(session.getSessionId());
                    record.setStudentId(selection.getStudentId());
                    record.setCourseId(courseId);
                    record.setStatus("ABSENT");
                    record.setCheckinType(checkinType);
                    record.setCreateTime(new Date());
                    record.setUpdateTime(new Date());
                    attendanceRecordMapper.insert(record);
                    records.add(record);
                }
            }
            
            if (!records.isEmpty()) {
                session.setTotalCount(records.size());
                session.setAbsentCount(records.size());
                session.setPresentCount(0);
                session.setLateCount(0);
                session.setLeaveCount(0);
                attendanceSessionMapper.updateCounts(session.getSessionId(),
                        session.getTotalCount(), session.getPresentCount(),
                        session.getAbsentCount(), session.getLateCount(), session.getLeaveCount());
            }
        }

        return session;
    }

    @Override
    @Transactional
    public AttendanceSession createManualSession(Integer teacherId, Integer courseId) {
        return createSession(teacherId, courseId, "MANUAL", null, null, 100, null);
    }

    @Override
    @Transactional
    public boolean studentCheckin(Integer sessionId, Integer studentId, String longitude, String latitude,
                                   String checkinType) {
        AttendanceSession session = attendanceSessionMapper.selectByPrimaryKey(sessionId);
        if (session == null || session.getStatus() != 0) {
            return false;
        }

        AttendanceRecord record = attendanceRecordMapper.selectBySessionAndStudent(sessionId, studentId);
        if (record == null) {
            return false;
        }

        if (!"ABSENT".equals(record.getStatus())) {
            return false;
        }

        Date now = new Date();
        String status = "PRESENT";
        
        if (session.getEndTime() != null && now.after(session.getEndTime())) {
            status = "LATE";
        }

        if ("LOCATION".equals(checkinType) && session.getLongitude() != null && session.getLatitude() != null
                && longitude != null && latitude != null) {
            double distance = calculateDistance(session.getLongitude(), session.getLatitude(), longitude, latitude);
            if (session.getRangeMeters() != null && distance > session.getRangeMeters()) {
                return false;
            }
        }

        record.setStatus(status);
        record.setCheckinTime(now);
        record.setLongitude(longitude);
        record.setLatitude(latitude);
        record.setUpdateTime(new Date());
        
        if (longitude != null && session.getLongitude() != null) {
            double dist = calculateDistance(session.getLongitude(), session.getLatitude(), longitude, latitude);
            record.setDistance((int) dist);
        }

        attendanceRecordMapper.updateByPrimaryKeySelective(record);

        updateSessionCounts(sessionId);

        return true;
    }

    @Override
    @Transactional
    public boolean markAttendance(Integer sessionId, Integer studentId, String status, String remark) {
        AttendanceSession session = attendanceSessionMapper.selectByPrimaryKey(sessionId);
        if (session == null) {
            return false;
        }

        AttendanceRecord record = attendanceRecordMapper.selectBySessionAndStudent(sessionId, studentId);
        if (record == null) {
            return false;
        }

        record.setStatus(status);
        record.setRemark(remark);
        record.setUpdateTime(new Date());
        
        attendanceRecordMapper.updateByPrimaryKeySelective(record);
        
        updateSessionCounts(sessionId);

        return true;
    }

    @Override
    @Transactional
    public boolean batchMarkAttendance(Integer sessionId, List<Map<String, Object>> records) {
        AttendanceSession session = attendanceSessionMapper.selectByPrimaryKey(sessionId);
        if (session == null) {
            return false;
        }

        for (Map<String, Object> recordMap : records) {
            Object studentIdObj = recordMap.get("studentId");
            Object statusObj = recordMap.get("status");
            
            if (studentIdObj != null && statusObj != null) {
                Integer studentId = studentIdObj instanceof Number 
                        ? ((Number) studentIdObj).intValue() 
                        : Integer.parseInt(studentIdObj.toString());
                String status = statusObj.toString();
                String remark = recordMap.get("remark") != null ? recordMap.get("remark").toString() : null;
                
                markAttendance(sessionId, studentId, status, remark);
            }
        }

        return true;
    }

    @Override
    @Transactional
    public boolean endSession(Integer sessionId) {
        AttendanceSession session = attendanceSessionMapper.selectByPrimaryKey(sessionId);
        if (session == null || session.getStatus() != 0) {
            return false;
        }

        attendanceSessionMapper.endSession(sessionId);
        
        updateAttendanceToScore(session.getCourseId());

        return true;
    }

    @Override
    public List<AttendanceSession> getSessionsByTeacherId(Integer teacherId) {
        return attendanceSessionMapper.selectByTeacherId(teacherId);
    }

    @Override
    public List<AttendanceSession> getSessionsByCourseId(Integer courseId) {
        return attendanceSessionMapper.selectByCourseId(courseId);
    }

    @Override
    public List<AttendanceSession> getSessionsByPage(int page, int limit, Integer teacherId, Integer courseId, Integer status) {
        int offset = (page - 1) * limit;
        return attendanceSessionMapper.selectByPage(offset, limit, teacherId, courseId, status);
    }

    @Override
    public int getSessionsCount(Integer teacherId, Integer courseId, Integer status) {
        return attendanceSessionMapper.selectCount(teacherId, courseId, status);
    }

    @Override
    public AttendanceSession getActiveSessionByCourseId(Integer courseId) {
        List<AttendanceSession> sessions = attendanceSessionMapper.selectActiveByCourseId(courseId);
        if (sessions != null && !sessions.isEmpty()) {
            return sessions.get(0);
        }
        return null;
    }

    @Override
    public AttendanceSession getLatestSessionByCourseId(Integer courseId) {
        return attendanceSessionMapper.selectLatestByCourseId(courseId);
    }

    @Override
    public List<AttendanceRecord> getRecordsBySessionId(Integer sessionId) {
        return attendanceRecordMapper.selectBySessionId(sessionId);
    }

    @Override
    public List<AttendanceRecord> getRecordsByStudentAndCourse(Integer studentId, Integer courseId) {
        return attendanceRecordMapper.selectByStudentAndCourse(studentId, courseId);
    }

    @Override
    public Map<String, Object> getStatisticsByCourseId(Integer courseId) {
        List<Map<String, Object>> stats = attendanceRecordMapper.selectStatisticsByCourseId(courseId);
        Map<String, Object> result = new HashMap<>();
        
        if (stats == null || stats.isEmpty()) {
            result.put("students", new ArrayList<>());
            result.put("totalCount", 0);
            result.put("avgAttendanceRate", 0);
            return result;
        }

        result.put("students", stats);
        
        int totalCount = 0;
        double totalRate = 0;
        for (Map<String, Object> stat : stats) {
            Object tc = stat.get("total_count");
            Object ar = stat.get("attendance_rate");
            if (tc != null) {
                totalCount = ((Number) tc).intValue();
            }
            if (ar != null) {
                totalRate += ((Number) ar).doubleValue();
            }
        }
        
        result.put("totalCount", totalCount);
        result.put("avgAttendanceRate", stats.size() > 0 ? totalRate / stats.size() : 0);

        return result;
    }

    @Override
    public Map<String, Object> getStatisticsByStudentAndCourse(Integer studentId, Integer courseId) {
        List<Map<String, Object>> stats = attendanceRecordMapper.selectStatisticsByStudentAndCourse(studentId, courseId);
        Map<String, Object> result = new HashMap<>();
        
        if (stats == null || stats.isEmpty()) {
            result.put("totalCount", 0);
            result.put("presentCount", 0);
            result.put("lateCount", 0);
            result.put("absentCount", 0);
            result.put("leaveCount", 0);
            result.put("attendanceRate", 0);
            return result;
        }

        Map<String, Object> stat = stats.get(0);
        result.put("totalCount", stat.get("total_count"));
        result.put("presentCount", stat.get("present_count"));
        result.put("lateCount", stat.get("late_count"));
        result.put("absentCount", stat.get("absent_count"));
        result.put("leaveCount", stat.get("leave_count"));
        result.put("attendanceRate", stat.get("attendance_rate"));

        return result;
    }

    @Override
    @Transactional
    public boolean updateAttendanceToScore(Integer courseId) {
        List<Map<String, Object>> studentStats = attendanceRecordMapper.selectStatisticsByCourseId(courseId);
        
        if (studentStats == null || studentStats.isEmpty()) {
            return false;
        }

        for (Map<String, Object> stat : studentStats) {
            Object studentIdObj = stat.get("student_id");
            Object presentCountObj = stat.get("present_count");
            Object lateCountObj = stat.get("late_count");
            Object totalCountObj = stat.get("total_count");
            
            if (studentIdObj == null || totalCountObj == null) {
                continue;
            }

            Integer studentId = ((Number) studentIdObj).intValue();
            int totalCount = ((Number) totalCountObj).intValue();
            int presentCount = presentCountObj != null ? ((Number) presentCountObj).intValue() : 0;
            int lateCount = lateCountObj != null ? ((Number) lateCountObj).intValue() : 0;

            if (totalCount == 0) {
                continue;
            }

            double attendanceRate = (presentCount + lateCount * 0.5) * 1.0 / totalCount;
            BigDecimal attendanceScore = BigDecimal.valueOf(attendanceRate * 30).setScale(1, RoundingMode.HALF_UP);

            Score score = scoreMapper.selectByStudentAndCourse(studentId, courseId);
            if (score != null) {
                score.setAttendanceScore(attendanceScore);
                score.setUpdateTime(new Date());
                scoreMapper.updateByPrimaryKeySelective(score);
            }
        }

        return true;
    }

    @Override
    public boolean verifyLocation(String teacherLongitude, String teacherLatitude,
                                   String studentLongitude, String studentLatitude, Integer rangeMeters) {
        if (teacherLongitude == null || teacherLatitude == null
                || studentLongitude == null || studentLatitude == null) {
            return true;
        }

        double distance = calculateDistance(teacherLongitude, teacherLatitude, studentLongitude, studentLatitude);
        return rangeMeters == null || distance <= rangeMeters;
    }

    @Override
    public double calculateDistance(String lon1, String lat1, String lon2, String lat2) {
        try {
            double longitude1 = Double.parseDouble(lon1);
            double latitude1 = Double.parseDouble(lat1);
            double longitude2 = Double.parseDouble(lon2);
            double latitude2 = Double.parseDouble(lat2);

            double radLat1 = Math.toRadians(latitude1);
            double radLat2 = Math.toRadians(latitude2);
            double radLon1 = Math.toRadians(longitude1);
            double radLon2 = Math.toRadians(longitude2);

            double a = radLat1 - radLat2;
            double b = radLon1 - radLon2;

            double distance = 2 * Math.asin(Math.sqrt(Math.pow(Math.sin(a / 2), 2)
                    + Math.cos(radLat1) * Math.cos(radLat2) * Math.pow(Math.sin(b / 2), 2)));

            distance = distance * 6378137.0;

            return Math.round(distance * 10000d) / 10000d;
        } catch (Exception e) {
            return 0;
        }
    }

    private void updateSessionCounts(Integer sessionId) {
        List<AttendanceRecord> records = attendanceRecordMapper.selectBySessionId(sessionId);
        
        if (records == null || records.isEmpty()) {
            return;
        }

        int totalCount = records.size();
        int presentCount = 0;
        int absentCount = 0;
        int lateCount = 0;
        int leaveCount = 0;

        for (AttendanceRecord record : records) {
            if ("PRESENT".equals(record.getStatus())) {
                presentCount++;
            } else if ("ABSENT".equals(record.getStatus())) {
                absentCount++;
            } else if ("LATE".equals(record.getStatus())) {
                lateCount++;
            } else if ("LEAVE".equals(record.getStatus())) {
                leaveCount++;
            }
        }

        attendanceSessionMapper.updateCounts(sessionId, totalCount, presentCount, absentCount, lateCount, leaveCount);
    }
}
