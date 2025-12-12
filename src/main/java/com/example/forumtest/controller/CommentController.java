package com.example.forumtest.controller;

import com.example.forumtest.annotation.Loggable;
import com.example.forumtest.dto.ApiResponse;
import com.example.forumtest.dto.request.CommentRequest;
import com.example.forumtest.dto.response.CommentResponse;
import com.example.forumtest.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class CommentController {

    @Autowired
    private CommentService commentService;

    @Loggable("创建评论/回复")
    @PostMapping("/posts/{postId}/comments")
    public ApiResponse<CommentResponse> createComment(@PathVariable int postId,
                                                      @Valid @RequestBody CommentRequest request) {
        return ApiResponse.success("评论创建成功", commentService.createComment(postId, request));
    }

    @Loggable("获取帖子评论列表")
    @GetMapping("/posts/{postId}/comments")
    public ApiResponse<List<CommentResponse>> listComments(@PathVariable int postId,
                                                           @RequestParam(defaultValue = "0") int page,
                                                           @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(commentService.listComments(postId, page, size));
    }

    @Loggable("分页获取评论回复")
    @GetMapping("/comments/{commentId}/replies")
    public ApiResponse<List<CommentResponse>> listReplies(@PathVariable int commentId,
                                                          @RequestParam(defaultValue = "0") int page,
                                                          @RequestParam(defaultValue = "2") int size) {
        return ApiResponse.success(commentService.listReplies(commentId, page, size));
    }

    @Loggable("更新评论")
    @PutMapping("/comments/{commentId}")
    public ApiResponse<CommentResponse> updateComment(@PathVariable int commentId,
                                                      @Valid @RequestBody CommentRequest request) {
        return ApiResponse.success("评论更新成功", commentService.updateComment(commentId, request));
    }

    @Loggable("删除评论")
    @DeleteMapping("/comments/{commentId}")
    public ApiResponse<Void> deleteComment(@PathVariable int commentId) {
        commentService.deleteComment(commentId);
        return ApiResponse.success("评论删除成功");
    }
}

