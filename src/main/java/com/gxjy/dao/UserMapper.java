package com.gxjy.dao;

import com.gxjy.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface UserMapper {
    int deleteByPrimaryKey(Integer userId);

    int insert(User record);

    int insertSelective(User record);

    User selectByPrimaryKey(Integer userId);

    int updateByPrimaryKeySelective(User record);

    int updateByPrimaryKey(User record);

    User selectByUsername(@Param("username") String username);

    List<User> selectAll();

    List<User> selectByRoleId(@Param("roleId") Integer roleId);

    List<User> selectByPage(@Param("offset") int offset, @Param("limit") int limit,
                             @Param("keyword") String keyword, @Param("roleId") Integer roleId);

    int selectCount(@Param("keyword") String keyword, @Param("roleId") Integer roleId);

    int updateStatus(@Param("userId") Integer userId, @Param("status") Integer status);

    int updatePassword(@Param("userId") Integer userId, @Param("password") String password);

    int updateLastLoginTime(@Param("userId") Integer userId);
}
