package com.example.forumtest.mapper;

import com.example.forumtest.dto.request.ForumRequest;
import com.example.forumtest.dto.response.ForumResponse;
import com.example.forumtest.pojo.Forum;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 蔡坤龙
 * @version 1.0
 */
@Mapper(componentModel = "spring")
public interface ForumMapper {
    ForumMapper INSTANCE = Mappers.getMapper(ForumMapper.class);

    //请求参数转成实体类
    @Mapping(target = "id", ignore = true)
    Forum toEntity(ForumRequest forumRequest);

    // 实体类转成响应参数
    ForumResponse toResponse(Forum forum);
    //实体类列表转成响应参数列表
    List<ForumResponse> toResponse(List<Forum> forumList);

}
