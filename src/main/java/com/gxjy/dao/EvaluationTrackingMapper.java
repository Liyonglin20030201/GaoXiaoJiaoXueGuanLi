package com.gxjy.dao;

import com.gxjy.entity.EvaluationTracking;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface EvaluationTrackingMapper {

    EvaluationTracking selectByPrimaryKey(@Param("trackingId") Integer trackingId);

    EvaluationTracking selectByStudentCourse(@Param("studentId") Integer studentId, @Param("courseId") Integer courseId);

    List<EvaluationTracking> selectByStudentId(@Param("studentId") Integer studentId);

    List<EvaluationTracking> selectPendingByStudentId(@Param("studentId") Integer studentId);

    List<EvaluationTracking> selectCompletedByStudentId(@Param("studentId") Integer studentId);

    List<EvaluationTracking> selectByStudentIdWithDetails(@Param("studentId") Integer studentId);

    int insert(EvaluationTracking record);

    int updateByPrimaryKey(EvaluationTracking record);

    int deleteByPrimaryKey(@Param("trackingId") Integer trackingId);

    int countPendingByStudentId(@Param("studentId") Integer studentId);

    int countCompletedByStudentId(@Param("studentId") Integer studentId);

    int updateEvaluationId(@Param("trackingId") Integer trackingId, @Param("evaluationId") Integer evaluationId);

    int updateStatus(@Param("trackingId") Integer trackingId, @Param("status") Integer status);
}
