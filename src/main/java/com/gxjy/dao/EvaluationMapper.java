package com.gxjy.dao;

import com.gxjy.entity.Evaluation;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface EvaluationMapper {
    
    Evaluation selectByPrimaryKey(@Param("evaluationId") Integer evaluationId);
    
    Evaluation selectByStudentCourse(@Param("studentId") Integer studentId, @Param("courseId") Integer courseId);
    
    List<Evaluation> selectByStudentId(@Param("studentId") Integer studentId);
    
    List<Evaluation> selectByTeacherId(@Param("teacherId") Integer teacherId);
    
    List<Evaluation> selectByCourseId(@Param("courseId") Integer courseId);
    
    List<Evaluation> selectPendingByStudentId(@Param("studentId") Integer studentId);
    
    List<Evaluation> selectWithDetailsByStudentId(@Param("studentId") Integer studentId);
    
    int insert(Evaluation record);
    
    int updateByPrimaryKey(Evaluation record);
    
    int deleteByPrimaryKey(@Param("evaluationId") Integer evaluationId);
    
    int countPendingByStudentId(@Param("studentId") Integer studentId);
    
    int countCompletedByStudentId(@Param("studentId") Integer studentId);
}
