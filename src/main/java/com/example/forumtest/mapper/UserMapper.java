package com.example.forumtest.mapper;


import com.example.forumtest.dto.request.UserCreatRequest;
import com.example.forumtest.dto.response.UserResponse;
import com.example.forumtest.pojo.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class); // 如果不使用Spring，可以用这种方式获取实例
    //用户请求dto转成用户实体
    @Mapping(target = "userId", ignore = true)
    User toEntity(UserCreatRequest request);

    //用户实体转成用户响应dto
    UserResponse toResponse(User user);

    //用户实体列表转成用户响应dto列表
    List<UserResponse> toResponses(List<User> users);

}
