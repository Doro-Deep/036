package com.apiplatform.service.impl;

import com.apiplatform.entity.TestCase;
import com.apiplatform.mapper.TestCaseMapper;
import com.apiplatform.service.TestCaseService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 测试用例服务实现类
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
@Slf4j
@Service
public class TestCaseServiceImpl implements TestCaseService {

    @Autowired
    private TestCaseMapper testCaseMapper;

    @Override
    public Page<TestCase> page(Integer pageNum, Integer pageSize, Long apiId, 
                                Long projectId, String keyword, Integer status) {
        log.debug("分页查询测试用例, pageNum: {}, pageSize: {}, apiId: {}, projectId: {}", 
                pageNum, pageSize, apiId, projectId);

        Page<TestCase> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<TestCase> wrapper = new LambdaQueryWrapper<>();

        // 条件查询
        if (apiId != null) {
            wrapper.eq(TestCase::getApiId, apiId);
        }
        if (projectId != null) {
            wrapper.eq(TestCase::getProjectId, projectId);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(TestCase::getCaseName, keyword);
        }
        if (status != null) {
            wrapper.eq(TestCase::getStatus, status);
        }

        // 排序
        wrapper.orderByDesc(TestCase::getCreateTime);

        return testCaseMapper.selectPage(page, wrapper);
    }

    @Override
    public TestCase getById(Long id) {
        return testCaseMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean save(TestCase testCase) {
        log.info("新增测试用例: {}", testCase.getCaseName());
        
        if (testCase.getStatus() == null) {
            testCase.setStatus(1);
        }
        if (testCase.getPriority() == null) {
            testCase.setPriority(2); // 默认中优先级
        }

        int result = testCaseMapper.insert(testCase);
        return result > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean update(TestCase testCase) {
        log.info("更新测试用例, id: {}", testCase.getId());
        int result = testCaseMapper.updateById(testCase);
        return result > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean delete(Long id) {
        log.info("删除测试用例, id: {}", id);
        int result = testCaseMapper.deleteById(id);
        return result > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteBatch(List<Long> ids) {
        log.info("批量删除测试用例, ids: {}", ids);
        // 逻辑删除（MyBatis-Plus BaseMapper提供的批量删除方法）
        int result = testCaseMapper.deleteBatchIds(ids);
        return result > 0;
    }

    @Override
    public List<TestCase> listByApiId(Long apiId) {
        LambdaQueryWrapper<TestCase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TestCase::getApiId, apiId)
               .eq(TestCase::getIsDeleted, 0)
               .orderByDesc(TestCase::getCreateTime);
        return testCaseMapper.selectList(wrapper);
    }

    @Override
    public List<TestCase> listByProjectId(Long projectId) {
        LambdaQueryWrapper<TestCase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TestCase::getProjectId, projectId)
               .eq(TestCase::getIsDeleted, 0)
               .orderByDesc(TestCase::getCreateTime);
        return testCaseMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TestCase copy(Long id) {
        log.info("复制测试用例, id: {}", id);
        
        TestCase original = testCaseMapper.selectById(id);
        if (original == null) {
            return null;
        }

        TestCase copy = new TestCase();
        BeanUtils.copyProperties(original, copy);
        copy.setId(null);
        copy.setCaseName(original.getCaseName() + " (副本)");
        copy.setCreateTime(LocalDateTime.now());
        copy.setUpdateTime(LocalDateTime.now());

        testCaseMapper.insert(copy);
        return copy;
    }

    @Override
    public Long countByProjectId(Long projectId) {
        LambdaQueryWrapper<TestCase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TestCase::getProjectId, projectId)
               .eq(TestCase::getIsDeleted, 0);
        return testCaseMapper.selectCount(wrapper);
    }

    @Override
    public List<Object> countByPriority(Long projectId) {
        // 简化实现，实际项目中可以使用自定义SQL
        return null;
    }
}
