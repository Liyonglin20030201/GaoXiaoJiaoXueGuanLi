package com.gxjy.service;

import com.gxjy.entity.Student;
import java.util.List;

public interface StudentService {
    Student getById(Integer studentId);
    
    Student getByUserId(Integer userId);
    
    Student getByStudentNo(String studentNo);
    
    List<Student> getAll();
    
    List<Student> getByPage(int page, int limit, String keyword, Integer majorId);
    
    int getCount(String keyword, Integer majorId);
    
    boolean save(Student student);
    
    boolean update(Student student);
    
    boolean delete(Integer studentId);
    
    boolean deleteByUserId(Integer userId);
    
    Student getByIdWithUser(Integer studentId);
    
    Student getByIdWithMajor(Integer studentId);
}
