package com.example.forumtest.repository;

import com.example.forumtest.pojo.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    //按用户名查找用户
    List<User> findByUserName(String userName);
    //按邮箱查找用户
    @Query("SELECT u FROM User u WHERE u.email = :email")
    User findByEmail(@Param("email") String email);

    List<User> findByUserNameContaining(String userName);
    // 检查邮箱是否存在
    boolean existsByEmail(String email);
    List<User> findByRole(com.example.forumtest.pojo.Role role);
}
