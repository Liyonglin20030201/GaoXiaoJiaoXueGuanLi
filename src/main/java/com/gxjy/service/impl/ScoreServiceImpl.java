package com.gxjy.service.impl;

import com.gxjy.dao.ScoreMapper;
import com.gxjy.entity.Score;
import com.gxjy.service.ScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class ScoreServiceImpl implements ScoreService {

    @Autowired
    private ScoreMapper scoreMapper;

    @Override
    @Transactional(readOnly = true)
    public Score getById(Integer scoreId) {
        return scoreMapper.selectByPrimaryKey(scoreId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Score> getByStudentId(Integer studentId) {
        return scoreMapper.selectByStudentId(studentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Score> getByCourseId(Integer courseId) {
        return scoreMapper.selectByCourseId(courseId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Score> getByStudentIdWithCourse(Integer studentId) {
        return scoreMapper.selectByStudentIdWithCourse(studentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Score> getByCourseIdWithStudent(Integer courseId) {
        return scoreMapper.selectByCourseIdWithStudent(courseId);
    }

    @Override
    @Transactional(readOnly = true)
    public Score getByStudentAndCourse(Integer studentId, Integer courseId) {
        return scoreMapper.selectByStudentAndCourse(studentId, courseId);
    }

    @Override
    public boolean save(Score score) {
        calculateScoreInfo(score);
        return scoreMapper.insertSelective(score) > 0;
    }

    @Override
    public boolean update(Score score) {
        calculateScoreInfo(score);
        return scoreMapper.updateByPrimaryKeySelective(score) > 0;
    }

    @Override
    public boolean delete(Integer scoreId) {
        return scoreMapper.deleteByPrimaryKey(scoreId) > 0;
    }

    @Override
    public boolean updateScore(Integer scoreId, BigDecimal usualScore, 
                               BigDecimal finalScore, BigDecimal totalScore,
                               String scoreLevel, Integer isPass) {
        return scoreMapper.updateScore(scoreId, usualScore, finalScore, totalScore, scoreLevel, isPass) > 0;
    }

    private void calculateScoreInfo(Score score) {
        if (score.getTotalScore() == null) {
            BigDecimal total = BigDecimal.ZERO;
            int count = 0;
            if (score.getUsualScore() != null) {
                total = total.add(score.getUsualScore().multiply(new BigDecimal("0.3")));
                count++;
            }
            if (score.getFinalScore() != null) {
                total = total.add(score.getFinalScore().multiply(new BigDecimal("0.7")));
                count++;
            }
            if (count > 0) {
                score.setTotalScore(total.setScale(2, BigDecimal.ROUND_HALF_UP));
            }
        }
        
        if (score.getTotalScore() != null) {
            BigDecimal scoreValue = score.getTotalScore();
            score.setIsPass(scoreValue.compareTo(new BigDecimal("60")) >= 0 ? 1 : 0);
            
            if (scoreValue.compareTo(new BigDecimal("90")) >= 0) {
                score.setScoreLevel("优秀");
            } else if (scoreValue.compareTo(new BigDecimal("80")) >= 0) {
                score.setScoreLevel("良好");
            } else if (scoreValue.compareTo(new BigDecimal("70")) >= 0) {
                score.setScoreLevel("中等");
            } else if (scoreValue.compareTo(new BigDecimal("60")) >= 0) {
                score.setScoreLevel("及格");
            } else {
                score.setScoreLevel("不及格");
            }
        }
    }
}
