package com.example.forumtest.service;

import com.example.forumtest.dto.request.CommentRequest;
import com.example.forumtest.dto.response.CommentResponse;

import java.util.List;

public interface CommentService {
    CommentResponse createComment(int postId, CommentRequest request);

    List<CommentResponse> listComments(int postId, int page, int size);

    List<CommentResponse> listReplies(int commentId, int page, int size);

    CommentResponse updateComment(int commentId, CommentRequest request);

    void deleteComment(int commentId);
}

