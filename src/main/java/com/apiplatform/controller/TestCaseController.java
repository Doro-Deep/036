package com.apiplatform.controller;

import com.apiplatform.common.PageQuery;
import com.apiplatform.common.Result;
import com.apiplatform.entity.TestCase;
import com.apiplatform.mapper.TestCaseMapper;
import com.apiplatform.service.TestCaseService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 测试用例管理控制器
 * 提供测试用例的增删改查、执行、复制等功能
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
@Slf4j
@Tag(name = "测试用例管理", description = "测试用例增删改查、执行、复制等功能")
@RestController
@RequestMapping("/test/case")
public class TestCaseController {

    @Autowired
    private TestCaseService testCaseService;

    @Autowired
    private TestCaseMapper testCaseMapper;

    /**
     * 分页查询测试用例列表
     * 
     * @param pageQuery 分页查询参数
     * @param apiId     接口ID
     * @param projectId 项目ID
     * @return 分页结果
     */
    @Operation(summary = "分页查询测试用例", description = "分页查询测试用例列表，支持接口/项目筛选")
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('test:case:query')")
    public Result<Page<TestCase>> list(PageQuery pageQuery,
                                        @RequestParam(required = false) Long apiId,
                                        @RequestParam(required = false) Long projectId) {
        log.info("分页查询测试用例列表, pageNum: {}, pageSize: {}, apiId: {}, projectId: {}",
                pageQuery.getPageNum(), pageQuery.getPageSize(), apiId, projectId);

        Page<TestCase> result = testCaseService.page(
                pageQuery.getPageNum(),
                pageQuery.getPageSize(),
                apiId,
                projectId,
                pageQuery.getKeyword(),
                pageQuery.getStatus()
        );

        return Result.success(result);
    }

    /**
     * 根据接口ID查询测试用例列表
     * 
     * @param apiId 接口ID
     * @return 测试用例列表
     */
    @Operation(summary = "查询接口的测试用例", description = "根据接口ID查询所有测试用例")
    @GetMapping("/api/{apiId}")
    @PreAuthorize("hasAuthority('test:case:query')")
    public Result<List<TestCase>> listByApiId(@PathVariable Long apiId) {
        log.info("查询接口的测试用例, apiId: {}", apiId);
        List<TestCase> testCases = testCaseService.listByApiId(apiId);
        return Result.success(testCases);
    }

    /**
     * 根据ID查询测试用例详情
     * 
     * @param id 测试用例ID
     * @return 测试用例详情
     */
    @Operation(summary = "查询测试用例详情", description = "根据ID查询测试用例详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('test:case:query')")
    public Result<TestCase> getById(@PathVariable Long id) {
        log.info("查询测试用例详情, id: {}", id);
        TestCase testCase = testCaseService.getById(id);
        
        if (testCase == null) {
            return Result.error("测试用例不存在");
        }
        
        return Result.success(testCase);
    }

    /**
     * 新增测试用例
     * 
     * @param testCase 测试用例信息
     * @return 新增结果
     */
    @Operation(summary = "新增测试用例", description = "创建新测试用例")
    @PostMapping
    @PreAuthorize("hasAuthority('test:case:add')")
    public Result<TestCase> save(@RequestBody TestCase testCase) {
        log.info("新增测试用例: {}", testCase.getCaseName());

        boolean success = testCaseService.save(testCase);
        if (success) {
            log.info("测试用例新增成功: {}", testCase.getId());
            return Result.success(testCase);
        } else {
            log.error("测试用例新增失败");
            return Result.error("新增失败");
        }
    }

    /**
     * 更新测试用例
     * 
     * @param testCase 测试用例信息
     * @return 更新结果
     */
    @Operation(summary = "更新测试用例", description = "更新测试用例信息")
    @PutMapping
    @PreAuthorize("hasAuthority('test:case:edit')")
    public Result<TestCase> update(@RequestBody TestCase testCase) {
        log.info("更新测试用例, id: {}", testCase.getId());

        // 检查测试用例是否存在
        TestCase existCase = testCaseService.getById(testCase.getId());
        if (existCase == null) {
            return Result.error("测试用例不存在");
        }

        boolean success = testCaseService.update(testCase);
        if (success) {
            log.info("测试用例更新成功: {}", testCase.getId());
            return Result.success(testCase);
        } else {
            log.error("测试用例更新失败: {}", testCase.getId());
            return Result.error("更新失败");
        }
    }

    /**
     * 删除测试用例
     * 
     * @param id 测试用例ID
     * @return 删除结果
     */
    @Operation(summary = "删除测试用例", description = "根据ID删除测试用例")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('test:case:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        log.info("删除测试用例, id: {}", id);

        // 检查测试用例是否存在
        TestCase testCase = testCaseService.getById(id);
        if (testCase == null) {
            return Result.error("测试用例不存在");
        }

        boolean success = testCaseService.delete(id);
        if (success) {
            log.info("测试用例删除成功: {}", id);
            return Result.success();
        } else {
            log.error("测试用例删除失败: {}", id);
            return Result.error("删除失败");
        }
    }

    /**
     * 批量删除测试用例
     * 
     * @param ids 测试用例ID列表
     * @return 删除结果
     */
    @Operation(summary = "批量删除测试用例", description = "批量删除测试用例")
    @DeleteMapping("/batch")
    @PreAuthorize("hasAuthority('test:case:delete')")
    public Result<Void> deleteBatch(@RequestBody List<Long> ids) {
        log.info("批量删除测试用例, ids: {}", ids);

        if (ids == null || ids.isEmpty()) {
            return Result.error("请选择要删除的测试用例");
        }

        boolean success = testCaseService.deleteBatch(ids);
        if (success) {
            log.info("批量删除测试用例成功");
            return Result.success();
        } else {
            log.error("批量删除测试用例失败");
            return Result.error("删除失败");
        }
    }

    /**
     * 复制测试用例
     * 
     * @param id 源测试用例ID
     * @return 新测试用例
     */
    @Operation(summary = "复制测试用例", description = "复制一个已有的测试用例")
    @PostMapping("/copy/{id}")
    @PreAuthorize("hasAuthority('test:case:add')")
    public Result<TestCase> copy(@PathVariable Long id) {
        log.info("复制测试用例, id: {}", id);

        TestCase newCase = testCaseService.copy(id);
        if (newCase != null) {
            log.info("测试用例复制成功, 新ID: {}", newCase.getId());
            return Result.success(newCase);
        } else {
            log.error("测试用例复制失败");
            return Result.error("复制失败，源测试用例不存在");
        }
    }

    /**
     * 统计测试用例数量
     * 
     * @param projectId 项目ID
     * @return 测试用例数量
     */
    @Operation(summary = "统计测试用例数量", description = "统计项目测试用例数量")
    @GetMapping("/count")
    @PreAuthorize("hasAuthority('test:case:query')")
    public Result<Long> count(@RequestParam(required = false) Long projectId) {
        Long count = testCaseService.countByProjectId(projectId);
        return Result.success(count);
    }

    /**
     * 按优先级统计测试用例
     * 
     * @param projectId 项目ID
     * @return 统计结果
     */
    @Operation(summary = "按优先级统计", description = "按优先级统计测试用例数量")
    @GetMapping("/stats")
    @PreAuthorize("hasAuthority('test:case:query')")
    public Result<List<Object>> stats(@RequestParam(required = false) Long projectId) {
        List<Object> stats = testCaseService.countByPriority(projectId);
        return Result.success(stats);
    }
}
