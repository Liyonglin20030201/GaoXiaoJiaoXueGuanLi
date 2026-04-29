package com.gxjy.entity;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

public class Classroom implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer classroomId;
    private String classroomNo;
    private String building;
    private String floor;
    private Integer capacity;
    private String equipmentType;
    private String description;
    private Integer status;
    private Date createTime;
    private Date updateTime;

    private List<ClassroomSchedule> schedules;

    public Classroom() {
    }

    public Integer getClassroomId() {
        return classroomId;
    }

    public void setClassroomId(Integer classroomId) {
        this.classroomId = classroomId;
    }

    public String getClassroomNo() {
        return classroomNo;
    }

    public void setClassroomNo(String classroomNo) {
        this.classroomNo = classroomNo;
    }

    public String getBuilding() {
        return building;
    }

    public void setBuilding(String building) {
        this.building = building;
    }

    public String getFloor() {
        return floor;
    }

    public void setFloor(String floor) {
        this.floor = floor;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public String getEquipmentType() {
        return equipmentType;
    }

    public void setEquipmentType(String equipmentType) {
        this.equipmentType = equipmentType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public List<ClassroomSchedule> getSchedules() {
        return schedules;
    }

    public void setSchedules(List<ClassroomSchedule> schedules) {
        this.schedules = schedules;
    }
}
