package com.gxjy.service.impl;

import com.gxjy.dao.DiscussionAttachmentMapper;
import com.gxjy.dao.DiscussionPostMapper;
import com.gxjy.dao.DiscussionReplyMapper;
import com.gxjy.dao.UserMapper;
import com.gxjy.entity.DiscussionAttachment;
import com.gxjy.entity.DiscussionPost;
import com.gxjy.entity.DiscussionReply;
import com.gxjy.entity.User;
import com.gxjy.service.DiscussionService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class DiscussionServiceImpl implements DiscussionService {

    private static final Logger logger = LogManager.getLogger(DiscussionServiceImpl.class);

    @Autowired
    private DiscussionPostMapper discussionPostMapper;

    @Autowired
    private DiscussionReplyMapper discussionReplyMapper;

    @Autowired
    private DiscussionAttachmentMapper discussionAttachmentMapper;

    @Autowired
    private UserMapper userMapper;

    private static final String UPLOAD_DIR = "upload" + File.separator + "discussion";

    @Override
    @Transactional(readOnly = true)
    public List<DiscussionPost> getPostsByCourseId(Integer courseId) {
        return discussionPostMapper.selectByCourseIdWithDetails(courseId);
    }

    @Override
    @Transactional(readOnly = true)
    public DiscussionPost getPostById(Integer postId) {
        DiscussionPost post = discussionPostMapper.selectByPrimaryKey(postId);
        if (post != null) {
            discussionPostMapper.incrementViewCount(postId);
            post.setViewCount(post.getViewCount() != null ? post.getViewCount() + 1 : 1);
        }
        return post;
    }

    @Override
    @Transactional
    public DiscussionPost createPost(Integer userId, Integer courseId, String title, String content, 
                                      MultipartFile[] attachments) {
        DiscussionPost post = new DiscussionPost();
        post.setUserId(userId);
        post.setCourseId(courseId);
        post.setTitle(title);
        post.setContent(content);
        post.setIsTop(0);
        post.setViewCount(0);
        post.setReplyCount(0);
        post.setStatus(1);
        post.setCreateTime(new Date());
        post.setUpdateTime(new Date());

        discussionPostMapper.insert(post);

        if (attachments != null && attachments.length > 0) {
            for (MultipartFile file : attachments) {
                if (file != null && !file.isEmpty()) {
                    saveAttachment(post.getPostId(), null, file);
                }
            }
        }

        logger.info("帖子创建成功：userId=" + userId + ", courseId=" + courseId + ", title=" + title);

        return post;
    }

    @Override
    @Transactional
    public boolean updatePost(Integer postId, Integer userId, String title, String content) {
        DiscussionPost post = discussionPostMapper.selectByPrimaryKey(postId);
        if (post == null) {
            return false;
        }

        if (!post.getUserId().equals(userId)) {
            return false;
        }

        post.setTitle(title);
        post.setContent(content);
        post.setUpdateTime(new Date());

        return discussionPostMapper.updateByPrimaryKey(post) > 0;
    }

    @Override
    @Transactional
    public boolean deletePost(Integer postId, Integer userId) {
        DiscussionPost post = discussionPostMapper.selectByPrimaryKey(postId);
        if (post == null) {
            return false;
        }

        User user = userMapper.selectByPrimaryKey(userId);
        boolean isTeacher = user != null && user.getTeacher() != null;
        
        if (!post.getUserId().equals(userId) && !isTeacher) {
            return false;
        }

        List<DiscussionAttachment> attachments = discussionAttachmentMapper.selectByPostId(postId);
        for (DiscussionAttachment attachment : attachments) {
            try {
                File file = new File(attachment.getFilePath());
                if (file.exists()) {
                    file.delete();
                }
            } catch (Exception e) {
                logger.warn("删除附件失败：" + attachment.getFilePath(), e);
            }
        }

        return discussionPostMapper.deleteByPrimaryKey(postId) > 0;
    }

    @Override
    @Transactional
    public boolean toggleTopStatus(Integer postId, Integer userId) {
        User user = userMapper.selectByPrimaryKey(userId);
        if (user == null || user.getTeacher() == null) {
            return false;
        }

        DiscussionPost post = discussionPostMapper.selectByPrimaryKey(postId);
        if (post == null) {
            return false;
        }

        int newStatus = (post.getIsTop() != null && post.getIsTop() == 1) ? 0 : 1;
        return discussionPostMapper.updateTopStatus(postId, newStatus) > 0;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DiscussionReply> getRepliesByPostId(Integer postId) {
        return discussionReplyMapper.selectByPostIdWithUser(postId);
    }

    @Override
    @Transactional
    public DiscussionReply createReply(Integer userId, Integer postId, Integer parentReplyId, 
                                        String content, MultipartFile[] attachments) {
        DiscussionReply reply = new DiscussionReply();
        reply.setUserId(userId);
        reply.setPostId(postId);
        reply.setParentReplyId(parentReplyId != null ? parentReplyId : 0);
        reply.setContent(content);
        reply.setStatus(1);
        reply.setCreateTime(new Date());

        discussionReplyMapper.insert(reply);
        discussionPostMapper.incrementReplyCount(postId);

        if (attachments != null && attachments.length > 0) {
            for (MultipartFile file : attachments) {
                if (file != null && !file.isEmpty()) {
                    saveAttachment(null, reply.getReplyId(), file);
                }
            }
        }

        logger.info("回复创建成功：userId=" + userId + ", postId=" + postId);

        return reply;
    }

    @Override
    @Transactional
    public boolean deleteReply(Integer replyId, Integer userId) {
        DiscussionReply reply = discussionReplyMapper.selectByPrimaryKey(replyId);
        if (reply == null) {
            return false;
        }

        User user = userMapper.selectByPrimaryKey(userId);
        boolean isTeacher = user != null && user.getTeacher() != null;
        
        if (!reply.getUserId().equals(userId) && !isTeacher) {
            return false;
        }

        List<DiscussionAttachment> attachments = discussionAttachmentMapper.selectByReplyId(replyId);
        for (DiscussionAttachment attachment : attachments) {
            try {
                File file = new File(attachment.getFilePath());
                if (file.exists()) {
                    file.delete();
                }
            } catch (Exception e) {
                logger.warn("删除附件失败：" + attachment.getFilePath(), e);
            }
        }

        return discussionReplyMapper.deleteByPrimaryKey(replyId) > 0;
    }

    @Override
    @Transactional(readOnly = true)
    public DiscussionAttachment getAttachmentById(Integer attachmentId) {
        return discussionAttachmentMapper.selectByPrimaryKey(attachmentId);
    }

    @Override
    @Transactional
    public boolean incrementAttachmentDownloadCount(Integer attachmentId) {
        return discussionAttachmentMapper.incrementDownloadCount(attachmentId) > 0;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getCourseDiscussionStats(Integer courseId) {
        Map<String, Object> stats = new HashMap<>();
        
        List<DiscussionPost> posts = discussionPostMapper.selectByCourseId(courseId);
        int totalPosts = posts != null ? posts.size() : 0;
        int totalReplies = 0;
        int topPosts = 0;

        if (posts != null) {
            for (DiscussionPost post : posts) {
                if (post.getReplyCount() != null) {
                    totalReplies += post.getReplyCount();
                }
                if (post.getIsTop() != null && post.getIsTop() == 1) {
                    topPosts++;
                }
            }
        }

        stats.put("totalPosts", totalPosts);
        stats.put("totalReplies", totalReplies);
        stats.put("topPosts", topPosts);
        stats.put("courseId", courseId);

        return stats;
    }

    private DiscussionAttachment saveAttachment(Integer postId, Integer replyId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        try {
            String originalFileName = file.getOriginalFilename();
            String fileType = getFileExtension(originalFileName);
            long fileSize = file.getSize();

            String uuid = UUID.randomUUID().toString().replace("-", "");
            String newFileName = uuid + "_" + originalFileName;

            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
            String datePath = sdf.format(new Date());

            String uploadPath = System.getProperty("user.dir") + File.separator + UPLOAD_DIR + File.separator + datePath;
            File dir = new File(uploadPath);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String fullPath = uploadPath + File.separator + newFileName;
            File destFile = new File(fullPath);
            file.transferTo(destFile);

            DiscussionAttachment attachment = new DiscussionAttachment();
            attachment.setPostId(postId);
            attachment.setReplyId(replyId);
            attachment.setFilePath(fullPath);
            attachment.setFileName(originalFileName);
            attachment.setFileSize(fileSize);
            attachment.setFileType(fileType);
            attachment.setDownloadCount(0);
            attachment.setCreateTime(new Date());

            discussionAttachmentMapper.insert(attachment);

            return attachment;

        } catch (IOException e) {
            logger.error("文件上传失败", e);
            throw new RuntimeException("文件上传失败：" + e.getMessage());
        }
    }

    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.lastIndexOf(".") == -1) {
            return "unknown";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
    }
}
