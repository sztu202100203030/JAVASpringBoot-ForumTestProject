package com.example.forumtest.service;

import com.example.forumtest.dto.request.ForumRequest;
import com.example.forumtest.dto.response.ForumResponse;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author 蔡坤龙
 * @version 1.0
 */
public interface ForumService {
    ForumResponse createForum(ForumRequest forumRequest);//创建板块
    ForumResponse createSubForum(int parentId, ForumRequest forumRequest);//创建某一板块的子板块

    void deleteForum(int forumId);//删除板块
    void deleteSubForum(int parentId, int subForumId);//删除子板块

    ForumResponse getForumById(int forumId);//根据id获取某个板块
    ForumResponse getForumByName(String name);//根据板块名获取某个板块
    List<ForumResponse> getSubForums(int forumId);//获取某个板块的子板块列表
    List<ForumResponse> getParentForums();  //获取所有父板块列表

    ForumResponse updateForum(int forumId, ForumRequest forumRequest);//更新板块信息
}
