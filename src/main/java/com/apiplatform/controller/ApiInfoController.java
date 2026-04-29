package com.apiplatform.controller;

import com.apiplatform.common.PageQuery;
import com.apiplatform.common.Result;
import com.apiplatform.entity.ApiInfo;
import com.apiplatform.mapper.ApiInfoMapper;
import com.apiplatform.service.ApiScanService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 接口管理控制器
 * 提供接口的增删改查、扫描、版本管理等功能
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
@Slf4j
@Tag(name = "接口管理", description = "接口增删改查、扫描、版本管理等功能")
@RestController
@RequestMapping("/api")
public class ApiInfoController {

    @Autowired
    private ApiInfoMapper apiInfoMapper;

    @Autowired
    private ApiScanService apiScanService;

    /**
     * 分页查询接口列表
     * 
     * @param pageQuery 分页查询参数
     * @param projectId 项目ID
     * @param groupId   分组ID
     * @return 分页结果
     */
    @Operation(summary = "分页查询接口", description = "分页查询接口列表，支持关键词搜索和项目/分组筛选")
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('api:list:query')")
    public Result<Page<ApiInfo>> list(PageQuery pageQuery,
                                        @RequestParam(required = false) Long projectId,
                                        @RequestParam(required = false) Long groupId) {
        log.info("分页查询接口列表, pageNum: {}, pageSize: {}, projectId: {}, groupId: {}",
                pageQuery.getPageNum(), pageQuery.getPageSize(), projectId, groupId);

        Page<ApiInfo> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<ApiInfo> wrapper = new LambdaQueryWrapper<>();

        // 项目筛选
        if (projectId != null) {
            wrapper.eq(ApiInfo::getProjectId, projectId);
        }

        // 分组筛选
        if (groupId != null) {
            wrapper.eq(ApiInfo::getGroupId, groupId);
        }

        // 关键词搜索
        if (pageQuery.getKeyword() != null && !pageQuery.getKeyword().isEmpty()) {
            wrapper.and(w -> w
                    .like(ApiInfo::getApiName, pageQuery.getKeyword())
                    .or()
                    .like(ApiInfo::getApiPath, pageQuery.getKeyword())
                    .or()
                    .like(ApiInfo::getDescription, pageQuery.getKeyword())
            );
        }

        // 状态筛选
        if (pageQuery.getStatus() != null) {
            wrapper.eq(ApiInfo::getStatus, pageQuery.getStatus());
        }

        // 排序
        wrapper.orderByDesc(ApiInfo::getCreateTime);

        Page<ApiInfo> result = apiInfoMapper.selectPage(page, wrapper);
        return Result.success(result);
    }

    /**
     * 根据ID查询接口详情
     * 
     * @param id 接口ID
     * @return 接口详情
     */
    @Operation(summary = "查询接口详情", description = "根据ID查询接口详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('api:list:query')")
    public Result<ApiInfo> getById(@PathVariable Long id) {
        log.info("查询接口详情, id: {}", id);
        ApiInfo apiInfo = apiInfoMapper.selectById(id);
        
        if (apiInfo == null) {
            return Result.error("接口不存在");
        }
        
        return Result.success(apiInfo);
    }

    /**
     * 新增接口
     * 
     * @param apiInfo 接口信息
     * @return 新增结果
     */
    @Operation(summary = "新增接口", description = "创建新接口")
    @PostMapping
    @PreAuthorize("hasAuthority('api:list:add')")
    public Result<ApiInfo> save(@RequestBody ApiInfo apiInfo) {
        log.info("新增接口: {} {}", apiInfo.getApiMethod(), apiInfo.getApiPath());

        // 检查同项目下是否已有相同路径和方法的接口
        ApiInfo existApi = apiInfoMapper.selectByProjectIdAndPath(
                apiInfo.getProjectId(),
                apiInfo.getApiMethod(),
                apiInfo.getApiPath()
        );

        if (existApi != null) {
            return Result.error("该项目下已存在相同路径和方法的接口");
        }

        // 设置默认值
        if (apiInfo.getStatus() == null) {
            apiInfo.setStatus(1);
        }
        if (apiInfo.getVersion() == null) {
            apiInfo.setVersion("1.0.0");
        }

        int result = apiInfoMapper.insert(apiInfo);
        if (result > 0) {
            log.info("接口新增成功: {}", apiInfo.getId());
            return Result.success(apiInfo);
        } else {
            log.error("接口新增失败");
            return Result.error("新增失败");
        }
    }

