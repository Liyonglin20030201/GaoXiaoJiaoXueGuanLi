package com.gxjy.dao;

import com.gxjy.entity.OperationLog;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface OperationLogMapper {
    int deleteByPrimaryKey(Integer logId);

    int insert(OperationLog record);

    int insertSelective(OperationLog record);

    OperationLog selectByPrimaryKey(Integer logId);

    int updateByPrimaryKeySelective(OperationLog record);

    int updateByPrimaryKeyWithBLOBs(OperationLog record);

    int updateByPrimaryKey(OperationLog record);

    List<OperationLog> selectAll();

    List<OperationLog> selectByPage(@Param("offset") int offset, @Param("limit") int limit,
                                     @Param("username") String username, @Param("operation") String operation,
                                     @Param("status") Integer status,
                                     @Param("startTime") String startTime, @Param("endTime") String endTime);

    int selectCount(@Param("username") String username, @Param("operation") String operation,
                    @Param("status") Integer status,
                    @Param("startTime") String startTime, @Param("endTime") String endTime);

    List<OperationLog> selectByUserId(@Param("userId") Integer userId);

    int deleteByTime(@Param("days") int days);
}
