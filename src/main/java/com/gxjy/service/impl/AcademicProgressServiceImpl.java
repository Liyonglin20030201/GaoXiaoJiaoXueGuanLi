package com.gxjy.service.impl;

import com.gxjy.dao.ScoreMapper;
import com.gxjy.dao.StudentMapper;
import com.gxjy.dao.TrainingPlanMapper;
import com.gxjy.entity.Score;
import com.gxjy.entity.Student;
import com.gxjy.entity.TrainingPlan;
import com.gxjy.service.AcademicProgressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AcademicProgressServiceImpl implements AcademicProgressService {

    @Autowired
    private ScoreMapper scoreMapper;

    @Autowired
    private StudentMapper studentMapper;

    @Autowired
    private TrainingPlanMapper trainingPlanMapper;

    @Override
    public Map<String, Object> getStudentProgress(Integer studentId) {
        Map<String, Object> result = new HashMap<>();

        Student student = studentMapper.selectByIdWithMajor(studentId);
        if (student == null) {
            result.put("error", "学生不存在");
            return result;
        }

        TrainingPlan trainingPlan = null;
        if (student.getMajor() != null && student.getMajor().getMajorId() != null) {
            trainingPlan = trainingPlanMapper.selectByMajorId(student.getMajor().getMajorId());
        }

        Map<String, Object> creditsMap = calculateCreditsByStudentId(studentId);

        int totalCreditsRequired = trainingPlan != null && trainingPlan.getTotalCredits() != null 
                ? trainingPlan.getTotalCredits() : 160;
        int compulsoryCreditsRequired = trainingPlan != null && trainingPlan.getCompulsoryCredits() != null 
                ? trainingPlan.getCompulsoryCredits() : 100;
        int electiveCreditsRequired = trainingPlan != null && trainingPlan.getElectiveCredits() != null 
                ? trainingPlan.getElectiveCredits() : 60;

        int earnedTotalCredits = (Integer) creditsMap.getOrDefault("totalCredits", 0);
        int earnedCompulsoryCredits = (Integer) creditsMap.getOrDefault("compulsoryCredits", 0);
        int earnedElectiveCredits = (Integer) creditsMap.getOrDefault("electiveCredits", 0);

        double totalProgress = calculateProgress(earnedTotalCredits, totalCreditsRequired);
        double compulsoryProgress = calculateProgress(earnedCompulsoryCredits, compulsoryCreditsRequired);
        double electiveProgress = calculateProgress(earnedElectiveCredits, electiveCreditsRequired);

        boolean compulsoryWarning = earnedCompulsoryCredits < compulsoryCreditsRequired * 0.8;
        boolean electiveWarning = earnedElectiveCredits < electiveCreditsRequired * 0.8;
        boolean totalWarning = earnedTotalCredits < totalCreditsRequired * 0.8;

        result.put("student", student);
        result.put("trainingPlan", trainingPlan);
        result.put("totalCreditsRequired", totalCreditsRequired);
        result.put("compulsoryCreditsRequired", compulsoryCreditsRequired);
        result.put("electiveCreditsRequired", electiveCreditsRequired);
        result.put("earnedTotalCredits", earnedTotalCredits);
        result.put("earnedCompulsoryCredits", earnedCompulsoryCredits);
        result.put("earnedElectiveCredits", earnedElectiveCredits);
        result.put("totalProgress", totalProgress);
        result.put("compulsoryProgress", compulsoryProgress);
        result.put("electiveProgress", electiveProgress);
        result.put("compulsoryWarning", compulsoryWarning);
        result.put("electiveWarning", electiveWarning);
        result.put("totalWarning", totalWarning);
        result.put("creditDetails", creditsMap);

        return result;
    }

    @Override
    public Map<String, Object> calculateCreditsByStudentId(Integer studentId) {
        Map<String, Object> result = new HashMap<>();
        
        List<Score> scores = scoreMapper.selectByStudentIdWithCourse(studentId);
        
        int totalCredits = 0;
        int compulsoryCredits = 0;
        int electiveCredits = 0;
        int passedCourses = 0;
        int failedCourses = 0;
        int totalCourses = 0;

        if (scores != null) {
            for (Score score : scores) {
                if (score.getCourse() != null) {
                    totalCourses++;
                    Integer credits = score.getCourse().getCredits();
                    if (credits == null) credits = 0;
                    
                    Integer isPass = score.getIsPass();
                    if (isPass != null && isPass == 1) {
                        totalCredits += credits;
                        passedCourses++;
                        
                        String courseCode = score.getCourse().getCourseCode();
                        if (courseCode != null && courseCode.startsWith("G")) {
                            compulsoryCredits += credits;
                        } else {
                            electiveCredits += credits;
                        }
                    } else {
                        failedCourses++;
                    }
                }
            }
        }

        result.put("totalCredits", totalCredits);
        result.put("compulsoryCredits", compulsoryCredits);
        result.put("electiveCredits", electiveCredits);
        result.put("passedCourses", passedCourses);
        result.put("failedCourses", failedCourses);
        result.put("totalCourses", totalCourses);

        return result;
    }

    @Override
    public Map<String, Object> getCourseTypeStatistics(Integer studentId) {
        Map<String, Object> result = new HashMap<>();
        
        List<Score> scores = scoreMapper.selectByStudentIdWithCourse(studentId);
        
        int compulsoryCount = 0;
        int electiveCount = 0;
        int compulsoryPassed = 0;
        int electivePassed = 0;
        int compulsoryCreditsPassed = 0;
        int electiveCreditsPassed = 0;

        if (scores != null) {
            for (Score score : scores) {
                if (score.getCourse() != null) {
                    String courseCode = score.getCourse().getCourseCode();
                    Integer credits = score.getCourse().getCredits();
                    if (credits == null) credits = 0;
                    
                    boolean isCompulsory = courseCode != null && courseCode.startsWith("G");
                    Integer isPass = score.getIsPass();
                    
                    if (isCompulsory) {
                        compulsoryCount++;
                        if (isPass != null && isPass == 1) {
                            compulsoryPassed++;
                            compulsoryCreditsPassed += credits;
                        }
                    } else {
                        electiveCount++;
                        if (isPass != null && isPass == 1) {
                            electivePassed++;
                            electiveCreditsPassed += credits;
                        }
                    }
                }
            }
        }

        result.put("compulsoryCount", compulsoryCount);
        result.put("electiveCount", electiveCount);
        result.put("compulsoryPassed", compulsoryPassed);
        result.put("electivePassed", electivePassed);
        result.put("compulsoryCreditsPassed", compulsoryCreditsPassed);
        result.put("electiveCreditsPassed", electiveCreditsPassed);

        return result;
    }

    @Override
    public boolean isGraduationEligible(Integer studentId) {
        Student student = studentMapper.selectByIdWithMajor(studentId);
        if (student == null) return false;

        TrainingPlan trainingPlan = null;
        if (student.getMajor() != null && student.getMajor().getMajorId() != null) {
            trainingPlan = trainingPlanMapper.selectByMajorId(student.getMajor().getMajorId());
        }

        Map<String, Object> creditsMap = calculateCreditsByStudentId(studentId);
        
        int earnedTotalCredits = (Integer) creditsMap.getOrDefault("totalCredits", 0);
        int earnedCompulsoryCredits = (Integer) creditsMap.getOrDefault("compulsoryCredits", 0);
        int earnedElectiveCredits = (Integer) creditsMap.getOrDefault("electiveCredits", 0);

        int totalCreditsRequired = trainingPlan != null && trainingPlan.getTotalCredits() != null 
                ? trainingPlan.getTotalCredits() : 160;
        int compulsoryCreditsRequired = trainingPlan != null && trainingPlan.getCompulsoryCredits() != null 
                ? trainingPlan.getCompulsoryCredits() : 100;
        int electiveCreditsRequired = trainingPlan != null && trainingPlan.getElectiveCredits() != null 
                ? trainingPlan.getElectiveCredits() : 60;

        return earnedTotalCredits >= totalCreditsRequired 
                && earnedCompulsoryCredits >= compulsoryCreditsRequired 
                && earnedElectiveCredits >= electiveCreditsRequired;
    }

    @Override
    public Map<String, Object> getGraduationRequirements(Integer studentId) {
        Map<String, Object> result = new HashMap<>();
        
        Student student = studentMapper.selectByIdWithMajor(studentId);
        if (student == null) {
            result.put("error", "学生不存在");
            return result;
        }

        TrainingPlan trainingPlan = null;
        if (student.getMajor() != null && student.getMajor().getMajorId() != null) {
            trainingPlan = trainingPlanMapper.selectByMajorId(student.getMajor().getMajorId());
        }

        Map<String, Object> creditsMap = calculateCreditsByStudentId(studentId);

        int totalCreditsRequired = trainingPlan != null && trainingPlan.getTotalCredits() != null 
                ? trainingPlan.getTotalCredits() : 160;
        int compulsoryCreditsRequired = trainingPlan != null && trainingPlan.getCompulsoryCredits() != null 
                ? trainingPlan.getCompulsoryCredits() : 100;
        int electiveCreditsRequired = trainingPlan != null && trainingPlan.getElectiveCredits() != null 
                ? trainingPlan.getElectiveCredits() : 60;

        int earnedTotalCredits = (Integer) creditsMap.getOrDefault("totalCredits", 0);
        int earnedCompulsoryCredits = (Integer) creditsMap.getOrDefault("compulsoryCredits", 0);
        int earnedElectiveCredits = (Integer) creditsMap.getOrDefault("electiveCredits", 0);

        result.put("totalCreditsRequired", totalCreditsRequired);
        result.put("compulsoryCreditsRequired", compulsoryCreditsRequired);
        result.put("electiveCreditsRequired", electiveCreditsRequired);
        result.put("earnedTotalCredits", earnedTotalCredits);
        result.put("earnedCompulsoryCredits", earnedCompulsoryCredits);
        result.put("earnedElectiveCredits", earnedElectiveCredits);
        result.put("remainingTotalCredits", Math.max(0, totalCreditsRequired - earnedTotalCredits));
        result.put("remainingCompulsoryCredits", Math.max(0, compulsoryCreditsRequired - earnedCompulsoryCredits));
        result.put("remainingElectiveCredits", Math.max(0, electiveCreditsRequired - earnedElectiveCredits));
        result.put("isGraduationEligible", isGraduationEligible(studentId));
        result.put("trainingPlan", trainingPlan);

        return result;
    }

    private double calculateProgress(int earned, int required) {
        if (required <= 0) return 100.0;
        double progress = ((double) earned / required) * 100;
        return BigDecimal.valueOf(progress).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
