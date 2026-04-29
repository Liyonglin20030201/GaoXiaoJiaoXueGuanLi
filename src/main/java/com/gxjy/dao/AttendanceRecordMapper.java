package com.gxjy.dao;

import com.gxjy.entity.AttendanceRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface AttendanceRecordMapper {

    int deleteByPrimaryKey(Integer recordId);

    int insert(AttendanceRecord record);

    int insertSelective(AttendanceRecord record);

    AttendanceRecord selectByPrimaryKey(Integer recordId);

    int updateByPrimaryKeySelective(AttendanceRecord record);

    int updateByPrimaryKey(AttendanceRecord record);

    List<AttendanceRecord> selectBySessionId(@Param("sessionId") Integer sessionId);

    List<AttendanceRecord> selectByStudentAndCourse(@Param("studentId") Integer studentId, @Param("courseId") Integer courseId);

    List<AttendanceRecord> selectByStudentId(@Param("studentId") Integer studentId);

    AttendanceRecord selectBySessionAndStudent(@Param("sessionId") Integer sessionId, @Param("studentId") Integer studentId);

    List<Map<String, Object>> selectStatisticsByCourseId(@Param("courseId") Integer courseId);

    List<Map<String, Object>> selectStatisticsByStudentAndCourse(@Param("studentId") Integer studentId, @Param("courseId") Integer courseId);

    int deleteBySessionId(@Param("sessionId") Integer sessionId);

    int batchInsert(@Param("records") List<AttendanceRecord> records);

    int updateStatus(@Param("recordId") Integer recordId, @Param("status") String status);
}
