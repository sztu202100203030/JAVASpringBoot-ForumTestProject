package com.example.forumtest.mapper;

import com.example.forumtest.dto.request.PostRequest;
import com.example.forumtest.dto.response.PostListResponse;
import com.example.forumtest.dto.response.PostResponse;
import com.example.forumtest.pojo.Post;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 蔡坤龙
 * @version 1.0
 */
@Mapper(componentModel = "spring")
public interface PostMapper {
    ForumMapper INSTANCE = Mappers.getMapper(ForumMapper.class);

    //请求参数转成实体类
    @Mapping(target = "id", ignore = true)
    Post toEntity(PostRequest postRequest);

    //实体类转成响应参数帖子详情
    PostResponse toPostResponse(Post post);

    //实体类列表转成响应参数列表 帖子列表
    List<PostResponse> toPostResponse(List<Post> postList);

    PostListResponse toPostListResponse(Post post);
    List<PostListResponse> toPostListResponse(List<Post> postList);

}
