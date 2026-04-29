package com.apiplatform.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT认证过滤器
 * 用于拦截请求，验证JWT Token，设置认证信息
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Value("${jwt.header}")
    private String header;

    @Value("${jwt.prefix}")
    private String prefix;

    /**
     * 执行过滤逻辑
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) 
            throws ServletException, IOException {
        
        // 获取请求路径
        String requestURI = request.getRequestURI();
        log.debug("JWT过滤器处理请求: {}", requestURI);

        // 从请求头获取Token
        String token = request.getHeader(header);
        
        // 如果Token存在且有前缀
        if (StringUtils.hasText(token) && token.startsWith(prefix + " ")) {
            // 去除前缀
            token = token.substring(prefix.length() + 1);
            
            try {
                // 从Token获取用户名
                String username = jwtTokenUtil.getUsernameFromToken(token);
                
                // 验证用户名存在且当前SecurityContext中没有认证信息
                if (StringUtils.hasText(username) 
                        && SecurityContextHolder.getContext().getAuthentication() == null) {
                    
                    // 验证Token有效性
                    if (jwtTokenUtil.validateToken(token, username)) {
                        // 加载用户信息
                        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                        
                        // 创建认证令牌
                        UsernamePasswordAuthenticationToken authentication = 
                                new UsernamePasswordAuthenticationToken(
                                        userDetails, 
                                        null, 
                                        userDetails.getAuthorities()
                                );
                        authentication.setDetails(
                                new WebAuthenticationDetailsSource().buildDetails(request)
                        );
                        
                        // 设置到SecurityContext
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                        
                        log.debug("用户 {} 认证成功", username);
                    }
                }
            } catch (Exception e) {
                log.error("JWT Token验证失败: {}", e.getMessage());
            }
        }

        // 继续执行过滤器链
        filterChain.doFilter(request, response);
    }
}
