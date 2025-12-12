package com.example.forumtest.controller;

import com.example.forumtest.dto.ApiResponse;
import com.example.forumtest.pojo.User;
import com.example.forumtest.repository.UserRepository;
import com.example.forumtest.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author 蔡坤龙
 * @version 1.0
 */
@RestController
@RequestMapping("/debug")
public class DebugController {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JwtUtil jwtUtil;
    @GetMapping("/test-query")
    public ApiResponse<String> testQuery(@RequestParam String email) {
        try {
            System.out.println("🔍 测试查询: " + email);
            User user = userRepository.findByEmail(email);
            System.out.println("直接查询结果: " + user);

            if (user == null) {
                return ApiResponse.error("用户不存在");
            }

            return ApiResponse.success("找到用户: " + user.getUserName());

        } catch (Exception e) {
            System.out.println("❌ 查询异常详情:");
            e.printStackTrace();

            String errorMessage = "查询异常: " + e.getClass().getSimpleName() + " - " + e.getMessage();
            return ApiResponse.error(errorMessage);
        }
    }

    // 添加手动验证方法
    @GetMapping("/manual-check")
    public ApiResponse<String> manualCheck(@RequestParam String email) {
        try {
            System.out.println("🔍 手动检查用户: " + email);

            // 检查数据库连接
            System.out.println("检查数据库连接...");
            long userCount = userRepository.count();
            System.out.println("数据库用户总数: " + userCount);

            // 尝试其他查询方法
            System.out.println("尝试其他查询方式...");
            List<User> allUsers = userRepository.findAll();
            System.out.println("所有用户: " + allUsers);

            // 如果有用户，显示第一个用户的邮箱
            if (!allUsers.isEmpty()) {
                User firstUser = allUsers.get(0);
                System.out.println("第一个用户邮箱: " + firstUser.getEmail());
            }

            return ApiResponse.success("手动检查完成，请查看控制台日志");

        } catch (Exception e) {
            System.out.println("❌ 手动检查异常:");
            e.printStackTrace();
            return ApiResponse.error("手动检查异常: " + e.getMessage());
        }
    }

    // 添加Token解析调试接口
    @GetMapping("/token-info")
    public ApiResponse<Map<String, Object>> decodeToken(@RequestParam String token) {
        try {
            Map<String, Object> tokenInfo = new HashMap<>();

            // 提取基本信息
            String email = jwtUtil.extractEmail(token);
            String roles = jwtUtil.extractRoles(token);

            tokenInfo.put("email", email);
            tokenInfo.put("roles", roles);
            tokenInfo.put("isValid", jwtUtil.validateToken(token));

            // 验证用户存在性
            User user = userRepository.findByEmail(email);
            tokenInfo.put("userExists", user != null);
            if (user != null) {
                tokenInfo.put("userRole", user.getRole());
            }

            return ApiResponse.success("Token解析成功", tokenInfo);

        } catch (Exception e) {
            return ApiResponse.error("Token解析失败: " + e.getMessage());
        }
    }

    // 添加权限验证接口
    @GetMapping("/check-permission")
    public ApiResponse<String> checkPermission() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null) {
            return ApiResponse.error("未认证");
        }

        StringBuilder info = new StringBuilder();
        info.append("认证状态: ").append(authentication.isAuthenticated()).append("\n");
        info.append("用户名: ").append(authentication.getName()).append("\n");
        info.append("权限列表: ").append(authentication.getAuthorities()).append("\n");
        info.append("Principal类型: ").append(authentication.getPrincipal().getClass().getSimpleName());

        return ApiResponse.success(info.toString());
    }

}
