package com.example.forumtest.service;

import com.example.forumtest.dto.request.PostRequest;
import com.example.forumtest.dto.response.PostListResponse;
import com.example.forumtest.dto.response.PostPageResponse;
import com.example.forumtest.dto.response.PostResponse;
import com.example.forumtest.mapper.PostMapper;
import com.example.forumtest.pojo.Forum;
import com.example.forumtest.pojo.Post;
import com.example.forumtest.pojo.Role;
import com.example.forumtest.pojo.User;
import com.example.forumtest.repository.CommentRepository;
import com.example.forumtest.repository.ForumRepository;
import com.example.forumtest.repository.PostRepository;
import com.example.forumtest.repository.UserRepository;
import com.example.forumtest.security.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author 蔡坤龙
 * @version 1.0
 */
@Service
public class PostServiceImpl implements PostService {
    @Autowired
    private ForumRepository forumRepository;
    @Autowired
    private PostRepository postRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PostMapper postMapper;
    @Autowired
    private SecurityUtil securityUtil;
    @Autowired
    private CommentRepository commentRepository;

    public PostResponse createPost(int forumId, PostRequest postRequest){
        Forum forum = forumRepository.findById(forumId)
                .orElseThrow(() -> new IllegalArgumentException("板块不存在"));
        //获取当前用户ID
        Integer currentUserId = securityUtil.getCurrentUserId();
        // 使用引用对象设置关联
        User author = userRepository.getReferenceById(currentUserId);

        Post post = postMapper.toEntity(postRequest);
        post.setAuthor(author);
        post.setForum(forum);

        postRepository.save(post);
        return postMapper.toPostResponse(post);
    }


    public void deletePost(int postId){
         Post post = postRepository.findById(postId)
                 .orElseThrow(() -> new RuntimeException("帖子不存在"));
        // 获取当前用户
        Integer currentUserId = securityUtil.getCurrentUserId();
        User currentUser = userRepository.getReferenceById(currentUserId);

        // 帖主或管理员可以删除
        if ((post.getAuthor().getUserId()!=currentUserId) &&
                !currentUser.getRole().equals(Role.ADMIN)) {
            throw new RuntimeException("没有权限删除该帖子");
        }
         postRepository.delete(post);
    }
    public List<PostListResponse> getMyPosts(){
        Integer currentUserId = securityUtil.getCurrentUserId();
        List<Post> posts = postRepository.findByAuthor_UserIdOrderByCreatedAtDesc(currentUserId);
        List<PostListResponse> resp = postMapper.toPostListResponse(posts);
        fillCommentCount(resp, posts);
        return resp;
    }

    @Override
    public PostPageResponse getMyPosts(int page, int size) {
        Integer currentUserId = securityUtil.getCurrentUserId();
        Page<Post> posts = postRepository.findByAuthor_UserIdOrderByCreatedAtDesc(
                currentUserId, PageRequest.of(page, size));
        List<PostListResponse> resp = postMapper.toPostListResponse(posts.getContent());
        fillCommentCount(resp, posts.getContent());
        return toPageResponse(resp, posts);
    }

    public PostResponse getPostById(int postId){
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("帖子不存在"));

        post.setViewCount(post.getViewCount() + 1);
        postRepository.save(post);

