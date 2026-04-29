package com.gxjy.dao;

import com.gxjy.entity.Department;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DepartmentMapper {
    int deleteByPrimaryKey(Integer deptId);

    int insert(Department record);

    int insertSelective(Department record);

    Department selectByPrimaryKey(Integer deptId);

    int updateByPrimaryKeySelective(Department record);

    int updateByPrimaryKey(Department record);

    List<Department> selectAll();

    List<Department> selectByPage(@Param("offset") int offset, @Param("limit") int limit,
                                   @Param("keyword") String keyword);

    int selectCount(@Param("keyword") String keyword);

    Department selectByDeptCode(@Param("deptCode") String deptCode);

    Department selectByIdWithMajors(@Param("deptId") Integer deptId);
}
