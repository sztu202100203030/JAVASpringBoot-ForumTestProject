package com.example.forumtest.dto.response;

import com.example.forumtest.pojo.Role;
/**
 * @author 蔡坤龙
 * @version 1.0
 */
public class LoginResponse {
    private String token;
    private String type = "Bearer";
    private String email;
    private String userName;
    private Role role;
    private int userId;

    public LoginResponse(String token, String email, String userName, Role role, int userId) {
        this.token = token;
        this.email = email;
        this.userName = userName;
        this.role = role;
        this.userId = userId;
    }

    // Getter和Setter
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
}
