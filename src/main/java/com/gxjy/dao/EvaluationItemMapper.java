package com.gxjy.dao;

import com.gxjy.entity.EvaluationItem;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface EvaluationItemMapper {
    
    List<EvaluationItem> selectAllActive();
    
    EvaluationItem selectByPrimaryKey(@Param("itemId") Integer itemId);
    
    int insert(EvaluationItem record);
    
    int updateByPrimaryKey(EvaluationItem record);
    
    int deleteByPrimaryKey(@Param("itemId") Integer itemId);
}
