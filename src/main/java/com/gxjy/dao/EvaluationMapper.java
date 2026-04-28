package com.gxjy.dao;

import com.gxjy.entity.Evaluation;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface EvaluationMapper {
    
    Evaluation selectByPrimaryKey(@Param("evaluationId") Integer evaluationId);
    
    List<Evaluation> selectByTeacherId(@Param("teacherId") Integer teacherId);
    
    List<Evaluation> selectByCourseId(@Param("courseId") Integer courseId);
    
    int insert(Evaluation record);
    
    int updateByPrimaryKey(Evaluation record);
    
    int deleteByPrimaryKey(@Param("evaluationId") Integer evaluationId);
}
