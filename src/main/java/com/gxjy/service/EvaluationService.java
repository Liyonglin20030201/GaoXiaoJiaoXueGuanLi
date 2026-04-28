package com.gxjy.service;

import com.gxjy.entity.Evaluation;
import com.gxjy.entity.EvaluationItem;
import com.gxjy.entity.EvaluationResult;
import com.gxjy.entity.EvaluationTracking;

import java.util.List;
import java.util.Map;

public interface EvaluationService {
    
    List<EvaluationItem> getActiveEvaluationItems();
    
    List<EvaluationTracking> getPendingEvaluationsByStudentId(Integer studentId);
    
    List<EvaluationTracking> getCompletedEvaluationsByStudentId(Integer studentId);
    
    Evaluation getEvaluationById(Integer evaluationId);
    
    EvaluationTracking getTrackingByStudentAndCourse(Integer studentId, Integer courseId);
    
    boolean submitEvaluation(Integer trackingId, List<Map<String, Object>> results);
    
    boolean createEvaluationTracking(Integer studentId, Integer courseId, Integer teacherId);
    
    boolean hasStudentCompletedEvaluation(Integer studentId, Integer courseId);
    
    int countPendingEvaluations(Integer studentId);
    
    int countCompletedEvaluations(Integer studentId);
    
    List<EvaluationResult> getEvaluationResults(Integer evaluationId);
    
    Map<String, Object> calculateTeacherAverageScore(Integer teacherId);
    
    String generateAnonymousCode();
}
