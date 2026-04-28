package com.gxjy.service.impl;

import com.gxjy.dao.StudentMapper;
import com.gxjy.entity.Student;
import com.gxjy.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class StudentServiceImpl implements StudentService {

    @Autowired
    private StudentMapper studentMapper;

    @Override
    @Transactional(readOnly = true)
    public Student getById(Integer studentId) {
        return studentMapper.selectByPrimaryKey(studentId);
    }

    @Override
    @Transactional(readOnly = true)
    public Student getByUserId(Integer userId) {
        return studentMapper.selectByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Student getByStudentNo(String studentNo) {
        return studentMapper.selectByStudentNo(studentNo);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> getAll() {
        return studentMapper.selectAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> getByPage(int page, int limit, String keyword, Integer majorId) {
        int offset = (page - 1) * limit;
        return studentMapper.selectByPage(offset, limit, keyword, majorId);
    }

    @Override
    @Transactional(readOnly = true)
    public int getCount(String keyword, Integer majorId) {
        return studentMapper.selectCount(keyword, majorId);
    }

    @Override
    public boolean save(Student student) {
        return studentMapper.insertSelective(student) > 0;
    }

    @Override
    public boolean update(Student student) {
        return studentMapper.updateByPrimaryKeySelective(student) > 0;
    }

    @Override
    public boolean delete(Integer studentId) {
        return studentMapper.deleteByPrimaryKey(studentId) > 0;
    }

    @Override
    public boolean deleteByUserId(Integer userId) {
        return studentMapper.deleteByUserId(userId) > 0;
    }

    @Override
    @Transactional(readOnly = true)
    public Student getByIdWithUser(Integer studentId) {
        return studentMapper.selectByIdWithUser(studentId);
    }

    @Override
    @Transactional(readOnly = true)
    public Student getByIdWithMajor(Integer studentId) {
        return studentMapper.selectByIdWithMajor(studentId);
    }
}
