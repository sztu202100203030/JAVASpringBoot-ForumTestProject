package com.example.forumtest.service;

import com.example.forumtest.dto.request.CommentRequest;
import com.example.forumtest.dto.response.CommentResponse;
import com.example.forumtest.mapper.CommentMapper;
import com.example.forumtest.pojo.Comment;
import com.example.forumtest.pojo.Post;
import com.example.forumtest.pojo.Role;
import com.example.forumtest.pojo.User;
import com.example.forumtest.repository.CommentRepository;
import com.example.forumtest.repository.PostRepository;
import com.example.forumtest.repository.UserRepository;
import com.example.forumtest.security.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentRepository commentRepository;
    @Autowired
    private PostRepository postRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CommentMapper commentMapper;
    @Autowired
    private SecurityUtil securityUtil;

    @Override
    @Transactional
    public CommentResponse createComment(int postId, CommentRequest request) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("帖子不存在"));

        if (Boolean.TRUE.equals(post.getIsLocked())) {
            throw new RuntimeException("帖子已锁定，禁止评论");
        }

        Integer currentUserId = securityUtil.getCurrentUserId();
        User author = userRepository.getReferenceById(currentUserId);

        Comment comment = new Comment();
        comment.setContent(request.getContent());
        comment.setPost(post);
        comment.setAuthor(author);

        if (request.getParentId() != null) {
            Comment target = commentRepository.findByIdAndIsDeletedFalse(request.getParentId())
                    .orElseThrow(() -> new RuntimeException("父评论不存在"));
            Comment root = target.getParent() == null ? target : target.getParent(); // 将层级压平到根
            if (!root.getPost().getId().equals(postId)) {
                throw new RuntimeException("父评论不属于当前帖子");
            }
            comment.setParent(root);
            // 设置被回复人：
            // - 若回复的是根评论（target 没有父），则不设置 @（replyToUser 为空）
            // - 若回复的是子评论，则默认 @ 子评论作者，前端可显式传入覆盖
            if (target.getParent() != null) {
                Integer replyToUserId = request.getReplyToUserId() != null
                        ? request.getReplyToUserId()
                        : target.getAuthor() != null ? target.getAuthor().getUserId() : null;
                if (replyToUserId != null) {
                    User replyTo = userRepository.getReferenceById(replyToUserId);
                    comment.setReplyToUser(replyTo);
                }
            }
        }

        commentRepository.save(comment);
        return commentMapper.toResponse(comment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommentResponse> listComments(int postId, int page, int size) {
        postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("帖子不存在"));
        Page<Comment> topComments = commentRepository.findByPost_IdAndParentIsNullAndIsDeletedFalse(
                postId, PageRequest.of(page, size));
        List<CommentResponse> responses = commentMapper.toResponse(topComments.getContent());
        for (int i = 0; i < responses.size(); i++) {
            CommentResponse resp = responses.get(i);
            long replyCount = commentRepository.countByParent_IdAndIsDeletedFalse(topComments.getContent().get(i).getId());
            resp.setReplyCount(replyCount);
        }
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommentResponse> listReplies(int commentId, int page, int size) {
        Comment parent = commentRepository.findByIdAndIsDeletedFalse(commentId)
                .orElseThrow(() -> new RuntimeException("评论不存在"));
        Page<Comment> replies = commentRepository.findByParent_IdAndIsDeletedFalse(parent.getId(), PageRequest.of(page, size));
        List<CommentResponse> responses = commentMapper.toResponse(replies.getContent());
        return responses;
    }

    @Override
    @Transactional
    public CommentResponse updateComment(int commentId, CommentRequest request) {
        Comment comment = commentRepository.findByIdAndIsDeletedFalse(commentId)
                .orElseThrow(() -> new RuntimeException("评论不存在"));

        User currentUser = userRepository.getReferenceById(securityUtil.getCurrentUserId());
        boolean isOwner = comment.getAuthor().getUserId() == currentUser.getUserId();
        boolean isAdmin = Role.ADMIN.equals(currentUser.getRole());
        if (!isOwner && !isAdmin) {
            throw new RuntimeException("没有权限编辑该评论");
        }


        comment.setContent(request.getContent());
        commentRepository.save(comment);
        return commentMapper.toResponse(comment);
    }

    @Override
    @Transactional
    public void deleteComment(int commentId) {
        Comment comment = commentRepository.findByIdAndIsDeletedFalse(commentId)
                .orElseThrow(() -> new RuntimeException("评论不存在"));

        User currentUser = userRepository.getReferenceById(securityUtil.getCurrentUserId());
        boolean isOwner = comment.getAuthor().getUserId() == currentUser.getUserId();
        boolean isAdmin = Role.ADMIN.equals(currentUser.getRole());
        boolean isPostAuthor = comment.getPost() != null
                && comment.getPost().getAuthor() != null
                && comment.getPost().getAuthor().getUserId() == currentUser.getUserId();
        // 允许：评论作者、帖子作者、管理员
        if (!isOwner && !isAdmin && !isPostAuthor) {
            throw new RuntimeException("没有权限删除该评论");
        }


        comment.setIsDeleted(true);
        commentRepository.save(comment);
    }
}

