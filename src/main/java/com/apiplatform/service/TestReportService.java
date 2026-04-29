package com.apiplatform.service;

import com.apiplatform.entity.TestReport;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;
import java.util.Map;

/**
 * 测试报告服务接口
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
public interface TestReportService {

    /**
     * 分页查询测试报告
     */
    Page<TestReport> page(Integer pageNum, Integer pageSize, Long projectId, Integer reportType, String keyword);

    /**
     * 根据ID查询测试报告
     */
    TestReport getById(Long id);

    /**
     * 生成测试报告
     */
    TestReport generateReport(Long executionId, String reportName, Long userId);

    /**
     * 删除测试报告
     */
    boolean delete(Long id);

    /**
     * 批量删除测试报告
     */
    boolean deleteBatch(List<Long> ids);

    /**
     * 导出测试报告为HTML
     */
    String exportToHtml(Long id);

    /**
     * 导出测试报告为JSON
     */
    String exportToJson(Long id);

    /**
     * 统计项目测试报告数据
     */
    Map<String, Object> getReportStatistics(Long projectId);

    /**
     * 统计项目测试趋势
     */
    List<Map<String, Object>> getTestTrend(Long projectId, Integer days);
}
