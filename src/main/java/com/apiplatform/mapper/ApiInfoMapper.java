package com.apiplatform.mapper;

import com.apiplatform.entity.ApiInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 接口信息Mapper接口
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
@Mapper
public interface ApiInfoMapper extends BaseMapper<ApiInfo> {

    /**
     * 根据项目ID查询接口列表
     */
    List<ApiInfo> selectByProjectId(@Param("projectId") Long projectId);

    /**
     * 根据分组ID查询接口列表
     */
    List<ApiInfo> selectByGroupId(@Param("groupId") Long groupId);

    /**
     * 根据项目ID和路径查询接口（用于去重）
     */
    ApiInfo selectByProjectIdAndPath(@Param("projectId") Long projectId, 
                                        @Param("apiMethod") String apiMethod, 
                                        @Param("apiPath") String apiPath);

    /**
     * 统计项目接口数量
     */
    Integer countByProjectId(@Param("projectId") Long projectId);
}
