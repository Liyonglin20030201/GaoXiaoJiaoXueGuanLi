package com.gxjy.dao;

import com.gxjy.entity.TrainingPlan;
import org.apache.ibatis.annotations.Param;

public interface TrainingPlanMapper {
    
    TrainingPlan selectByPrimaryKey(@Param("planId") Integer planId);
    
    TrainingPlan selectByMajorId(@Param("majorId") Integer majorId);
    
    int insert(TrainingPlan record);
    
    int updateByPrimaryKey(TrainingPlan record);
    
    int deleteByPrimaryKey(@Param("planId") Integer planId);
}
