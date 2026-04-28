package com.gxjy.service;

import com.gxjy.entity.DiscussionAttachment;
import com.gxjy.entity.DiscussionPost;
import com.gxjy.entity.DiscussionReply;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface DiscussionService {
    
    List<DiscussionPost> getPostsByCourseId(Integer courseId);
    
    DiscussionPost getPostById(Integer postId);
    
    DiscussionPost createPost(Integer userId, Integer courseId, String title, String content, 
                              MultipartFile[] attachments);
    
    boolean updatePost(Integer postId, Integer userId, String title, String content);
    
    boolean deletePost(Integer postId, Integer userId);
    
    boolean toggleTopStatus(Integer postId, Integer userId);
    
    List<DiscussionReply> getRepliesByPostId(Integer postId);
    
    DiscussionReply createReply(Integer userId, Integer postId, Integer parentReplyId, 
                                String content, MultipartFile[] attachments);
    
    boolean deleteReply(Integer replyId, Integer userId);
    
    DiscussionAttachment getAttachmentById(Integer attachmentId);
    
    boolean incrementAttachmentDownloadCount(Integer attachmentId);
    
    Map<String, Object> getCourseDiscussionStats(Integer courseId);
}
