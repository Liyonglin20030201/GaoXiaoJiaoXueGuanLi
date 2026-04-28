package com.gxjy.dao;

import com.gxjy.entity.CourseSelection;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CourseSelectionMapper {
    int deleteByPrimaryKey(Integer selectionId);

    int insert(CourseSelection record);

    int insertSelective(CourseSelection record);

    CourseSelection selectByPrimaryKey(Integer selectionId);

    int updateByPrimaryKeySelective(CourseSelection record);

    int updateByPrimaryKey(CourseSelection record);

    List<CourseSelection> selectByStudentId(@Param("studentId") Integer studentId);

    List<CourseSelection> selectByCourseId(@Param("courseId") Integer courseId);

    CourseSelection selectByStudentAndCourse(@Param("studentId") Integer studentId,
                                               @Param("courseId") Integer courseId);

    List<CourseSelection> selectByStudentIdWithCourse(@Param("studentId") Integer studentId);

    List<CourseSelection> selectByCourseIdWithStudent(@Param("courseId") Integer courseId);

    int deleteByStudentAndCourse(@Param("studentId") Integer studentId,
                                  @Param("courseId") Integer courseId);

    int updateStatus(@Param("selectionId") Integer selectionId, @Param("status") Integer status);

    int selectCountByCourseId(@Param("courseId") Integer courseId);

    int selectTotalCount();
}
