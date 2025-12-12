package com.example.forumtest.dto.response;

import com.example.forumtest.pojo.Forum;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author 蔡坤龙
 * @version 1.0
 */
public class ForumResponse {
    private int id;
    private String name;
    private String description;
    private Integer displayOrder;
    private Integer parentForumId;  // 改为父论坛ID
    private List<Integer> subForumIds; // 改为子论坛ID列表
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    public Integer getParentForumId() {
        return parentForumId;
    }

    public void setParentForumId(Integer parentForumId) {
        this.parentForumId = parentForumId;
    }

    public List<Integer> getSubForumIds() {
        return subForumIds;
    }

    public void setSubForumIds(List<Integer> subForumIds) {
        this.subForumIds = subForumIds;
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
        return "ForumResponse{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", displayOrder=" + displayOrder +
                ", parentForumId=" + parentForumId +
                ", subForumIds=" + subForumIds +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
