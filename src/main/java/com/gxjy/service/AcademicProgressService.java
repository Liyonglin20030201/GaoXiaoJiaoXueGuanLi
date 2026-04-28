package com.gxjy.service;

import java.util.Map;

public interface AcademicProgressService {
    
    Map<String, Object> getStudentProgress(Integer studentId);
    
    Map<String, Object> calculateCreditsByStudentId(Integer studentId);
    
    Map<String, Object> getCourseTypeStatistics(Integer studentId);
    
    boolean isGraduationEligible(Integer studentId);
    
    Map<String, Object> getGraduationRequirements(Integer studentId);
}
