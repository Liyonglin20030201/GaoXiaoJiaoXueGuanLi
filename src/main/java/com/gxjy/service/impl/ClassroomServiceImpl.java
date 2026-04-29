package com.gxjy.service.impl;

import com.gxjy.dao.ClassroomMapper;
import com.gxjy.dao.ClassroomScheduleMapper;
import com.gxjy.entity.Classroom;
import com.gxjy.entity.ClassroomSchedule;
import com.gxjy.service.ClassroomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class ClassroomServiceImpl implements ClassroomService {

    @Autowired
    private ClassroomMapper classroomMapper;

    @Autowired
    private ClassroomScheduleMapper classroomScheduleMapper;

    @Override
    public Classroom getById(Integer classroomId) {
        return classroomMapper.selectByPrimaryKey(classroomId);
    }

    @Override
    public List<Classroom> getAll() {
        return classroomMapper.selectAll();
    }

    @Override
    public List<Classroom> getByPage(int page, int limit, String keyword, String building, String equipmentType, Integer status) {
        int offset = (page - 1) * limit;
        return classroomMapper.selectByPage(offset, limit, keyword, building, equipmentType, status);
    }

    @Override
    public int getCount(String keyword, String building, String equipmentType, Integer status) {
        return classroomMapper.selectCount(keyword, building, equipmentType, status);
    }

    @Override
    @Transactional
    public boolean save(Classroom classroom) {
        classroom.setCreateTime(new Date());
        classroom.setUpdateTime(new Date());
        if (classroom.getStatus() == null) {
            classroom.setStatus(1);
        }
        return classroomMapper.insert(classroom) > 0;
    }

    @Override
    @Transactional
    public boolean update(Classroom classroom) {
        classroom.setUpdateTime(new Date());
        return classroomMapper.updateByPrimaryKeySelective(classroom) > 0;
    }

    @Override
    @Transactional
    public boolean delete(Integer classroomId) {
        List<ClassroomSchedule> schedules = classroomScheduleMapper.selectByClassroomId(classroomId);
        if (schedules != null && !schedules.isEmpty()) {
            return false;
        }
        return classroomMapper.deleteByPrimaryKey(classroomId) > 0;
    }

    @Override
    @Transactional
    public boolean updateStatus(Integer classroomId, Integer status) {
        return classroomMapper.updateStatus(classroomId, status) > 0;
    }

    @Override
    public Classroom getByClassroomNo(String classroomNo) {
        return classroomMapper.selectByClassroomNo(classroomNo);
    }

    @Override
    public List<Classroom> getByBuilding(String building) {
        return classroomMapper.selectByBuilding(building);
    }

    @Override
    public List<String> getAllBuildings() {
        return classroomMapper.selectAllBuildings();
    }

    @Override
    public List<Classroom> getFreeClassrooms(String building, String dayOfWeek, String startSection, String endSection, String weeks) {
        List<Classroom> allClassrooms;
        if (building != null && !building.isEmpty()) {
            allClassrooms = classroomMapper.selectByBuilding(building);
        } else {
            allClassrooms = classroomMapper.selectAll();
        }

        List<Classroom> freeClassrooms = new ArrayList<>();
        
        for (Classroom classroom : allClassrooms) {
            if (classroom.getStatus() == null || classroom.getStatus() != 1) {
                continue;
            }
            
            List<ClassroomSchedule> schedules = classroomScheduleMapper.selectByTimeRange(
                    classroom.getClassroomId(), dayOfWeek, startSection, endSection
            );
            
            if (schedules == null || schedules.isEmpty()) {
                freeClassrooms.add(classroom);
            }
        }
        
        return freeClassrooms;
    }

    @Override
    public boolean checkConflict(ClassroomSchedule schedule) {
        return checkConflictExclude(schedule, null);
    }

    @Override
    public boolean checkConflictExclude(ClassroomSchedule schedule, Integer excludeScheduleId) {
        if (schedule.getClassroomId() == null) {
            return false;
        }
        
        List<ClassroomSchedule> conflicts = classroomScheduleMapper.selectConflictingSchedules(
                schedule.getClassroomId(),
                schedule.getDayOfWeek(),
                schedule.getStartSection(),
                schedule.getEndSection(),
                schedule.getWeeks(),
                excludeScheduleId
        );
        
        return conflicts != null && !conflicts.isEmpty();
    }

    @Override
    public ClassroomSchedule getScheduleById(Integer scheduleId) {
        return classroomScheduleMapper.selectByPrimaryKey(scheduleId);
    }

    @Override
    public List<ClassroomSchedule> getSchedulesByClassroomId(Integer classroomId) {
        return classroomScheduleMapper.selectByClassroomId(classroomId);
    }

    @Override
    public List<ClassroomSchedule> getSchedulesByCourseId(Integer courseId) {
        return classroomScheduleMapper.selectByCourseId(courseId);
    }

    @Override
    @Transactional
    public boolean saveSchedule(ClassroomSchedule schedule) {
        if (checkConflict(schedule)) {
            return false;
        }
        
        schedule.setCreateTime(new Date());
        schedule.setUpdateTime(new Date());
        if (schedule.getStatus() == null) {
            schedule.setStatus(1);
        }
        
        return classroomScheduleMapper.insert(schedule) > 0;
    }

    @Override
    @Transactional
    public boolean updateSchedule(ClassroomSchedule schedule) {
        if (checkConflictExclude(schedule, schedule.getScheduleId())) {
            return false;
        }
        
        schedule.setUpdateTime(new Date());
        return classroomScheduleMapper.updateByPrimaryKeySelective(schedule) > 0;
    }

    @Override
    @Transactional
    public boolean deleteSchedule(Integer scheduleId) {
        return classroomScheduleMapper.deleteByPrimaryKey(scheduleId) > 0;
    }

    @Override
    public List<ClassroomSchedule> getSchedulesByPage(int page, int limit, Integer classroomId, Integer courseId, String semester) {
        int offset = (page - 1) * limit;
        return classroomScheduleMapper.selectByPage(offset, limit, classroomId, courseId, semester);
    }

    @Override
    public int getSchedulesCount(Integer classroomId, Integer courseId, String semester) {
        return classroomScheduleMapper.selectCount(classroomId, courseId, semester);
    }
}
