package com.gxjy.service.impl;

import com.gxjy.dao.EvaluationItemMapper;
import com.gxjy.dao.EvaluationMapper;
import com.gxjy.dao.EvaluationResultMapper;
import com.gxjy.dao.EvaluationTrackingMapper;
import com.gxjy.entity.Evaluation;
import com.gxjy.entity.EvaluationItem;
import com.gxjy.entity.EvaluationResult;
import com.gxjy.entity.EvaluationTracking;
import com.gxjy.service.EvaluationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class EvaluationServiceImpl implements EvaluationService {

    @Autowired
    private EvaluationItemMapper evaluationItemMapper;

    @Autowired
    private EvaluationMapper evaluationMapper;

    @Autowired
    private EvaluationResultMapper evaluationResultMapper;

    @Autowired
    private EvaluationTrackingMapper evaluationTrackingMapper;

    @Override
    public List<EvaluationItem> getActiveEvaluationItems() {
        return evaluationItemMapper.selectAllActive();
    }

    @Override
    public List<EvaluationTracking> getPendingEvaluationsByStudentId(Integer studentId) {
        return evaluationTrackingMapper.selectPendingByStudentId(studentId);
    }

    @Override
    public List<EvaluationTracking> getCompletedEvaluationsByStudentId(Integer studentId) {
        return evaluationTrackingMapper.selectCompletedByStudentId(studentId);
    }

    @Override
    public Evaluation getEvaluationById(Integer evaluationId) {
        return evaluationMapper.selectByPrimaryKey(evaluationId);
    }

    @Override
    public EvaluationTracking getTrackingByStudentAndCourse(Integer studentId, Integer courseId) {
        return evaluationTrackingMapper.selectByStudentCourse(studentId, courseId);
    }

    @Override
    @Transactional
    public boolean submitEvaluation(Integer trackingId, List<Map<String, Object>> results) {
        EvaluationTracking tracking = evaluationTrackingMapper.selectByPrimaryKey(trackingId);
        if (tracking == null || (tracking.getStatus() != null && tracking.getStatus() == 1)) {
            return false;
        }

        List<EvaluationItem> activeItems = evaluationItemMapper.selectAllActive();
        Map<Integer, EvaluationItem> itemMap = new HashMap<>();
        for (EvaluationItem item : activeItems) {
            itemMap.put(item.getItemId(), item);
        }

        Evaluation evaluation = new Evaluation();
        evaluation.setAnonymousCode(generateAnonymousCode());
        evaluation.setCourseId(tracking.getCourseId());
        evaluation.setTeacherId(tracking.getTeacherId());
        evaluation.setStatus(1);
        evaluation.setCreateTime(new Date());
        evaluation.setUpdateTime(new Date());
        evaluation.setSubmitTime(new Date());

        BigDecimal totalScore = BigDecimal.ZERO;
        BigDecimal totalWeight = BigDecimal.ZERO;

        evaluationMapper.insert(evaluation);

        for (Map<String, Object> result : results) {
            Integer itemId = (Integer) result.get("itemId");
            EvaluationItem item = itemMap.get(itemId);
            if (item == null) continue;

            EvaluationResult evalResult = new EvaluationResult();
            evalResult.setEvaluationId(evaluation.getEvaluationId());
            evalResult.setItemId(itemId);
            evalResult.setCreateTime(new Date());

            if ("SCORE".equals(item.getItemType())) {
                Integer score = (Integer) result.get("score");
                if (score == null) {
                    score = 0;
                }
                evalResult.setScore(score);
                
                if (score != null && score > 0) {
                    BigDecimal scoreDecimal = BigDecimal.valueOf(score);
                    BigDecimal weight = item.getItemWeight() != null ? item.getItemWeight() : BigDecimal.ONE;
                    totalScore = totalScore.add(scoreDecimal.multiply(weight));
                    totalWeight = totalWeight.add(weight);
                }
            } else {
                String textContent = (String) result.get("textContent");
                evalResult.setTextContent(textContent);
            }

            evaluationResultMapper.insert(evalResult);
        }

        if (totalWeight.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal avgScore = totalScore.divide(totalWeight, 2, RoundingMode.HALF_UP);
            evaluation.setTotalScore(avgScore);
            evaluationMapper.updateByPrimaryKey(evaluation);
        }

        tracking.setEvaluationId(evaluation.getEvaluationId());
        tracking.setStatus(1);
        tracking.setUpdateTime(new Date());
        evaluationTrackingMapper.updateByPrimaryKey(tracking);

        return true;
    }

    @Override
    @Transactional
    public boolean createEvaluationTracking(Integer studentId, Integer courseId, Integer teacherId) {
        EvaluationTracking existing = evaluationTrackingMapper.selectByStudentCourse(studentId, courseId);
        if (existing != null) {
            return false;
        }

        EvaluationTracking tracking = new EvaluationTracking();
        tracking.setStudentId(studentId);
        tracking.setCourseId(courseId);
        tracking.setTeacherId(teacherId);
        tracking.setStatus(0);
        tracking.setCreateTime(new Date());
        tracking.setUpdateTime(new Date());
        
        evaluationTrackingMapper.insert(tracking);
        return true;
    }

    @Override
    public boolean hasStudentCompletedEvaluation(Integer studentId, Integer courseId) {
        EvaluationTracking tracking = evaluationTrackingMapper.selectByStudentCourse(studentId, courseId);
        return tracking != null && tracking.getStatus() != null && tracking.getStatus() == 1;
    }

    @Override
    public int countPendingEvaluations(Integer studentId) {
        return evaluationTrackingMapper.countPendingByStudentId(studentId);
    }

    @Override
    public int countCompletedEvaluations(Integer studentId) {
        return evaluationTrackingMapper.countCompletedByStudentId(studentId);
    }

    @Override
    public List<EvaluationResult> getEvaluationResults(Integer evaluationId) {
        return evaluationResultMapper.selectByEvaluationId(evaluationId);
    }

    @Override
    public Map<String, Object> calculateTeacherAverageScore(Integer teacherId) {
        List<Evaluation> evaluations = evaluationMapper.selectByTeacherId(teacherId);
        Map<String, Object> result = new HashMap<>();
        
        if (evaluations == null || evaluations.isEmpty()) {
            result.put("totalEvaluations", 0);
            result.put("averageScore", BigDecimal.ZERO);
            result.put("evaluations", Collections.emptyList());
            return result;
        }

        BigDecimal totalScore = BigDecimal.ZERO;
        int count = 0;

        for (Evaluation eval : evaluations) {
            if (eval.getTotalScore() != null) {
                totalScore = totalScore.add(eval.getTotalScore());
                count++;
            }
        }

        result.put("totalEvaluations", count);
        result.put("evaluations", evaluations);
        if (count > 0) {
            result.put("averageScore", totalScore.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP));
        } else {
            result.put("averageScore", BigDecimal.ZERO);
        }

        return result;
    }

    @Override
    public String generateAnonymousCode() {
        String timestamp = String.valueOf(System.currentTimeMillis());
        String random = String.format("%04d", new Random().nextInt(10000));
        return "EVAL-" + timestamp.substring(timestamp.length() - 8) + "-" + random;
    }
}
