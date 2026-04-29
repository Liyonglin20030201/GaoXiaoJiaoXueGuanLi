package com.gxjy.dao;

import com.gxjy.entity.ClassroomSchedule;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ClassroomScheduleMapper {

    int deleteByPrimaryKey(Integer scheduleId);

    int insert(ClassroomSchedule record);

    int insertSelective(ClassroomSchedule record);

    ClassroomSchedule selectByPrimaryKey(Integer scheduleId);

    int updateByPrimaryKeySelective(ClassroomSchedule record);

    int updateByPrimaryKey(ClassroomSchedule record);

    List<ClassroomSchedule> selectAll();

    List<ClassroomSchedule> selectByPage(@Param("offset") int offset, @Param("limit") int limit,
                                          @Param("classroomId") Integer classroomId, @Param("courseId") Integer courseId,
                                          @Param("semester") String semester);

    int selectCount(@Param("classroomId") Integer classroomId, @Param("courseId") Integer courseId,
                    @Param("semester") String semester);

    List<ClassroomSchedule> selectByClassroomId(@Param("classroomId") Integer classroomId);

    List<ClassroomSchedule> selectByCourseId(@Param("courseId") Integer courseId);

    List<ClassroomSchedule> selectConflictingSchedules(@Param("classroomId") Integer classroomId,
                                                         @Param("dayOfWeek") String dayOfWeek,
                                                         @Param("startSection") String startSection,
                                                         @Param("endSection") String endSection,
                                                         @Param("weeks") String weeks,
                                                         @Param("excludeScheduleId") Integer excludeScheduleId);

    List<ClassroomSchedule> selectByTimeRange(@Param("classroomId") Integer classroomId,
                                                @Param("dayOfWeek") String dayOfWeek,
                                                @Param("startSection") String startSection,
                                                @Param("endSection") String endSection);

    int deleteByCourseId(@Param("courseId") Integer courseId);
}
