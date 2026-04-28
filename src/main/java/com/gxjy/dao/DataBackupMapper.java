package com.gxjy.dao;

import com.gxjy.entity.DataBackup;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DataBackupMapper {
    int deleteByPrimaryKey(Integer backupId);

    int insert(DataBackup record);

    int insertSelective(DataBackup record);

    DataBackup selectByPrimaryKey(Integer backupId);

    int updateByPrimaryKeySelective(DataBackup record);

    int updateByPrimaryKey(DataBackup record);

    List<DataBackup> selectAll();

    List<DataBackup> selectByPage(@Param("offset") int offset, @Param("limit") int limit,
                                   @Param("keyword") String keyword,
                                   @Param("startTime") String startTime, @Param("endTime") String endTime);

    int selectCount(@Param("keyword") String keyword,
                    @Param("startTime") String startTime, @Param("endTime") String endTime);

    DataBackup selectByBackupName(@Param("backupName") String backupName);
}
