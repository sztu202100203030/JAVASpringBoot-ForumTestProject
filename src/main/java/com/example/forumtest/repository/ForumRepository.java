package com.example.forumtest.repository;

import com.example.forumtest.pojo.Forum;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * @author 蔡坤龙
 * @version 1.0
 */
public interface ForumRepository extends JpaRepository<Forum, Long> {
    Forum findByName(String name);
    Optional<Forum> findById(int id);

    // 查找所有根版块（没有父版块的版块）
    List<Forum> findByParentForumIsNullOrderByDisplayOrderAsc();

    // 查找特定父版块下的所有子版块
//    List<Forum> findByParentForumIdOrderByDisplayOrderAsc(Integer parentForumId);

    Boolean existsByName(String name);
}
