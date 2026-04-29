package com.gxjy.service;

import com.gxjy.entity.Classroom;
import com.gxjy.entity.ClassroomSchedule;

import java.util.List;
import java.util.Map;

public interface ClassroomService {

    Classroom getById(Integer classroomId);

    List<Classroom> getAll();

    List<Classroom> getByPage(int page, int limit, String keyword, String building, String equipmentType, Integer status);

    int getCount(String keyword, String building, String equipmentType, Integer status);

    boolean save(Classroom classroom);

    boolean update(Classroom classroom);

    boolean delete(Integer classroomId);

    boolean updateStatus(Integer classroomId, Integer status);

    Classroom getByClassroomNo(String classroomNo);

    List<Classroom> getByBuilding(String building);

    List<String> getAllBuildings();

    List<Classroom> getFreeClassrooms(String building, String dayOfWeek, String startSection, String endSection, String weeks);

    boolean checkConflict(ClassroomSchedule schedule);

    boolean checkConflictExclude(ClassroomSchedule schedule, Integer excludeScheduleId);

    ClassroomSchedule getScheduleById(Integer scheduleId);

    List<ClassroomSchedule> getSchedulesByClassroomId(Integer classroomId);

    List<ClassroomSchedule> getSchedulesByCourseId(Integer courseId);

    boolean saveSchedule(ClassroomSchedule schedule);

    boolean updateSchedule(ClassroomSchedule schedule);

    boolean deleteSchedule(Integer scheduleId);

    List<ClassroomSchedule> getSchedulesByPage(int page, int limit, Integer classroomId, Integer courseId, String semester);

    int getSchedulesCount(Integer classroomId, Integer courseId, String semester);
}
