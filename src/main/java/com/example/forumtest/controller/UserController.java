package com.example.forumtest.controller;

import com.example.forumtest.annotation.Loggable;
import com.example.forumtest.annotation.RequireAdmin;
import com.example.forumtest.dto.ApiResponse;
import com.example.forumtest.dto.request.UserCreatRequest;
import com.example.forumtest.dto.response.UserResponse;
import com.example.forumtest.pojo.User;
import com.example.forumtest.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController{
    @Autowired
    private UserService userService;
    @Loggable(value = "创建用户",logParameters = true,logResult = true)
    @PostMapping("/register")
    public ApiResponse<UserResponse> addUser(@Valid @RequestBody UserCreatRequest userRequest){
        UserResponse userResponse = userService.createUser(userRequest);
        return ApiResponse.success("用户创建成功",userResponse);
    }
    @Loggable("根据ID获取用户")
    @GetMapping("/{id}")
    public ApiResponse<UserResponse>  getUserById(@PathVariable int id){
            UserResponse user = userService.getUserById(id);
            if (user != null) {
                return ApiResponse.success(user);
            } else {
                return ApiResponse.error("用户不存在");
            }
    }
    @Loggable("根据邮箱获取用户")
    @GetMapping(params = "email")
    public ApiResponse<UserResponse> getUserByEmail(@RequestParam String email){
        UserResponse user = userService.getUserByEmail(email);
        return user != null? ApiResponse.success(user) : ApiResponse.error("用户不存在");
    }
    @Loggable("根据用户名获取用户")
    @GetMapping(params = "userName")
    public ApiResponse<List<UserResponse>> getUserByUsername(@RequestParam String userName){
        List<UserResponse> users = userService.getUserByUsername(userName);
        return users != null ? ApiResponse.success(users) : ApiResponse.error("用户不存在");
    }

    @Loggable("更新用户信息")
    @PutMapping("/{id}")
    public ApiResponse<UserResponse> updateUser(@PathVariable int id, @Valid @RequestBody UserCreatRequest userRequest){
        UserResponse updateUser = userService.updateUser(id, userRequest);
        return ApiResponse.success("用户更新成功",updateUser);
    }
}