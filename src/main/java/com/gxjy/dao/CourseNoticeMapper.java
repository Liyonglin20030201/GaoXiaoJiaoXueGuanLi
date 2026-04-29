package com.gxjy.dao;

import com.gxjy.entity.CourseNotice;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CourseNoticeMapper {
    int deleteByPrimaryKey(Integer noticeId);

    int insert(CourseNotice record);

    int insertSelective(CourseNotice record);

    CourseNotice selectByPrimaryKey(Integer noticeId);

    int updateByPrimaryKeySelective(CourseNotice record);

    int updateByPrimaryKeyWithBLOBs(CourseNotice record);

    int updateByPrimaryKey(CourseNotice record);

    List<CourseNotice> selectByCourseId(@Param("courseId") Integer courseId);

    List<CourseNotice> selectByTeacherId(@Param("teacherId") Integer teacherId);

    List<CourseNotice> selectByCourseIdWithTeacher(@Param("courseId") Integer courseId);

    List<CourseNotice> selectByStudentId(@Param("studentId") Integer studentId);

    int deleteByCourseId(@Param("courseId") Integer courseId);

    int updateStatus(@Param("noticeId") Integer noticeId, @Param("status") Integer status);

    int updateIsTop(@Param("noticeId") Integer noticeId, @Param("isTop") Integer isTop);
}
