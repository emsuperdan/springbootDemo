package com.example.demo.config;

import com.example.demo.common.JwtTokenUtil;
import com.example.demo.service.UserDetailsServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT 认证过滤器（完整版本）
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Value("${jwt.token-header}")
    private String tokenHeader; // 请求头名称：Authorization

    @Value("${jwt.token-prefix}")
    private String tokenPrefix; // Token 前缀：Bearer

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        // 1. 从请求头获取 Token
        String authHeader = request.getHeader(tokenHeader);
        if (authHeader == null || !authHeader.startsWith(tokenPrefix)) {
            chain.doFilter(request, response);
            return;
        }

        // 2. 提取 Token（去掉 "Bearer " 前缀）
        String token = authHeader.substring(tokenPrefix.length()).trim();

        try {
            // 3. 解析 Token 中的用户名
            String username = jwtTokenUtil.getUsernameFromToken(token);

            // 4. 验证 Token 并注入认证信息到 Security 上下文
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                if (jwtTokenUtil.validateToken(token, userDetails)) {
                    // 构建认证对象
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities()
                    );
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    // 注入上下文（后续接口可通过 Security 获取当前用户）
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        } catch (Exception e) {
            // Token 无效，清空认证信息
            SecurityContextHolder.clearContext();
        }

        // 继续执行后续过滤器
        chain.doFilter(request, response);
    }
}