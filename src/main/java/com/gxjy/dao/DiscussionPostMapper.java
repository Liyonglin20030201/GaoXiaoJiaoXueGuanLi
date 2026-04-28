package com.gxjy.dao;

import com.gxjy.entity.DiscussionPost;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DiscussionPostMapper {
    
    DiscussionPost selectByPrimaryKey(@Param("postId") Integer postId);
    
    List<DiscussionPost> selectByCourseId(@Param("courseId") Integer courseId);
    
    List<DiscussionPost> selectByUserId(@Param("userId") Integer userId);
    
    List<DiscussionPost> selectByCourseIdWithDetails(@Param("courseId") Integer courseId);
    
    int insert(DiscussionPost record);
    
    int updateByPrimaryKey(DiscussionPost record);
    
    int deleteByPrimaryKey(@Param("postId") Integer postId);
    
    int incrementViewCount(@Param("postId") Integer postId);
    
    int incrementReplyCount(@Param("postId") Integer postId);
    
    int updateTopStatus(@Param("postId") Integer postId, @Param("isTop") Integer isTop);
}
