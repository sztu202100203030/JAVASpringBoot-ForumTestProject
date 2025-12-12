package com.example.forumtest.service;

import com.example.forumtest.pojo.User;
import com.example.forumtest.repository.UserRepository;
import com.example.forumtest.security.CustomUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;

/**
 * @author 蔡坤龙
 * @version 1.0
 */

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    /**
     * 现在通过邮箱加载用户（邮箱是唯一标识）
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // 通过邮箱查找用户
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在，邮箱: " + email);
        }
        // 调试信息
        System.out.println("=== 密码验证调试信息 ===");
        System.out.println("用户邮箱: " + user.getEmail());
        System.out.println("数据库中存储的密码: " + user.getPassword());
        System.out.println("密码长度: " + (user.getPassword() != null ? user.getPassword().length() : 0));
        System.out.println("=== 结束调试信息 ===");

        return new CustomUserDetails(user);
        // 构建UserDetails，包含角色信息
//        return new org.springframework.security.core.userdetails.User(
//                user.getEmail(),           // 使用邮箱作为用户名
//                user.getPassword(),        // 加密后的密码
//                getAuthorities(user)       // 用户角色
//        );
    }

    /**
     * 根据用户角色生成权限列表
     */
    private Collection<? extends GrantedAuthority> getAuthorities(User user) {
        // 将角色转换为Spring Security的GrantedAuthority
        // 格式：ROLE_ADMIN 或 ROLE_USER
        String role = "ROLE_" + user.getRole().name();
        return Collections.singletonList(new SimpleGrantedAuthority(role));
    }
}
