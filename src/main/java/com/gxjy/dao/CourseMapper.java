package com.gxjy.dao;

import com.gxjy.entity.Course;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CourseMapper {
    int deleteByPrimaryKey(Integer courseId);

    int insert(Course record);

    int insertSelective(Course record);

    Course selectByPrimaryKey(Integer courseId);

    int updateByPrimaryKeySelective(Course record);

    int updateByPrimaryKey(Course record);

    List<Course> selectAll();

    List<Course> selectByPage(@Param("offset") int offset, @Param("limit") int limit,
                              @Param("keyword") String keyword, @Param("teacherId") Integer teacherId,
                              @Param("status") Integer status);

    int selectCount(@Param("keyword") String keyword, @Param("teacherId") Integer teacherId,
                    @Param("status") Integer status);

    List<Course> selectByTeacherId(@Param("teacherId") Integer teacherId);

    Course selectByCourseCode(@Param("courseCode") String courseCode);

    Course selectByIdWithTeacher(@Param("courseId") Integer courseId);

    List<Course> selectAvailableCourses(@Param("offset") int offset, @Param("limit") int limit,
                                        @Param("keyword") String keyword);

    int selectAvailableCoursesCount(@Param("keyword") String keyword);

    int updateCurrentStudents(@Param("courseId") Integer courseId, @Param("count") int count);

    int updateStatus(@Param("courseId") Integer courseId, @Param("status") Integer status);
}
