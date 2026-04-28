package com.gxjy.dao;

import com.gxjy.entity.EvaluationResult;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface EvaluationResultMapper {
    
    List<EvaluationResult> selectByEvaluationId(@Param("evaluationId") Integer evaluationId);
    
    EvaluationResult selectByEvaluationAndItem(@Param("evaluationId") Integer evaluationId, @Param("itemId") Integer itemId);
    
    int insert(EvaluationResult record);
    
    int updateByPrimaryKey(EvaluationResult record);
    
    int deleteByEvaluationId(@Param("evaluationId") Integer evaluationId);
}