    /**
     * 更新接口
     * 
     * @param apiInfo 接口信息
     * @return 更新结果
     */
    @Operation(summary = "更新接口", description = "更新接口信息")
    @PutMapping
    @PreAuthorize("hasAuthority('api:list:edit')")
    public Result<ApiInfo> update(@RequestBody ApiInfo apiInfo) {
        log.info("更新接口, id: {}", apiInfo.getId());

        // 检查接口是否存在
        ApiInfo existApi = apiInfoMapper.selectById(apiInfo.getId());
        if (existApi == null) {
            return Result.error("接口不存在");
        }

        int result = apiInfoMapper.updateById(apiInfo);
        if (result > 0) {
            log.info("接口更新成功: {}", apiInfo.getId());
            return Result.success(apiInfo);
        } else {
            log.error("接口更新失败: {}", apiInfo.getId());
            return Result.error("更新失败");
        }
    }

    /**
     * 删除接口
     * 
     * @param id 接口ID
     * @return 删除结果
     */
    @Operation(summary = "删除接口", description = "根据ID删除接口")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('api:list:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        log.info("删除接口, id: {}", id);

        // 检查接口是否存在
        ApiInfo apiInfo = apiInfoMapper.selectById(id);
        if (apiInfo == null) {
            return Result.error("接口不存在");
        }

        // 逻辑删除
        int result = apiInfoMapper.deleteById(id);
        if (result > 0) {
            log.info("接口删除成功: {}", id);
            return Result.success();
        } else {
            log.error("接口删除失败: {}", id);
            return Result.error("删除失败");
        }
    }

    /**
     * 批量删除接口
     * 
     * @param ids 接口ID列表
     * @return 删除结果
     */
    @Operation(summary = "批量删除接口", description = "批量删除接口")
    @DeleteMapping("/batch")
    @PreAuthorize("hasAuthority('api:list:delete')")
    public Result<Void> deleteBatch(@RequestBody List<Long> ids) {
        log.info("批量删除接口, ids: {}", ids);

        if (ids == null || ids.isEmpty()) {
            return Result.error("请选择要删除的接口");
        }

        // 逻辑删除
        int result = apiInfoMapper.deleteByIds(ids);
        if (result > 0) {
            log.info("批量删除接口成功, 删除数量: {}", result);
            return Result.success();
        } else {
            log.error("批量删除接口失败");
            return Result.error("删除失败");
        }
    }

    /**
     * 扫描接口
     * 
     * @param params 扫描参数
     * @return 扫描结果
     */
    @Operation(summary = "扫描接口", description = "从指定包路径扫描接口")
    @PostMapping("/scan")
    @PreAuthorize("hasAuthority('api:scan:execute')")
    public Result<Map<String, Object>> scan(@RequestBody Map<String, Object> params) {
        log.info("扫描接口, params: {}", params);

        String basePackage = (String) params.get("basePackage");
        Long projectId = params.get("projectId") != null ? 
                Long.valueOf(String.valueOf(params.get("projectId"))) : null;
        boolean overwrite = params.get("overwrite") != null && 
                Boolean.parseBoolean(String.valueOf(params.get("overwrite")));

        if (basePackage == null || basePackage.isEmpty()) {
            return Result.error("请指定要扫描的包路径");
        }

        if (projectId == null) {
            return Result.error("请指定项目ID");
        }

        try {
            // 扫描接口
            List<ApiInfo> apiInfos = apiScanService.scanApiFromPackage(basePackage, projectId);

            // 保存或更新接口
            Map<String, Integer> saveResult = apiScanService.saveOrUpdateApiInfos(apiInfos, projectId, overwrite);

            Map<String, Object> result = new HashMap<>();
            result.put("scannedCount", apiInfos.size());
            result.put("addCount", saveResult.get("addCount"));
            result.put("updateCount", saveResult.get("updateCount"));
            result.put("ignoreCount", saveResult.get("ignoreCount"));
            result.put("apiInfos", apiInfos);

            log.info("接口扫描完成: 扫描{}个, 新增{}, 更新{}, 忽略{}",
                    apiInfos.size(), saveResult.get("addCount"), 
                    saveResult.get("updateCount"), saveResult.get("ignoreCount"));

            return Result.success("扫描完成", result);

        } catch (Exception e) {
            log.error("接口扫描失败: {}", e.getMessage(), e);
            return Result.error("扫描失败: " + e.getMessage());
        }
    }

