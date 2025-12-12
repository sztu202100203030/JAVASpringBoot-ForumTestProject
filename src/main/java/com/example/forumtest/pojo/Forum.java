package com.example.forumtest.pojo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author 蔡坤龙
 * @version 1.0
 */
@Table(name = "forums")
@Entity
public class Forum {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;
    @Column(name = "name")
    private String name;
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    @Column(name ="display_order")
    private Integer displayOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    @JsonIgnore
    private Forum parentForum;

    @OneToMany(mappedBy = "parentForum", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OrderBy("displayOrder ASC")
    @JsonManagedReference
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Forum> subForums = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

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

    public Forum getParentForum() {
        return parentForum;
    }

    public void setParentForum(Forum parentForum) {
        this.parentForum = parentForum;
    }

    public List<Forum> getSubForums() {
        return subForums;
    }

    public void setSubForums(List<Forum> subForums) {
        this.subForums = subForums;
    }

    public Integer getId() {
        return id;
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

    // 添加一个获取父论坛ID的便捷方法（如果需要）
    public Integer getParentForumId() {
        return parentForum != null ? parentForum.getId() : null;
    }

    // 添加获取子论坛ID列表的方法
    public List<Integer> getSubForumIds() {
        return subForums.stream()
                .map(Forum::getId)
                .collect(Collectors.toList());
    }

    @Override
    public String toString() {
        return "Forums{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", displayOrder=" + displayOrder +
                ", parentId=" + parentForum.getId() +
                '}';
    }


    // 2. 维护实体间关系的方法
    public void addSubForum(Forum subForum) {
        this.subForums.add(subForum);
        subForum.setParentForum(this);
    }

    public void removeSubForum(Forum subForum) {
        this.subForums.remove(subForum);
        subForum.setParentForum(null);
    }

    // 3. 计算属性或业务逻辑判断
    public boolean hasSubForums() {
        return !this.subForums.isEmpty();
    }

    public boolean isRootForum() {
        return this.parentForum == null;
    }



}
