package com.example.forumtest.repository;

import com.example.forumtest.pojo.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * @author 蔡坤龙
 * @version 1.0
 */
public interface PostRepository extends JpaRepository<Post, Integer> {


        // === 基础查询 ===

        // 根据标题查找（精确匹配）
        Optional<Post> findByTitle(String title);

        // 检查标题是否存在（用于创建时验证）
//        boolean existsByTitle(String title);
    // 查找某个板块下的帖子（分页）
//    Page<Post> findByForumId(Integer forumId, Pageable pageable);


        // === 板块相关查询 ===

        // 查找某个板块下的所有帖子（按创建时间倒序）
        List<Post> findByForum_IdOrderByCreatedAtDesc(Integer forumId);
        Page<Post> findByForum_IdOrderByCreatedAtDesc(Integer forumId, Pageable pageable);


        // 查找某个板块下的帖子
        List<Post> findByForum_Id(Integer forumId);

        // 查找某个板块下的置顶帖子
        List<Post> findByForum_IdAndIsStickyTrueOrderByCreatedAtDesc(Integer forumId);

        // 查找某个板块下的非锁定帖子
        List<Post> findByForum_IdAndIsLockedFalseOrderByCreatedAtDesc(Integer forumId);
        Page<Post> findByForum_IdAndIsLockedFalseOrderByCreatedAtDesc(Integer forumId, Pageable pageable);

        // === 作者相关查询 ===

        // 查找某个作者的所有帖子（按创建时间倒序）
        List<Post> findByAuthor_UserIdOrderByCreatedAtDesc(Integer authorId);
        Page<Post> findByAuthor_UserIdOrderByCreatedAtDesc(Integer authorId, Pageable pageable);

        // 查找某个作者的帖子
        List<Post> findByAuthor_UserId(Integer authorId);

        // 查找某个作者的置顶帖子
        List<Post> findByAuthor_UserIdAndIsStickyTrueOrderByCreatedAtDesc(Integer authorId);
        //查找某个作者的非锁定帖子
        List<Post> findByAuthor_UserIdAndIsLockedFalseOrderByCreatedAtDesc(Integer authorId);
        Page<Post> findByAuthor_UserIdAndIsLockedFalseOrderByCreatedAtDesc(Integer authorId, Pageable pageable);

        // === 复杂查询（使用 @Query）===

        // 搜索帖子（标题和内容）
        @Query("SELECT p FROM Post p WHERE p.title LIKE %:keyword% OR p.content LIKE %:keyword%")
        List<Post> searchPosts(@Param("keyword") String keyword);

        // 搜索非锁定帖子（标题和内容）
        @Query("SELECT p FROM Post p WHERE p.isLocked = false AND (p.title LIKE %:keyword% OR p.content LIKE %:keyword%)")
        List<Post> searchUnlockedPosts(@Param("keyword") String keyword);
        // 查找热门帖子（按浏览量排序）
        @Query("SELECT p FROM Post p ORDER BY p.viewCount DESC")
        List<Post> findPopularPosts();

        // 查找最新帖子
        @Query("SELECT p FROM Post p ORDER BY p.createdAt DESC")
        List<Post> findRecentPosts();

        // 统计某个用户的发帖数
        @Query("SELECT COUNT(p) FROM Post p WHERE p.author.userId = :authorId")
        Long countByAuthorId(@Param("authorId") Integer authorId);

        // 统计某个板块的帖子数
        @Query("SELECT COUNT(p) FROM Post p WHERE p.forum.id = :forumId")
        Long countByForumId(@Param("forumId") Integer forumId);

        // 增加帖子浏览量
        @Modifying
        @Query("UPDATE Post p SET p.viewCount = p.viewCount + 1 WHERE p.id = :postId")
        void incrementViewCount(@Param("postId") Integer postId);

        // === 首页推荐查询 ===

        // 查找某个板块最近创建的帖子（用于首页推荐）
        @Query("SELECT p FROM Post p WHERE p.isLocked = false AND p.forum.id = :forumId ORDER BY p.createdAt DESC")
        List<Post> findRecentPostsByForumId(@Param("forumId") Integer forumId);

        // 查找某个板块的热门帖子（用于首页推荐）
        @Query("SELECT p FROM Post p WHERE p.forum.id = :forumId ORDER BY p.viewCount DESC")
        List<Post> findPopularPostsByForumId(@Param("forumId") Integer forumId);

}
