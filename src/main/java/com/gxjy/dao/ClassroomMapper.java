package com.gxjy.dao;

import com.gxjy.entity.Classroom;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ClassroomMapper {

    int deleteByPrimaryKey(Integer classroomId);

    int insert(Classroom record);

    int insertSelective(Classroom record);

    Classroom selectByPrimaryKey(Integer classroomId);

    int updateByPrimaryKeySelective(Classroom record);

    int updateByPrimaryKey(Classroom record);

    List<Classroom> selectAll();

    List<Classroom> selectByPage(@Param("offset") int offset, @Param("limit") int limit,
                                  @Param("keyword") String keyword, @Param("building") String building,
                                  @Param("equipmentType") String equipmentType, @Param("status") Integer status);

    int selectCount(@Param("keyword") String keyword, @Param("building") String building,
                    @Param("equipmentType") String equipmentType, @Param("status") Integer status);

    Classroom selectByClassroomNo(@Param("classroomNo") String classroomNo);

    List<Classroom> selectByBuilding(@Param("building") String building);

    List<Classroom> selectAvailableByCapacity(@Param("minCapacity") Integer minCapacity);

    List<String> selectAllBuildings();

    int updateStatus(@Param("classroomId") Integer classroomId, @Param("status") Integer status);
}
