package com.example.forumtest.dto.request;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;

public class UserCreatRequest {
    private int userId;
    @NotBlank(message = "用户名不能为空")
    @Size(min = 4, max = 20, message = "用户名长度必须在4-20之间")
    private String userName;
    @NotBlank(message = "密码不能为空")
    @Size(min = 6,  message = "密码至少6位")
    private String password;
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() { return password; }

    public void setPassword(String password) { this.password = password; }

    public String getEmail() { return email; }

    public void setEmail(String email) { this.email = email; }

    public int getUserId() { return userId; }

    public void setUserId(int userId) { this.userId = userId; }
    @Override
    public String toString() {

        return "UserCreatRequest [userId=" + userId + ", userName=" + userName + ", password=" + password+ ", email=" + email + "]";
    }
}