        PostResponse resp = postMapper.toPostResponse(post);
        fillCommentCount(resp);
        return resp;
    }

    public List<PostListResponse> getForumPosts(int forumId){
        forumRepository.findById(forumId)
                .orElseThrow(() -> new RuntimeException("板块不存在"));
        List<Post> posts = postRepository.findByForum_IdAndIsLockedFalseOrderByCreatedAtDesc(forumId);
        List<PostListResponse> resp = postMapper.toPostListResponse(posts);
        fillCommentCount(resp, posts);
        return resp;
    }

    @Override
    public PostPageResponse getForumPosts(int forumId, int page, int size) {
        forumRepository.findById(forumId)
                .orElseThrow(() -> new RuntimeException("板块不存在"));
        Page<Post> posts = postRepository.findByForum_IdAndIsLockedFalseOrderByCreatedAtDesc(
                forumId, PageRequest.of(page, size));
        List<PostListResponse> resp = postMapper.toPostListResponse(posts.getContent());
        fillCommentCount(resp, posts.getContent());
        return toPageResponse(resp, posts);
    }

    public List<PostListResponse>  adminGetForumPosts(int forumId){
        forumRepository.findById(forumId)
                .orElseThrow(() -> new RuntimeException("板块不存在"));
        List<Post> posts = postRepository.findByForum_IdOrderByCreatedAtDesc(forumId);
        List<PostListResponse> resp = postMapper.toPostListResponse(posts);
        fillCommentCount(resp, posts);
        return resp;
    }


    public List<PostListResponse> getPersonalPosts(int userId){
        userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        List<Post> posts = postRepository.findByAuthor_UserIdAndIsLockedFalseOrderByCreatedAtDesc(userId);
        List<PostListResponse> resp = postMapper.toPostListResponse(posts);
        fillCommentCount(resp, posts);
        return resp;
    }

    @Override
    public PostPageResponse getPersonalPosts(int userId, int page, int size) {
        userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        Page<Post> posts = postRepository.findByAuthor_UserIdAndIsLockedFalseOrderByCreatedAtDesc(
                userId, PageRequest.of(page, size));
        List<PostListResponse> resp = postMapper.toPostListResponse(posts.getContent());
        fillCommentCount(resp, posts.getContent());
        return toPageResponse(resp, posts);
    }

    public List<PostListResponse>  adminGetPersonalPosts(int userId){
        userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        List<Post> posts = postRepository.findByAuthor_UserIdOrderByCreatedAtDesc(userId);
        List<PostListResponse> resp = postMapper.toPostListResponse(posts);
        fillCommentCount(resp, posts);
        return resp;
    }

    public List<PostListResponse> searchPosts(String keyword){
        List<Post> posts = postRepository.searchUnlockedPosts(keyword);
        List<PostListResponse> resp = postMapper.toPostListResponse(posts);
        fillCommentCount(resp, posts);
        return resp;

    }

    public List<PostListResponse> adminSearchPosts(String keyword){
        List<Post> posts = postRepository.searchPosts(keyword);
        List<PostListResponse> resp = postMapper.toPostListResponse(posts);
        fillCommentCount(resp, posts);
        return resp;
    }

    public Long countPostsByAuthor(int userId){
        userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return postRepository.countByAuthorId(userId);
    }

    public Long countPostsByForum(int forumId){
        Long count = 0L;
        Forum parenntForum = forumRepository.findById(forumId)
               .orElseThrow(() -> new RuntimeException("版块不存在"));
        count +=postRepository.countByForumId(forumId);
        if(parenntForum.hasSubForums()){
            List<Forum> subForums = parenntForum.getSubForums();
            for(Forum subForum : subForums){
                count += postRepository.countByForumId(subForum.getId());
            }
        }
        return count;
    }

    public List<PostListResponse> getHotPosts(int forumId){
        forumRepository.findById(forumId)
                .orElseThrow(() -> new RuntimeException("版块不存在"));
        List<Post> posts = postRepository.findRecentPostsByForumId(forumId);
        List<PostListResponse> resp = postMapper.toPostListResponse(posts);
        fillCommentCount(resp, posts);
        return resp;
    }

    public PostResponse updatePost(int postId, PostRequest postRequest){
        Post existPost = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("帖子不存在"));

        Integer currentUserId = securityUtil.getCurrentUserId();
        User currentUser = userRepository.getReferenceById(currentUserId);

        if ((existPost.getAuthor().getUserId()!=currentUserId) &&
                !currentUser.getRole().equals(Role.ADMIN)) {
            throw new RuntimeException("没有权限删除该帖子");
        }

        Post newPost = postMapper.toEntity(postRequest);
        existPost.setTitle(newPost.getTitle());
        existPost.setContent(newPost.getContent());
        existPost.setIsSticky(newPost.getIsSticky());
        existPost.setIsLocked(newPost.getIsLocked());
        System.out.println("现在的sticky:"+newPost.getIsLocked()+"原来的sticky:"+existPost.getIsLocked());
        postRepository.save(existPost);
        PostResponse resp = postMapper.toPostResponse(existPost);
        fillCommentCount(resp);
        return resp;
    }

    private void fillCommentCount(PostResponse response) {
        if (response == null || response.getId() == null) {
            return;
        }
        long count = commentRepository.countByPost_IdAndIsDeletedFalse(response.getId());
        response.setCommentCount((int) count);
    }

    private void fillCommentCount(List<PostListResponse> list, List<Post> posts) {
        if (list == null || posts == null || list.size() != posts.size()) {
            return;
        }
        for (int i = 0; i < list.size(); i++) {
            PostListResponse resp = list.get(i);
            Post post = posts.get(i);
            long count = commentRepository.countByPost_IdAndIsDeletedFalse(post.getId());
            resp.setCommentCount((int) count);
        }
    }

    private PostPageResponse toPageResponse(List<PostListResponse> content, Page<Post> pageData) {
        PostPageResponse pageResponse = new PostPageResponse();
        pageResponse.setContent(content);
        pageResponse.setPage(pageData.getNumber());
        pageResponse.setSize(pageData.getSize());
        pageResponse.setTotalElements(pageData.getTotalElements());
        pageResponse.setTotalPages(pageData.getTotalPages());
        return pageResponse;
    }

}