    /**
     * 从Swagger导入接口
     * 
     * @param params 导入参数
     * @return 导入结果
     */
    @Operation(summary = "从Swagger导入接口", description = "从Swagger文档URL导入接口")
    @PostMapping("/import/swagger")
    @PreAuthorize("hasAuthority('api:scan:execute')")
    public Result<Map<String, Object>> importFromSwagger(@RequestBody Map<String, Object> params) {
        log.info("从Swagger导入接口, params: {}", params);

        String swaggerUrl = (String) params.get("swaggerUrl");
        Long projectId = params.get("projectId") != null ?
                Long.valueOf(String.valueOf(params.get("projectId"))) : null;
        boolean overwrite = params.get("overwrite") != null &&
                Boolean.parseBoolean(String.valueOf(params.get("overwrite")));

        if (swaggerUrl == null || swaggerUrl.isEmpty()) {
            return Result.error("请指定Swagger文档URL");
        }

        if (projectId == null) {
            return Result.error("请指定项目ID");
        }

        try {
            List<ApiInfo> apiInfos = apiScanService.scanFromSwagger(swaggerUrl, projectId);
            Map<String, Integer> saveResult = apiScanService.saveOrUpdateApiInfos(apiInfos, projectId, overwrite);

            Map<String, Object> result = new HashMap<>();
            result.put("importedCount", apiInfos.size());
            result.put("addCount", saveResult.get("addCount"));
            result.put("updateCount", saveResult.get("updateCount"));
            result.put("ignoreCount", saveResult.get("ignoreCount"));

            return Result.success("导入完成", result);

        } catch (Exception e) {
            log.error("从Swagger导入接口失败: {}", e.getMessage(), e);
            return Result.error("导入失败: " + e.getMessage());
        }
    }

    /**
     * 统计项目接口数量
     * 
     * @param projectId 项目ID
     * @return 接口数量
     */
    @Operation(summary = "统计接口数量", description = "统计项目接口数量")
    @GetMapping("/count")
    @PreAuthorize("hasAuthority('api:list:query')")
    public Result<Long> count(@RequestParam(required = false) Long projectId) {
        LambdaQueryWrapper<ApiInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ApiInfo::getIsDeleted, 0);
        
        if (projectId != null) {
            wrapper.eq(ApiInfo::getProjectId, projectId);
        }
        
        Long count = apiInfoMapper.selectCount(wrapper);
        return Result.success(count);
    }

    /**
     * 按状态统计接口数量
     * 
     * @param projectId 项目ID
     * @return 统计结果
     */
    @Operation(summary = "按状态统计接口", description = "按状态统计项目接口数量")
    @GetMapping("/stats")
    @PreAuthorize("hasAuthority('api:list:query')")
    public Result<List<Map<String, Object>>> stats(@RequestParam(required = false) Long projectId) {
        // 简化实现，实际项目中可以使用自定义SQL
        List<Map<String, Object>> stats = new java.util.ArrayList<>();
        
        LambdaQueryWrapper<ApiInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ApiInfo::getIsDeleted, 0);
        if (projectId != null) {
            wrapper.eq(ApiInfo::getProjectId, projectId);
        }
        
        // 统计各状态的数量
        for (int status : new int[]{0, 1, 2, 3}) {
            LambdaQueryWrapper<ApiInfo> statusWrapper = new LambdaQueryWrapper<>();
            statusWrapper.eq(ApiInfo::getIsDeleted, 0)
                        .eq(ApiInfo::getStatus, status);
            if (projectId != null) {
                statusWrapper.eq(ApiInfo::getProjectId, projectId);
            }
            
            Long count = apiInfoMapper.selectCount(statusWrapper);
            if (count > 0) {
                Map<String, Object> item = new HashMap<>();
                item.put("status", status);
                item.put("statusName", getStatusName(status));
                item.put("count", count);
                stats.add(item);
            }
        }
        
        return Result.success(stats);
    }

    /**
     * 获取状态名称
     */
    private String getStatusName(int status) {
        switch (status) {
            case 0: return "禁用";
            case 1: return "正常";
            case 2: return "待开发";
            case 3: return "已废弃";
            default: return "未知";
        }
    }
}
