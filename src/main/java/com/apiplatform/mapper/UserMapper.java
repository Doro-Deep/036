package com.apiplatform.mapper;

import com.apiplatform.entity.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户Mapper接口
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据用户名查询用户（含角色信息）
     */
    User selectUserWithRolesByUsername(@Param("username") String username);

    /**
     * 查询用户的所有权限编码
     */
    List<String> selectPermissionsByUserId(@Param("userId") Long userId);

    /**
     * 查询用户的所有角色编码
     */
    List<String> selectRolesByUserId(@Param("userId") Long userId);
}
