package com.example.forumtest.dto.response;

public class UserResponse {
    private int userId;
    private String userName;
    private String email;

    public int getUserId() {
        return userId;
    }

    public void setUserId(int id) {
        this.userId = id;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
    @Override
    public String toString() {
        return "UserResponse [userId=" + userId + ", userName=" + userName + ", email=" + email + "]";
    }
}
