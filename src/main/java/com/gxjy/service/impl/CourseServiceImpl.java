package com.gxjy.service.impl;

import com.gxjy.dao.CourseMapper;
import com.gxjy.entity.Course;
import com.gxjy.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CourseServiceImpl implements CourseService {

    @Autowired
    private CourseMapper courseMapper;

    @Override
    @Transactional(readOnly = true)
    public Course getById(Integer courseId) {
        return courseMapper.selectByPrimaryKey(courseId);
    }

    @Override
    @Transactional(readOnly = true)
    public Course getByIdWithTeacher(Integer courseId) {
        return courseMapper.selectByIdWithTeacher(courseId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Course> getAll() {
        return courseMapper.selectAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Course> getByPage(int page, int limit, String keyword, Integer teacherId, Integer status) {
        int offset = (page - 1) * limit;
        return courseMapper.selectByPage(offset, limit, keyword, teacherId, status);
    }

    @Override
    @Transactional(readOnly = true)
    public int getCount(String keyword, Integer teacherId, Integer status) {
        return courseMapper.selectCount(keyword, teacherId, status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Course> getAvailableCourses(int page, int limit, String keyword) {
        int offset = (page - 1) * limit;
        return courseMapper.selectAvailableCourses(offset, limit, keyword);
    }

    @Override
    @Transactional(readOnly = true)
    public int getAvailableCoursesCount(String keyword) {
        return courseMapper.selectAvailableCoursesCount(keyword);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Course> getByTeacherId(Integer teacherId) {
        return courseMapper.selectByTeacherId(teacherId);
    }

    @Override
    public boolean save(Course course) {
        return courseMapper.insertSelective(course) > 0;
    }

    @Override
    public boolean update(Course course) {
        return courseMapper.updateByPrimaryKeySelective(course) > 0;
    }

    @Override
    public boolean delete(Integer courseId) {
        return courseMapper.deleteByPrimaryKey(courseId) > 0;
    }

    @Override
    public boolean updateStatus(Integer courseId, Integer status) {
        return courseMapper.updateStatus(courseId, status) > 0;
    }

    @Override
    public boolean updateCurrentStudents(Integer courseId, int count) {
        return courseMapper.updateCurrentStudents(courseId, count) > 0;
    }
}
