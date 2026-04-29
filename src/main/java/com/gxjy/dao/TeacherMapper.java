package com.gxjy.dao;

import com.gxjy.entity.Teacher;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TeacherMapper {
    int deleteByPrimaryKey(Integer teacherId);

    int insert(Teacher record);

    int insertSelective(Teacher record);

    Teacher selectByPrimaryKey(Integer teacherId);

    int updateByPrimaryKeySelective(Teacher record);

    int updateByPrimaryKey(Teacher record);

    Teacher selectByUserId(@Param("userId") Integer userId);

    Teacher selectByTeacherNo(@Param("teacherNo") String teacherNo);

    List<Teacher> selectAll();

    List<Teacher> selectByPage(@Param("offset") int offset, @Param("limit") int limit,
                                @Param("keyword") String keyword, @Param("deptId") Integer deptId);

    int selectCount(@Param("keyword") String keyword, @Param("deptId") Integer deptId);

    List<Teacher> selectByDeptId(@Param("deptId") Integer deptId);

    Teacher selectByIdWithUser(@Param("teacherId") Integer teacherId);

    Teacher selectByIdWithDepartment(@Param("teacherId") Integer teacherId);

    int deleteByUserId(@Param("userId") Integer userId);
}
