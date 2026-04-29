package com.gxjy.dao;

import com.gxjy.entity.TeachingMaterial;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TeachingMaterialMapper {
    int deleteByPrimaryKey(Integer materialId);

    int insert(TeachingMaterial record);

    int insertSelective(TeachingMaterial record);

    TeachingMaterial selectByPrimaryKey(Integer materialId);

    int updateByPrimaryKeySelective(TeachingMaterial record);

    int updateByPrimaryKey(TeachingMaterial record);

    List<TeachingMaterial> selectByCourseId(@Param("courseId") Integer courseId);

    List<TeachingMaterial> selectByTeacherId(@Param("teacherId") Integer teacherId);

    List<TeachingMaterial> selectByCourseIdWithTeacher(@Param("courseId") Integer courseId);

    List<TeachingMaterial> selectByStudentId(@Param("studentId") Integer studentId);

    int deleteByCourseId(@Param("courseId") Integer courseId);

    int updateStatus(@Param("materialId") Integer materialId, @Param("status") Integer status);

    int incrementDownloadCount(@Param("materialId") Integer materialId);
}
