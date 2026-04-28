package com.gxjy.entity;

import java.io.Serializable;
import java.util.Date;

public class TrainingPlan implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer planId;
    private Integer majorId;
    private String planName;
    private Integer totalCredits;
    private Integer compulsoryCredits;
    private Integer electiveCredits;
    private Integer startYear;
    private Integer status;
    private Date createTime;
    private Date updateTime;

    private Major major;

    public TrainingPlan() {
    }

    public Integer getPlanId() {
        return planId;
    }

    public void setPlanId(Integer planId) {
        this.planId = planId;
    }

    public Integer getMajorId() {
        return majorId;
    }

    public void setMajorId(Integer majorId) {
        this.majorId = majorId;
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public Integer getTotalCredits() {
        return totalCredits;
    }

    public void setTotalCredits(Integer totalCredits) {
        this.totalCredits = totalCredits;
    }

    public Integer getCompulsoryCredits() {
        return compulsoryCredits;
    }

    public void setCompulsoryCredits(Integer compulsoryCredits) {
        this.compulsoryCredits = compulsoryCredits;
    }

    public Integer getElectiveCredits() {
        return electiveCredits;
    }

    public void setElectiveCredits(Integer electiveCredits) {
        this.electiveCredits = electiveCredits;
    }

    public Integer getStartYear() {
        return startYear;
    }

    public void setStartYear(Integer startYear) {
        this.startYear = startYear;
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

    public Major getMajor() {
        return major;
    }

    public void setMajor(Major major) {
        this.major = major;
    }
}
