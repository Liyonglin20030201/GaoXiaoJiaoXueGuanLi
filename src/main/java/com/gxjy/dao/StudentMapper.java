package com.gxjy.dao;

import com.gxjy.entity.Student;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface StudentMapper {
    int deleteByPrimaryKey(Integer studentId);

    int insert(Student record);

    int insertSelective(Student record);

    Student selectByPrimaryKey(Integer studentId);

    int updateByPrimaryKeySelective(Student record);

    int updateByPrimaryKey(Student record);

    Student selectByUserId(@Param("userId") Integer userId);

    Student selectByStudentNo(@Param("studentNo") String studentNo);

    List<Student> selectAll();

    List<Student> selectByPage(@Param("offset") int offset, @Param("limit") int limit,
                                @Param("keyword") String keyword, @Param("majorId") Integer majorId);

    int selectCount(@Param("keyword") String keyword, @Param("majorId") Integer majorId);

    List<Student> selectByMajorId(@Param("majorId") Integer majorId);

    Student selectByIdWithUser(@Param("studentId") Integer studentId);

    Student selectByIdWithMajor(@Param("studentId") Integer studentId);

    int deleteByUserId(@Param("userId") Integer userId);
}
