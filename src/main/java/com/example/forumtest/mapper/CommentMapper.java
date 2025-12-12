package com.example.forumtest.mapper;

import com.example.forumtest.dto.response.CommentResponse;
import com.example.forumtest.pojo.Comment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CommentMapper {
    @Mapping(target = "postId", expression = "java(comment.getPostId())")
    @Mapping(target = "parentId", expression = "java(comment.getParentId())")
    @Mapping(target = "authorId", expression = "java(comment.getAuthorId())")
    @Mapping(target = "authorName", expression = "java(comment.getAuthorName())")
    @Mapping(target = "replyToUserId", expression = "java(comment.getReplyToUserId())")
    @Mapping(target = "replyToUserName", expression = "java(comment.getReplyToUserName())")
    @Mapping(target = "replyCount", ignore = true) // 由服务层填充
    CommentResponse toResponse(Comment comment);

    List<CommentResponse> toResponse(List<Comment> comments);
}

