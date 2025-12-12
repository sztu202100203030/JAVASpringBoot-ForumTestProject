package com.example.forumtest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * @author 蔡坤龙
 * @version 1.0
 */
public class PostRequest {
    private Integer id;
    @NotBlank(message = "标题不能为空")
    @Size(max = 255, message = "标题长度不能超过255个字符")
    private String title;
    @NotBlank(message = "内容不能为空")
    @Size(min = 10, message = "内容长度至少10个字符")
    private String content;
    @NotNull
    private Boolean isSticky;
    @NotNull
    private Boolean isLocked;

    public @NotBlank(message = "内容不能为空") @Size(min = 10, message = "内容长度至少10个字符") String getContent() {
        return content;
    }

    public void setContent(@NotBlank(message = "内容不能为空") @Size(min = 10, message = "内容长度至少10个字符") String content) {
        this.content = content;
    }

    public @NotBlank(message = "标题不能为空") @Size(max = 255, message = "标题长度不能超过255个字符") String getTitle() {
        return title;
    }

    public void setTitle(@NotBlank(message = "标题不能为空") @Size(max = 255, message = "标题长度不能超过255个字符") String title) {
        this.title = title;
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
}
