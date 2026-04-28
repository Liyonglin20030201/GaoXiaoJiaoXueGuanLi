package com.gxjy.service;

import com.gxjy.entity.CourseSelection;
import java.util.List;

public interface CourseSelectionService {
    CourseSelection getById(Integer selectionId);
    
    List<CourseSelection> getByStudentId(Integer studentId);
    
    List<CourseSelection> getByCourseId(Integer courseId);
    
    List<CourseSelection> getByStudentIdWithCourse(Integer studentId);
    
    List<CourseSelection> getByCourseIdWithStudent(Integer courseId);
    
    CourseSelection getByStudentAndCourse(Integer studentId, Integer courseId);
    
    boolean selectCourse(Integer studentId, Integer courseId);
    
    boolean dropCourse(Integer studentId, Integer courseId);
    
    boolean save(CourseSelection selection);
    
    boolean update(CourseSelection selection);
    
    boolean delete(Integer selectionId);
}
