package com.example.forumtest.controller;

import com.example.forumtest.annotation.Loggable;
import com.example.forumtest.annotation.RequireAdmin;
import com.example.forumtest.dto.ApiResponse;
import com.example.forumtest.dto.request.ForumRequest;
import com.example.forumtest.dto.response.ForumResponse;
import com.example.forumtest.service.ForumService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author 蔡坤龙
 * @version 1.0
 */
@RestController
@RequestMapping("/forums")
public class ForumController {
    @Autowired
    private ForumService forumService;


    @Loggable(value="创建板块")
    @RequireAdmin
    @PostMapping
    public ApiResponse<ForumResponse> createForum(@Valid @RequestBody ForumRequest forumRequest) {
        return ApiResponse.success(forumService.createForum(forumRequest));
    }

    @Loggable(value="创建子板块")
    @RequireAdmin
    @PostMapping("/{parentId}/subForums")
    public ApiResponse<ForumResponse> createSubForum(@PathVariable int parentId, @Valid @RequestBody ForumRequest forumRequest) {
        return ApiResponse.success(forumService.createSubForum(parentId, forumRequest));
    }

    @Loggable(value="删除板块")
    @RequireAdmin
    @DeleteMapping("/{forumId}")
    public ApiResponse<Void> deleteForum(@PathVariable int forumId) {
        forumService.deleteForum(forumId);
        return ApiResponse.success("板块删除成功");
    }

    @Loggable(value="根据ID获取板块")
    @GetMapping("/{forumId}")
    public ApiResponse<ForumResponse> getForumById(@PathVariable int forumId) {
        return ApiResponse.success(forumService.getForumById(forumId));
    }

    @Loggable(value="根据名字获取板块")
    @GetMapping(value = "/search")
    public ApiResponse<ForumResponse> getForumByName(@RequestParam String name) {
        return ApiResponse.success(forumService.getForumByName(name));
    }

    @Loggable(value="获取子板块列表")
    @GetMapping("/{forumId}/subForums")
    public ApiResponse<List<ForumResponse>> getSubForums(@PathVariable int forumId) {
        return ApiResponse.success(forumService.getSubForums(forumId));
    }


    @Loggable(value="获取所有父板块")
    @GetMapping
    public ApiResponse<List<ForumResponse>> getForums() {
        return ApiResponse.success(forumService.getParentForums());
    }

    @Loggable(value="更新板块")
    @RequireAdmin
    @PutMapping("/{forumId}")
    public ApiResponse<ForumResponse> updateForum(@PathVariable int forumId, @Valid @RequestBody ForumRequest forumRequest) {
        return ApiResponse.success(forumService.updateForum(forumId, forumRequest));
    }

}
