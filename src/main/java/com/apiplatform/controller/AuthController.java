package com.apiplatform.controller;

import com.apiplatform.common.Result;
import com.apiplatform.dto.LoginDTO;
import com.apiplatform.entity.User;
import com.apiplatform.mapper.UserMapper;
import com.apiplatform.security.JwtTokenUtil;
import com.apiplatform.security.LoginUser;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 认证控制器
 * 处理登录、登出、注册、Token刷新等认证相关接口
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
@Slf4j
@Tag(name = "认证管理", description = "登录、登出、注册、Token刷新等认证接口")
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${jwt.prefix}")
    private String prefix;

    @Value("${jwt.header}")
    private String header;

    /**
     * 用户登录
     * 
     * @param loginDTO 登录请求参数
     * @return 登录结果（包含Token）
     */
    @Operation(summary = "用户登录", description = "用户名密码登录，返回JWT Token")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginDTO loginDTO) {
        log.info("用户登录请求: {}", loginDTO.getUsername());

        try {
            // 创建认证令牌
            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword());

            // 执行认证
            Authentication authentication = authenticationManager.authenticate(authToken);

            // 设置认证信息到SecurityContext
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // 获取登录用户信息
            LoginUser loginUser = (LoginUser) authentication.getPrincipal();
            User user = loginUser.getUser();

            // 更新用户登录信息
            user.setLastLoginTime(LocalDateTime.now());
            userMapper.updateById(user);

            // 生成JWT Token
            String roles = String.join(",", loginUser.getRoles());
            String token = jwtTokenUtil.generateToken(user.getId(), user.getUsername(), roles);

            // 构建返回数据
            Map<String, Object> result = new HashMap<>();
            result.put("token", prefix + " " + token);
            result.put("tokenType", prefix);
            result.put("userId", user.getId());
            result.put("username", user.getUsername());
            result.put("nickname", user.getNickname());
            result.put("avatar", user.getAvatar());
            result.put("roles", loginUser.getRoles());
            result.put("permissions", loginUser.getPermissions());

            log.info("用户登录成功: {}", loginDTO.getUsername());
            return Result.success("登录成功", result);

        } catch (Exception e) {
            log.error("用户登录失败: {}", e.getMessage());
            return Result.error("用户名或密码错误");
        }
    }

    /**
     * 用户注册
     * 
     * @param user 用户信息
     * @return 注册结果
     */
    @Operation(summary = "用户注册", description = "新用户注册")
    @PostMapping("/register")
    public Result<Void> register(@RequestBody User user) {
        log.info("用户注册请求: {}", user.getUsername());

        // 检查用户名是否已存在
        User existUser = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, user.getUsername())
                        .eq(User::getIsDeleted, 0)
        );

        if (existUser != null) {
            return Result.error("用户名已存在");
        }

        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setStatus(1);

        // 插入用户
        int result = userMapper.insert(user);

        if (result > 0) {
            log.info("用户注册成功: {}", user.getUsername());
            return Result.success();
        } else {
            log.error("用户注册失败: {}", user.getUsername());
            return Result.error("注册失败");
        }
    }

    /**
     * 刷新Token
     * 
     * @param request HTTP请求
     * @return 新的Token
     */
    @Operation(summary = "刷新Token", description = "刷新JWT Token有效期")
    @PostMapping("/refresh")
    public Result<Map<String, Object>> refreshToken(HttpServletRequest request) {
        log.info("刷新Token请求");

        // 获取请求头中的Token
        String token = request.getHeader(header);

        if (token == null || !token.startsWith(prefix + " ")) {
            return Result.error("无效的Token");
        }

        // 去除前缀
        token = token.substring(prefix.length() + 1);

        try {
            // 检查Token是否即将过期
            String username = jwtTokenUtil.getUsernameFromToken(token);
            User user = userMapper.selectOne(
                    new LambdaQueryWrapper<User>()
                            .eq(User::getUsername, username)
                            .eq(User::getIsDeleted, 0)
            );

            if (user == null) {
                return Result.error("用户不存在");
            }

            // 刷新Token
            List<String> roles = userMapper.selectRolesByUserId(user.getId());
            String rolesStr = String.join(",", roles);
            String newToken = jwtTokenUtil.generateToken(user.getId(), user.getUsername(), rolesStr);

            Map<String, Object> result = new HashMap<>();
            result.put("token", prefix + " " + newToken);
            result.put("tokenType", prefix);

            log.info("Token刷新成功, 用户: {}", username);
            return Result.success("刷新成功", result);

        } catch (Exception e) {
            log.error("Token刷新失败: {}", e.getMessage());
            return Result.error("Token刷新失败");
        }
    }

    /**
     * 获取当前用户信息
     * 
     * @return 用户信息
     */
    @Operation(summary = "获取当前用户信息", description = "获取当前登录用户的详细信息")
    @GetMapping("/info")
    public Result<Map<String, Object>> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !(authentication.getPrincipal() instanceof LoginUser)) {
            return Result.error("用户未登录");
        }

        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        User user = loginUser.getUser();

        Map<String, Object> result = new HashMap<>();
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("nickname", user.getNickname());
        result.put("email", user.getEmail());
        result.put("phone", user.getPhone());
        result.put("avatar", user.getAvatar());
        result.put("status", user.getStatus());
        result.put("roles", loginUser.getRoles());
        result.put("permissions", loginUser.getPermissions());

        return Result.success(result);
    }

    /**
     * 用户登出
     * 
     * @return 登出结果
     */
    @Operation(summary = "用户登出", description = "退出登录")
    @PostMapping("/logout")
    public Result<Void> logout() {
        // 清除SecurityContext中的认证信息
        SecurityContextHolder.clearContext();
        log.info("用户登出成功");
        return Result.success();
    }
}
