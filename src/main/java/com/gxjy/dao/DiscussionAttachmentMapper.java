package com.gxjy.dao;

import com.gxjy.entity.DiscussionAttachment;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DiscussionAttachmentMapper {
    
    DiscussionAttachment selectByPrimaryKey(@Param("attachmentId") Integer attachmentId);
    
    List<DiscussionAttachment> selectByPostId(@Param("postId") Integer postId);
    
    List<DiscussionAttachment> selectByReplyId(@Param("replyId") Integer replyId);
    
    int insert(DiscussionAttachment record);
    
    int updateByPrimaryKey(DiscussionAttachment record);
    
    int deleteByPrimaryKey(@Param("attachmentId") Integer attachmentId);
    
    int incrementDownloadCount(@Param("attachmentId") Integer attachmentId);
}
