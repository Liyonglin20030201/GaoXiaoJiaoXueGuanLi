package com.gxjy.dao;

import com.gxjy.entity.Score;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ScoreMapper {
    int deleteByPrimaryKey(Integer scoreId);

    int insert(Score record);

    int insertSelective(Score record);

    Score selectByPrimaryKey(Integer scoreId);

    int updateByPrimaryKeySelective(Score record);

    int updateByPrimaryKey(Score record);

    List<Score> selectByStudentId(@Param("studentId") Integer studentId);

    List<Score> selectByCourseId(@Param("courseId") Integer courseId);

    Score selectBySelectionId(@Param("selectionId") Integer selectionId);

    Score selectByStudentAndCourse(@Param("studentId") Integer studentId,
                                    @Param("courseId") Integer courseId);

    List<Score> selectByStudentIdWithCourse(@Param("studentId") Integer studentId);

    List<Score> selectByCourseIdWithStudent(@Param("courseId") Integer courseId);

    int deleteByStudentAndCourse(@Param("studentId") Integer studentId,
                                  @Param("courseId") Integer courseId);

    int updateScore(@Param("scoreId") Integer scoreId,
                    @Param("usualScore") java.math.BigDecimal usualScore,
                    @Param("finalScore") java.math.BigDecimal finalScore,
                    @Param("totalScore") java.math.BigDecimal totalScore,
                    @Param("scoreLevel") String scoreLevel,
                    @Param("isPass") Integer isPass);
}
