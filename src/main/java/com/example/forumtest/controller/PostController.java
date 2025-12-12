package com.example.forumtest.controller;

import com.example.forumtest.annotation.RequireAdmin;
import com.example.forumtest.dto.ApiResponse;
import com.example.forumtest.dto.request.PostRequest;
import com.example.forumtest.dto.response.PostListResponse;
import com.example.forumtest.dto.response.PostPageResponse;
import com.example.forumtest.dto.response.PostResponse;

import com.example.forumtest.service.PostService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author 蔡坤龙
 * @version 1.0
 */
@RestController
@RequestMapping
public class PostController {
    @Autowired
    private PostService postService;

    @PostMapping("/me/posts")
    public ApiResponse<PostResponse> createPostInForum(
            @RequestParam  int forumId,
            @Valid @RequestBody PostRequest postRequest) {

        return ApiResponse.success(postService.createPost(forumId, postRequest));
    }
    @GetMapping("/me/posts")
    public ApiResponse<PostPageResponse> getPost(@RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(postService.getMyPosts(page, size));
    }
    @GetMapping("/me/posts/{postId}")
    public ApiResponse<PostResponse> getPostById(
            @PathVariable int postId) {
        return ApiResponse.success(postService.getPostById(postId));
    }

    @GetMapping("/forums/{forumId}/posts")
    public ApiResponse<PostPageResponse> getForumPosts(
            @PathVariable int forumId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(postService.getForumPosts(forumId, page, size));
    }
    @RequireAdmin
    @GetMapping("/admin/forums/{forumId}/posts")
    public ApiResponse<List<PostListResponse>> adminGetForumPosts(
            @PathVariable int forumId) {
        return ApiResponse.success(postService.adminGetForumPosts(forumId));
    }
    @GetMapping("/posts/search")
    public ApiResponse<List<PostListResponse>> searchPosts(
            @RequestParam  String keyword){
        return ApiResponse.success(postService.searchPosts(keyword));
    }
    @RequireAdmin
    @GetMapping("/admin/posts/search")
    public ApiResponse<List<PostListResponse>> adminSearchPosts(
            @RequestParam  String keyword){
        return ApiResponse.success(postService.adminSearchPosts(keyword));
    }


    @GetMapping("/{userId}/posts")
    public ApiResponse<PostPageResponse> getUserPosts(
            @PathVariable int userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(postService.getPersonalPosts(userId, page, size));
    }
    @RequireAdmin
    @GetMapping("/admin/{userId}/posts")
    public ApiResponse<List<PostListResponse>> adminGetUserPosts(
            @PathVariable int userId){
        return ApiResponse.success(postService.adminGetPersonalPosts(userId));
    }
    @DeleteMapping("/me/posts/{postId}")
    public ApiResponse<Void> deletePost( @PathVariable int postId) {
        postService.deletePost(postId);
        return ApiResponse.success("删除帖子成功");
    }

    @PutMapping("/me/posts/{postId}")
    public ApiResponse<PostResponse> updatePost(
            @PathVariable int postId,
            @Valid @RequestBody PostRequest postRequest) {
        return ApiResponse.success(postService.updatePost(postId, postRequest));
    }

}
