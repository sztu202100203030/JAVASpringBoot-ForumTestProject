package com.example.forumtest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CommentRequest {
    @NotBlank(message = "评论内容不能为空")
    @Size(min = 1, max = 2000, message = "评论长度需在1~2000字符之间")
    private String content;

    // 可选，表示回复的父评论ID
    private Integer parentId;

    // 可选，表示被回复的用户ID（用于“@某人”展示）
    private Integer replyToUserId;

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getParentId() {
        return parentId;
    }

    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }

    public Integer getReplyToUserId() {
        return replyToUserId;
    }

    public void setReplyToUserId(Integer replyToUserId) {
        this.replyToUserId = replyToUserId;
    }
}

