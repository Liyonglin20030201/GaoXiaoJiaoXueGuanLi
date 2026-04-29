package com.gxjy.service;

import com.gxjy.entity.Score;
import java.util.List;

public interface ScoreService {
    Score getById(Integer scoreId);
    
    List<Score> getByStudentId(Integer studentId);
    
    List<Score> getByCourseId(Integer courseId);
    
    List<Score> getByStudentIdWithCourse(Integer studentId);
    
    List<Score> getByCourseIdWithStudent(Integer courseId);
    
    Score getByStudentAndCourse(Integer studentId, Integer courseId);
    
    boolean save(Score score);
    
    boolean update(Score score);
    
    boolean delete(Integer scoreId);
    
    boolean updateScore(Integer scoreId, java.math.BigDecimal usualScore, 
                        java.math.BigDecimal finalScore, java.math.BigDecimal totalScore,
                        String scoreLevel, Integer isPass);
}
