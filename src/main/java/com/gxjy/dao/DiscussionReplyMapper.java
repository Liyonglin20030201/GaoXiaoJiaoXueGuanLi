package com.gxjy.dao;

import com.gxjy.entity.DiscussionReply;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DiscussionReplyMapper {
    
    DiscussionReply selectByPrimaryKey(@Param("replyId") Integer replyId);
    
    List<DiscussionReply> selectByPostId(@Param("postId") Integer postId);
    
    List<DiscussionReply> selectByPostIdWithUser(@Param("postId") Integer postId);
    
    int insert(DiscussionReply record);
    
    int updateByPrimaryKey(DiscussionReply record);
    
    int deleteByPrimaryKey(@Param("replyId") Integer replyId);
    
    int deleteByPostId(@Param("postId") Integer postId);
}
