package com.example.forumtest.repository;

import com.example.forumtest.pojo.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CommentRepository extends JpaRepository<Comment, Integer> {
    // 顶层评论（parent 为空）
    List<Comment> findByPost_IdAndParentIsNullAndIsDeletedFalseOrderByCreatedAtAsc(Integer postId);

    Page<Comment> findByPost_IdAndParentIsNullAndIsDeletedFalse(Integer postId, Pageable pageable);

    // 回复分页
    Page<Comment> findByParent_IdAndIsDeletedFalse(Integer parentId, Pageable pageable);

    // 回复计数
    long countByParent_IdAndIsDeletedFalse(Integer parentId);

    // 统计帖子下的有效评论数量（含顶层和回复）
    long countByPost_IdAndIsDeletedFalse(Integer postId);

    Optional<Comment> findByIdAndIsDeletedFalse(Integer id);
}

