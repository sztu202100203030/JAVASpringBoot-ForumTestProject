package com.example.forumtest.security;

import com.example.forumtest.pojo.User;
import com.example.forumtest.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * @author 蔡坤龙
 * @version 1.0
 */

@Component
public class SecurityUtil {

    @Autowired
    private UserRepository userRepository;

    /**
     * 获取当前登录用户的ID
     */
    public Integer getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails)) {
            throw new RuntimeException("用户未登录");
        }
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        return userDetails.getUser().getUserId();
    }

    /**
     * 获取当前登录用户的完整信息
     */
    public User getCurrentUser() {
        Integer userId = getCurrentUserId();
        return userRepository.getReferenceById(userId);
    }
}