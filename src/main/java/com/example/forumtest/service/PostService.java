package com.example.forumtest.service;

import com.example.forumtest.dto.request.PostRequest;
import com.example.forumtest.dto.response.PostListResponse;
import com.example.forumtest.dto.response.PostPageResponse;
import com.example.forumtest.dto.response.PostResponse;
import com.example.forumtest.pojo.User;

import java.util.List;

/**
 * @author 蔡坤龙
 * @version 1.0
 */
public interface PostService {
    PostResponse createPost(int forumId, PostRequest postRequest);

    void deletePost(int postId);

    PostResponse getPostById(int postId);

    List<PostListResponse> getForumPosts(int forumId);  // 原非分页
    PostPageResponse getForumPosts(int forumId, int page, int size); // 分页

    List<PostListResponse>  adminGetForumPosts(int forumId);

    List<PostListResponse>  getMyPosts(); // 原非分页
    PostPageResponse  getMyPosts(int page, int size);

    List<PostListResponse> getPersonalPosts(int userId); // 原非分页
    PostPageResponse getPersonalPosts(int userId, int page, int size);

    List<PostListResponse>  adminGetPersonalPosts(int userId);

    List<PostListResponse> searchPosts(String keyword);

    List<PostListResponse> adminSearchPosts(String keyword);

    Long countPostsByAuthor(int userId);

    Long countPostsByForum(int forumId);

    List<PostListResponse> getHotPosts(int forumId);

    PostResponse updatePost(int postId, PostRequest postRequest);
}

