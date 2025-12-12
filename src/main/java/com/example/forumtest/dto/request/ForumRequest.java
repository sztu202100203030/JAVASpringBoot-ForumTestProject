package com.example.forumtest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;


/**
 * @author 蔡坤龙
 * @version 1.0
 */

public class ForumRequest {
    private int id;
    @NotBlank(message = "板块名不能为空")
    private String name;
    @NotBlank(message = "板块描述不能为空")
    private String description;
    @NotNull(message = "排序优先级不能为空")
    private Integer displayOrder;

    public @NotBlank(message = "板块名不能为空") String getName() {
        return name;
    }

    public void setName(@NotBlank(message = "板块名不能为空") String name) {
        this.name = name;
    }

    public @NotBlank(message = "板块描述不能为空") String getDescription() {
        return description;
    }

    public void setDescription(@NotBlank(message = "板块描述不能为空") String description) {
        this.description = description;
    }

    public @NotNull(message = "排序优先级不能为空") Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(@NotNull(message = "排序优先级不能为空") Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    @Override
    public String toString() {
        return "ForumRequest{" +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}
