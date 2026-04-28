package com.gxjy.service.impl;

import com.gxjy.dao.CourseMapper;
import com.gxjy.dao.CourseSelectionMapper;
import com.gxjy.entity.Course;
import com.gxjy.entity.CourseSelection;
import com.gxjy.service.CourseSelectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@Transactional
public class CourseSelectionServiceImpl implements CourseSelectionService {

    @Autowired
    private CourseSelectionMapper courseSelectionMapper;

    @Autowired
    private CourseMapper courseMapper;

    @Override
    @Transactional(readOnly = true)
    public CourseSelection getById(Integer selectionId) {
        return courseSelectionMapper.selectByPrimaryKey(selectionId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseSelection> getByStudentId(Integer studentId) {
        return courseSelectionMapper.selectByStudentId(studentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseSelection> getByCourseId(Integer courseId) {
        return courseSelectionMapper.selectByCourseId(courseId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseSelection> getByStudentIdWithCourse(Integer studentId) {
        return courseSelectionMapper.selectByStudentIdWithCourse(studentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseSelection> getByCourseIdWithStudent(Integer courseId) {
        return courseSelectionMapper.selectByCourseIdWithStudent(courseId);
    }

    @Override
    @Transactional(readOnly = true)
    public CourseSelection getByStudentAndCourse(Integer studentId, Integer courseId) {
        return courseSelectionMapper.selectByStudentAndCourse(studentId, courseId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean selectCourse(Integer studentId, Integer courseId) {
        CourseSelection existing = courseSelectionMapper.selectByStudentAndCourse(studentId, courseId);
        if (existing != null && existing.getStatus() == 1) {
            return false;
        }
        
        Course course = courseMapper.selectByPrimaryKey(courseId);
        if (course == null || course.getCurrentStudents() >= course.getMaxStudents()) {
            return false;
        }
        
        if (existing != null && existing.getStatus() == 0) {
            courseSelectionMapper.updateStatus(existing.getSelectionId(), 1);
        } else {
            CourseSelection selection = new CourseSelection();
            selection.setStudentId(studentId);
            selection.setCourseId(courseId);
            selection.setSelectionTime(new Date());
            selection.setStatus(1);
            courseSelectionMapper.insertSelective(selection);
        }
        
        courseMapper.updateCurrentStudents(courseId, 1);
        
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean dropCourse(Integer studentId, Integer courseId) {
        CourseSelection existing = courseSelectionMapper.selectByStudentAndCourse(studentId, courseId);
        if (existing == null || existing.getStatus() == 0) {
            return false;
        }
        
        courseSelectionMapper.updateStatus(existing.getSelectionId(), 0);
        courseMapper.updateCurrentStudents(courseId, -1);
        
        return true;
    }

    @Override
    public boolean save(CourseSelection selection) {
        return courseSelectionMapper.insertSelective(selection) > 0;
    }

    @Override
    public boolean update(CourseSelection selection) {
        return courseSelectionMapper.updateByPrimaryKeySelective(selection) > 0;
    }

    @Override
    public boolean delete(Integer selectionId) {
        return courseSelectionMapper.deleteByPrimaryKey(selectionId) > 0;
    }
}
