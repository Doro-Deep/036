package com.apiplatform.security;

import com.apiplatform.entity.User;
import com.apiplatform.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户详情服务实现类
 * 实现Spring Security的UserDetailsService接口
 * 用于从数据库加载用户信息
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
@Slf4j
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserMapper userMapper;

    /**
     * 根据用户名加载用户信息
     * 
     * @param username 用户名
     * @return UserDetails 用户详情
     * @throws UsernameNotFoundException 用户名不存在异常
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("开始加载用户信息, 用户名: {}", username);
        
        // 查询用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username)
                        .eq(User::getIsDeleted, 0)
        );

        if (user == null) {
            log.error("用户不存在: {}", username);
            throw new UsernameNotFoundException("用户名或密码错误");
        }

        // 查询用户角色
        List<String> roles = userMapper.selectRolesByUserId(user.getId());
        
        // 查询用户权限
        List<String> permissions = userMapper.selectPermissionsByUserId(user.getId());

        log.debug("用户信息加载完成, 用户名: {}, 角色: {}, 权限数: {}", 
                username, roles, permissions.size());

        return new LoginUser(user, roles, permissions);
    }
}
