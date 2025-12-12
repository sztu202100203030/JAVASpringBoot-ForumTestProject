package com.example.forumtest.dto.request;


import com.example.forumtest.pojo.Role;
import jakarta.validation.constraints.NotNull;
/**
 * @author 蔡坤龙
 * @version 1.0
 */
public class RoleUpdateRequest {
    @NotNull(message = "角色不能为空")
    private Role role;

    RoleUpdateRequest() {
        System.out.println(role);
    }
    public Role getRole() {
        return role;
    }
}
