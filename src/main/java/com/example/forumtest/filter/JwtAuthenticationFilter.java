package com.example.forumtest.filter;

import com.example.forumtest.service.UserDetailsServiceImpl;
import com.example.forumtest.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * @author 蔡坤龙
 * @version 1.0
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        System.out.println("🔐 JWT Filter 开始执行");//
        // 1. 从请求头中获取Token
        final String authorizationHeader = request.getHeader("Authorization");

        String username = null;
        String email = null;
        String jwt = null;

        // 2. 检查Token格式：Bearer <token>
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            jwt = authorizationHeader.substring(7); // 去掉"Bearer "前缀
            try {
                email = jwtUtil.extractEmail(jwt);
                System.out.println("✅ 从Token提取到email: " + email);//
            } catch (Exception e) {
                logger.warn("JWT Token解析失败: " + e.getMessage());
            }
        }else {
            System.out.println("❌ 未找到有效的Authorization头");
        }

        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            System.out.println("🔍 开始验证用户: " + email);
            try {
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(email);
                System.out.println("✅ 加载用户详情成功: " + userDetails.getUsername());
                System.out.println("🔑 用户权限: " + userDetails.getAuthorities());

                if (jwtUtil.validateToken(jwt, userDetails)) {
                    System.out.println("✅ Token验证成功");

                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    System.out.println("🎉 SecurityContext认证设置完成");
                    System.out.println("当前认证用户: " + SecurityContextHolder.getContext().getAuthentication().getName());
                    System.out.println("当前权限: " + SecurityContextHolder.getContext().getAuthentication().getAuthorities());
                } else {
                    System.out.println("❌ Token验证失败");
                }
            } catch (Exception e) {
                System.out.println("❌ 用户验证异常: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            if (email == null) {
                System.out.println("❌ email为null，跳过认证设置");
            } else {
                System.out.println("ℹ️  SecurityContext已有认证，跳过设置");
            }
        }
        // 4. 继续过滤器链
        filterChain.doFilter(request, response);
    }
}




//        // 3. 如果Token有效且用户未认证，设置认证信息
//        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
//            UserDetails userDetails = this.userDetailsService.loadUserByUsername(email);
//
//            if (jwtUtil.validateToken(jwt, userDetails)) {
//                // 创建认证令牌
//                UsernamePasswordAuthenticationToken authentication =
//                        new UsernamePasswordAuthenticationToken(
//                                userDetails,
//                                null,
//                                userDetails.getAuthorities()
//                        );
//                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
//
//                // 设置到Security上下文
//                SecurityContextHolder.getContext().setAuthentication(authentication);
//
//                logger.info("用户 " + email + " 认证成功");
//            }
//        }