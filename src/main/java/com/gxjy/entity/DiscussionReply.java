package com.gxjy.entity;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

public class DiscussionReply implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer replyId;
    private Integer postId;
    private Integer userId;
    private Integer parentReplyId;
    private String content;
    private Integer status;
    private Date createTime;

    private DiscussionPost post;
    private User user;
    private List<DiscussionAttachment> attachments;

    public DiscussionReply() {
    }

    public Integer getReplyId() {
        return replyId;
    }

    public void setReplyId(Integer replyId) {
        this.replyId = replyId;
    }

    public Integer getPostId() {
        return postId;
    }

    public void setPostId(Integer postId) {
        this.postId = postId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getParentReplyId() {
        return parentReplyId;
    }

    public void setParentReplyId(Integer parentReplyId) {
        this.parentReplyId = parentReplyId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public DiscussionPost getPost() {
        return post;
    }

    public void setPost(DiscussionPost post) {
        this.post = post;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<DiscussionAttachment> getAttachments() {
        return attachments;
    }

    public void setAttachments(List<DiscussionAttachment> attachments) {
        this.attachments = attachments;
    }
}
