package com.gxjy.service;

import com.gxjy.entity.Course;
import java.util.List;

public interface CourseService {
    Course getById(Integer courseId);
    
    Course getByIdWithTeacher(Integer courseId);
    
    List<Course> getAll();
    
    List<Course> getByPage(int page, int limit, String keyword, Integer teacherId, Integer status);
    
    int getCount(String keyword, Integer teacherId, Integer status);
    
    List<Course> getAvailableCourses(int page, int limit, String keyword);
    
    int getAvailableCoursesCount(String keyword);
    
    List<Course> getByTeacherId(Integer teacherId);
    
    boolean save(Course course);
    
    boolean update(Course course);
    
    boolean delete(Integer courseId);
    
    boolean updateStatus(Integer courseId, Integer status);
    
    boolean updateCurrentStudents(Integer courseId, int count);
}
