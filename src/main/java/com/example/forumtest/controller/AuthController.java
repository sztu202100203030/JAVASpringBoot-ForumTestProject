package com.example.forumtest.controller;

import com.example.forumtest.annotation.Loggable;
import com.example.forumtest.dto.ApiResponse;
import com.example.forumtest.dto.request.LoginRequest;
import com.example.forumtest.dto.response.LoginResponse;
import com.example.forumtest.pojo.User;
import com.example.forumtest.repository.UserRepository;
import com.example.forumtest.util.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

/**
 * @author 蔡坤龙
 * @version 1.0
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    /**
     * 用户登录（使用邮箱和密码）
     */
    @Loggable("用户登录")
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        System.out.println("=== 登录流程开始 ===");
        System.out.println("接收到的登录请求: " + loginRequest.getEmail() + " / " + loginRequest.getPassword());
        try {
            // 使用邮箱和密码进行认证
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(),  // 使用邮箱作为用户名
                            loginRequest.getPassword()
                    )
            );
            System.out.println("✅ Spring Security认证成功");
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // 生成JWT Token
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String token = jwtUtil.generateToken(userDetails);

            // 获取完整的用户信息（包含角色、用户名等）
            User user = userRepository.findByEmail(userDetails.getUsername());

            // 返回登录响应
            LoginResponse loginResponse = new LoginResponse(
                    token,
                    user.getEmail(),
                    user.getUserName(),
                    user.getRole(),
                    user.getUserId()
            );
            System.out.println("🎉 登录成功，生成Token");
            return ApiResponse.success("登录成功", loginResponse);

        } catch (Exception e) {
            return ApiResponse.error("邮箱或密码错误");
        }
    }

    /**
     * 获取当前用户信息
     */
    @Loggable("获取当前用户信息")
    @GetMapping("/me")
    public ApiResponse<LoginResponse> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            User user = userRepository.findByEmail(email);

            if (user != null) {
                LoginResponse userInfo = new LoginResponse(
                        null, // 不返回token
                        user.getEmail(),
                        user.getUserName(),
                        user.getRole(),
                        user.getUserId()
                );
                return ApiResponse.success(userInfo);
            }
        }
        return ApiResponse.error("用户未认证");
    }


}