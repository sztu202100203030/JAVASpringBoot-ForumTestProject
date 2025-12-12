package com.example.forumtest.service;

import com.example.forumtest.dto.request.ForumRequest;
import com.example.forumtest.dto.response.ForumResponse;
import com.example.forumtest.mapper.ForumMapper;
import com.example.forumtest.pojo.Forum;
import com.example.forumtest.repository.ForumRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author 蔡坤龙
 * @version 1.0
 */
@Service
public class ForumServiceImpl implements ForumService {
    @Autowired
    private ForumRepository forumRepository;
    @Autowired
    private ForumMapper forumMapper;

    public ForumResponse createForum(ForumRequest forumRequest){
        Forum existForum = forumRepository.findByName(forumRequest.getName());
        if (existForum!= null) {
            throw new IllegalArgumentException("该板块名已存在，请更换");
        }
        Forum forum = forumMapper.toEntity(forumRequest);
        forumRepository.save(forum);
        return forumMapper.toResponse(forum);
    }


    @Transactional
    public ForumResponse createSubForum(int parentId, ForumRequest forumRequest){
        Forum parentForum =forumRepository.findById(parentId)
                .orElseThrow(() -> new IllegalArgumentException("父板块不存在"));

        Forum existForum = forumRepository.findByName(forumRequest.getName());
        if (existForum!= null) {
            throw new IllegalArgumentException("该板块名已存在，请更换");
        }
        Forum subForum = forumMapper.toEntity(forumRequest);
        subForum.setParentForum(parentForum);
        parentForum.addSubForum(subForum);
        forumRepository.save(subForum);
        return forumMapper.toResponse(subForum);
    }//创建某一板块的子板块


    @Transactional
    public void deleteForum(int forumId){
        Forum forum = forumRepository.findById(forumId)
                .orElseThrow(()-> new IllegalArgumentException("板块不存在"));
        forumRepository.delete(forum);
    }//删除板块


    public void deleteSubForum(int parentId, int subForumId){}//删除子板块

    public ForumResponse getForumById(int forumId){
        return forumRepository.findById(forumId)
                .map(forumMapper::toResponse)
                .orElseThrow(()-> new IllegalArgumentException("板块不存在"));
    }//根据id获取某个板块


    public ForumResponse getForumByName(String name){
        Forum existForum = forumRepository.findByName(name);
        if (existForum == null) {
            throw new IllegalArgumentException("板块不存在");
        }
        return forumMapper.toResponse(existForum);
    }//根据板块名获取某个板块


    public List<ForumResponse> getSubForums(int forumId){
        return forumRepository.findById(forumId)
                .map(forum -> forumMapper.toResponse(forum.getSubForums()))
                .orElseThrow(()-> new IllegalArgumentException("板块不存在"));
    }//获取某个板块的子板块列表


    public List<ForumResponse> getParentForums(){
        return forumMapper.toResponse(forumRepository.findByParentForumIsNullOrderByDisplayOrderAsc());
    } //获取所有父板块列表

    public ForumResponse updateForum(int forumId, ForumRequest forumRequest){
        Forum forum = forumRepository.findById(forumId)
                .orElseThrow(()-> new IllegalArgumentException("板块不存在"));
        if(forum.getName().equals(forumRequest.getName())){
            forum.setDescription(forumRequest.getDescription());
            forum.setDisplayOrder(forumRequest.getDisplayOrder());
            forumRepository.save(forum);
            return forumMapper.toResponse(forum);
        }else{
            Forum existForum = forumRepository.findByName(forumRequest.getName());
            if (existForum!= null) {
                throw new IllegalArgumentException("该板块名已存在，请更换");
            }
            forum.setName(forumRequest.getName());
            forum.setDescription(forumRequest.getDescription());
            forum.setDisplayOrder(forumRequest.getDisplayOrder());
            forumRepository.save(forum);
            return forumMapper.toResponse(forum);
        }
    }//更新板块信息
}
