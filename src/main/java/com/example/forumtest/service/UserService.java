package com.example.forumtest.service;


import com.example.forumtest.dto.request.UserCreatRequest;
import com.example.forumtest.dto.response.UserResponse;
import com.example.forumtest.pojo.Role;
import com.example.forumtest.pojo.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
    UserResponse createUser(UserCreatRequest user);  //创建用户
    UserResponse createAdmin(UserCreatRequest user);  //创建管理员


    void deleteUser(int id);  //删除用户


    List<UserResponse> getAllUsers();  //获取所有用户
    UserResponse getUserByEmail(String email);  //根据邮箱获取用户
    List<UserResponse> getUserByUsername(String username);  //根据用户名获取用户
    UserResponse getUserById(int id);  //根据id获取用户
    List<UserResponse> getUsersByRole(Role role); // 根据角色权限获取用户


    UserResponse updateUser(int id, UserCreatRequest userRequest);  //更新用户信息
    UserResponse updateUserRole(int id, Role role); // 更新用户角色

}
