package com.example.forumtest.controller;

import com.example.forumtest.annotation.Loggable;
import com.example.forumtest.annotation.RequireAdmin;
import com.example.forumtest.dto.ApiResponse;
import com.example.forumtest.dto.request.RoleUpdateRequest;
import com.example.forumtest.dto.request.UserCreatRequest;
import com.example.forumtest.dto.response.UserResponse;
import com.example.forumtest.pojo.Role;
import com.example.forumtest.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * @author 蔡坤龙
 * @version 1.0
 */
@RestController
@RequireAdmin
@RequestMapping("/admin")
public class AdminController {
    @Autowired
    private UserService userService;

    @Loggable(value = "创建用户",logParameters = true,logResult = true)
    @PostMapping("/users")
    public ApiResponse<UserResponse> addUser(@Valid @RequestBody UserCreatRequest userRequest){
        UserResponse userResponse = userService.createUser(userRequest);
        return ApiResponse.success("用户创建成功",userResponse);
    }

    @Loggable(value = "创建管理员",logParameters = true,logResult = true)
    @PostMapping("/admins")
    public ApiResponse<UserResponse> addAdmin(@Valid @RequestBody UserCreatRequest userRequest){
        UserResponse userResponse = userService.createAdmin(userRequest);
        return ApiResponse.success("管理员创建成功",userResponse);
    }


    @Loggable(value = "删除用户",logResult = false)
    @DeleteMapping("/users/{id}")
    public ApiResponse<UserResponse> deleteUser(@PathVariable int id){
        userService.deleteUser(id);
        return ApiResponse.success("用户删除成功");
    }


    @Loggable("根据ID获取用户")
    @GetMapping("/users/{id}")
    public ApiResponse<UserResponse>  getUserById(@PathVariable int id){
        UserResponse user = userService.getUserById(id);
        if (user != null) {
            return ApiResponse.success(user);
        } else {
            return ApiResponse.error("用户不存在");
        }
    }

    @Loggable("根据邮箱获取用户")
    @GetMapping(value = "/users",params = "email")
    public ApiResponse<UserResponse> getUserByEmail(@RequestParam String email){
        UserResponse user = userService.getUserByEmail(email);
        return user != null? ApiResponse.success(user) : ApiResponse.error("用户不存在");
    }

    @Loggable("根据用户名获取用户")
    @GetMapping(value = "/users",params = "userName")
    public ApiResponse<List<UserResponse>> getUserByUsername(@RequestParam String userName){
        List<UserResponse> users = userService.getUserByUsername(userName);
        return users != null ? ApiResponse.success(users) : ApiResponse.error("用户不存在");
    }

    @Loggable("根据用户权限获取用户列表")
    @GetMapping(value = "/users",params = "role")
    public ApiResponse<List<UserResponse>> getUserByRole(@RequestParam Role role){
        return Optional.ofNullable(userService.getUsersByRole(role))
                .map(ApiResponse::success)
                .orElse(ApiResponse.error("用户不存在"));
    }



    @Loggable("获取用户列表")
    @GetMapping
    public ApiResponse<List<UserResponse>> getUser(){
        List<UserResponse> users = userService.getAllUsers();
        return ApiResponse.success(users);
    }


    @Loggable("更新用户权限")
    @PutMapping("/users/{id}/role")
    public ApiResponse<UserResponse> updateUserRole(@PathVariable int id,@Valid @RequestBody RoleUpdateRequest request){
        UserResponse user = userService.updateUserRole(id,request.getRole());
        return user != null? ApiResponse.success(user) : ApiResponse.error("用户不存在");

    }

}
