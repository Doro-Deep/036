package com.apiplatform.mapper;

import com.apiplatform.entity.TestCase;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 测试用例Mapper接口
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
@Mapper
public interface TestCaseMapper extends BaseMapper<TestCase> {

    /**
     * 根据接口ID查询测试用例列表
     */
    List<TestCase> selectByApiId(@Param("apiId") Long apiId);

    /**
     * 根据项目ID查询测试用例列表
     */
    List<TestCase> selectByProjectId(@Param("projectId") Long projectId);

    /**
     * 统计项目测试用例数量
     */
    Integer countByProjectId(@Param("projectId") Long projectId);

    /**
     * 根据优先级统计
     */
    List<java.util.Map<String, Object>> countByPriority(@Param("projectId") Long projectId);
}
