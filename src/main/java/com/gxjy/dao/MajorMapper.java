package com.gxjy.dao;

import com.gxjy.entity.Major;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface MajorMapper {
    int deleteByPrimaryKey(Integer majorId);

    int insert(Major record);

    int insertSelective(Major record);

    Major selectByPrimaryKey(Integer majorId);

    int updateByPrimaryKeySelective(Major record);

    int updateByPrimaryKey(Major record);

    List<Major> selectAll();

    List<Major> selectByPage(@Param("offset") int offset, @Param("limit") int limit,
                              @Param("keyword") String keyword, @Param("deptId") Integer deptId);

    int selectCount(@Param("keyword") String keyword, @Param("deptId") Integer deptId);

    List<Major> selectByDeptId(@Param("deptId") Integer deptId);

    Major selectByMajorCode(@Param("majorCode") String majorCode);

    Major selectByIdWithDepartment(@Param("majorId") Integer majorId);
}
