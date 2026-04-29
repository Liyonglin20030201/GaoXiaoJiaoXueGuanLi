package com.gxjy.dao;

import com.gxjy.entity.AttendanceSession;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AttendanceSessionMapper {

    int deleteByPrimaryKey(Integer sessionId);

    int insert(AttendanceSession record);

    int insertSelective(AttendanceSession record);

    AttendanceSession selectByPrimaryKey(Integer sessionId);

    int updateByPrimaryKeySelective(AttendanceSession record);

    int updateByPrimaryKey(AttendanceSession record);

    List<AttendanceSession> selectAll();

    List<AttendanceSession> selectByPage(@Param("offset") int offset, @Param("limit") int limit,
                                          @Param("teacherId") Integer teacherId, @Param("courseId") Integer courseId,
                                          @Param("status") Integer status);

    int selectCount(@Param("teacherId") Integer teacherId, @Param("courseId") Integer courseId,
                    @Param("status") Integer status);

    List<AttendanceSession> selectByTeacherId(@Param("teacherId") Integer teacherId);

    List<AttendanceSession> selectByCourseId(@Param("courseId") Integer courseId);

    List<AttendanceSession> selectActiveByCourseId(@Param("courseId") Integer courseId);

    AttendanceSession selectLatestByCourseId(@Param("courseId") Integer courseId);

    int updateStatus(@Param("sessionId") Integer sessionId, @Param("status") Integer status);

    int updateCounts(@Param("sessionId") Integer sessionId,
                      @Param("totalCount") Integer totalCount,
                      @Param("presentCount") Integer presentCount,
                      @Param("absentCount") Integer absentCount,
                      @Param("lateCount") Integer lateCount,
                      @Param("leaveCount") Integer leaveCount);

    int endSession(@Param("sessionId") Integer sessionId);
}
