package com.example.forumtest.pojo;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * @author 蔡坤龙
 * @version 1.0
 */
@Table(name="post")
@Entity
public class Post {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name="title",length = 255)
    private String title;
    @Column(name="content",columnDefinition="TEXT")
    private String content;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "forum_id", nullable = false)
    private Forum forum;

    @Column(name="is_sticky")
    private Boolean isSticky = false;
    @Column(name="is_locked")
    private Boolean isLocked = false;
    @Column(name ="view_count")
    private Integer viewCount = 0;
    @Column(name ="created_at")
    @CreationTimestamp
    private LocalDateTime createdAt;
    @Column(name ="updated_at")
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public User getAuthor() {
        return author;
    }

    public void setAuthor(User author) {
        this.author = author;
    }

    public Forum getForum() {
        return forum;
    }

    public void setForum(Forum forum) {
        this.forum = forum;
    }

    public Boolean getIsSticky() {
        return isSticky;
    }

    public void setIsSticky(Boolean sticky) {
        isSticky = sticky;
    }

    public Boolean getIsLocked() {
        return isLocked;
    }

    public void setIsLocked(Boolean locked) {
        isLocked = locked;
    }

    public Integer getViewCount() {
        return viewCount;
    }

    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "Post{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", content='" + content + '\'' +
                ", author=" + getAuthorId() +
                ", forum=" + getForumId() +
                ", isSticky=" + isSticky +
                ", isLocked=" + isLocked +
                ", viewCount=" + viewCount +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
        }

    // 便捷方法 - 获取作者ID（通过关联对象）
    public Integer getAuthorId() {
        return author != null ? author.getUserId() : null;
    }
    public String getAuthorName() {
        return author != null ? author.getUserName() : null;
    }

    // 便捷方法 - 获取版块ID（通过关联对象）
    public Integer getForumId() {
        return forum != null ? forum.getId() : null;
    }
    public String getForumName() {
        return forum != null ? forum.getName() : null;
    }


}
