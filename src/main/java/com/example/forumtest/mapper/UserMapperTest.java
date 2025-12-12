package com.example.forumtest.mapper;

import com.example.forumtest.dto.request.UserCreatRequest;
import com.example.forumtest.dto.response.UserResponse;
import com.example.forumtest.pojo.User;

public class UserMapperTest {
    public static void main(String[] args) {
        UserCreatRequest userRequest = new UserCreatRequest();
        userRequest.setUserName("test");
        userRequest.setPassword("123456");
        userRequest.setEmail("test@test.com");

        User user = UserMapper.INSTANCE.toEntity(userRequest);
        System.out.println(user);
        UserResponse response = UserMapper.INSTANCE.toResponse(user);
        System.out.println(response);
    }
}
