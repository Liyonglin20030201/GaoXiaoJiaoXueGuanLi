package com.gxjy.service.impl;

import com.gxjy.dao.EvaluationItemMapper;
import com.gxjy.dao.EvaluationMapper;
import com.gxjy.dao.EvaluationResultMapper;
import com.gxjy.entity.Evaluation;
import com.gxjy.entity.EvaluationItem;
import com.gxjy.entity.EvaluationResult;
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

    @Override
    public List<EvaluationItem> getActiveEvaluationItems() {
        return evaluationItemMapper.selectAllActive();
    }

    @Override
    public List<Evaluation> getPendingEvaluationsByStudentId(Integer studentId) {
        return evaluationMapper.selectPendingByStudentId(studentId);
    }

    @Override
    public List<Evaluation> getCompletedEvaluationsByStudentId(Integer studentId) {
        return evaluationMapper.selectWithDetailsByStudentId(studentId).stream()
                .filter(e -> e.getStatus() != null && e.getStatus() == 1)
                .toList();
    }

    @Override
    public Evaluation getEvaluationById(Integer evaluationId) {
        return evaluationMapper.selectByPrimaryKey(evaluationId);
    }

    @Override
    public Evaluation getEvaluationByStudentAndCourse(Integer studentId, Integer courseId) {
        return evaluationMapper.selectByStudentCourse(studentId, courseId);
    }

    @Override
    @Transactional
    public boolean submitEvaluation(Integer evaluationId, List<Map<String, Object>> results) {
        Evaluation evaluation = evaluationMapper.selectByPrimaryKey(evaluationId);
        if (evaluation == null || (evaluation.getStatus() != null && evaluation.getStatus() == 1)) {
            return false;
        }

        List<EvaluationItem> activeItems = evaluationItemMapper.selectAllActive();
        Map<Integer, EvaluationItem> itemMap = new HashMap<>();
        for (EvaluationItem item : activeItems) {
            itemMap.put(item.getItemId(), item);
        }

        evaluationResultMapper.deleteByEvaluationId(evaluationId);

        BigDecimal totalScore = BigDecimal.ZERO;
        BigDecimal totalWeight = BigDecimal.ZERO;

        for (Map<String, Object> result : results) {
            Integer itemId = (Integer) result.get("itemId");
            EvaluationItem item = itemMap.get(itemId);
            if (item == null) continue;

            EvaluationResult evalResult = new EvaluationResult();
            evalResult.setEvaluationId(evaluationId);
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
        }
        
        evaluation.setStatus(1);
        evaluation.setSubmitTime(new Date());
        evaluation.setUpdateTime(new Date());
        evaluationMapper.updateByPrimaryKey(evaluation);

        return true;
    }

    @Override
    @Transactional
    public boolean createEvaluationRecord(Integer studentId, Integer courseId, Integer teacherId) {
        Evaluation existing = evaluationMapper.selectByStudentCourse(studentId, courseId);
        if (existing != null) {
            return false;
        }

        Evaluation evaluation = new Evaluation();
        evaluation.setStudentId(studentId);
        evaluation.setCourseId(courseId);
        evaluation.setTeacherId(teacherId);
        evaluation.setStatus(0);
        evaluation.setCreateTime(new Date());
        evaluation.setUpdateTime(new Date());
        
        evaluationMapper.insert(evaluation);
        return true;
    }

    @Override
    public boolean hasStudentCompletedEvaluation(Integer studentId, Integer courseId) {
        Evaluation evaluation = evaluationMapper.selectByStudentCourse(studentId, courseId);
        return evaluation != null && evaluation.getStatus() != null && evaluation.getStatus() == 1;
    }

    @Override
    public int countPendingEvaluations(Integer studentId) {
        return evaluationMapper.countPendingByStudentId(studentId);
    }

    @Override
    public int countCompletedEvaluations(Integer studentId) {
        return evaluationMapper.countCompletedByStudentId(studentId);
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
        if (count > 0) {
            result.put("averageScore", totalScore.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP));
        } else {
            result.put("averageScore", BigDecimal.ZERO);
        }

        return result;
    }
}
