package com.apiplatform.service;

import com.apiplatform.entity.TestCase;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

/**
 * 测试用例服务接口
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
public interface TestCaseService {

    /**
     * 分页查询测试用例
     */
    Page<TestCase> page(Integer pageNum, Integer pageSize, Long apiId, Long projectId, String keyword, Integer status);

    /**
     * 根据ID查询测试用例
     */
    TestCase getById(Long id);

    /**
     * 新增测试用例
     */
    boolean save(TestCase testCase);

    /**
     * 更新测试用例
     */
    boolean update(TestCase testCase);

    /**
     * 删除测试用例
     */
    boolean delete(Long id);

    /**
     * 批量删除测试用例
     */
    boolean deleteBatch(List<Long> ids);

    /**
     * 根据接口ID查询测试用例列表
     */
    List<TestCase> listByApiId(Long apiId);

    /**
     * 根据项目ID查询测试用例列表
     */
    List<TestCase> listByProjectId(Long projectId);

    /**
     * 复制测试用例
     */
    TestCase copy(Long id);

    /**
     * 统计测试用例数量
     */
    Long countByProjectId(Long projectId);

    /**
     * 按优先级统计
     */
    List<Object> countByPriority(Long projectId);
}
