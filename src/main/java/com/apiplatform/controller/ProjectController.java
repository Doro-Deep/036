package com.apiplatform.controller;

import com.apiplatform.common.PageQuery;
import com.apiplatform.common.Result;
import com.apiplatform.entity.Project;
import com.apiplatform.mapper.ProjectMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 项目管理控制器
 * 提供项目的增删改查、统计等功能
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
@Slf4j
@Tag(name = "项目管理", description = "项目增删改查、统计等功能")
@RestController
@RequestMapping("/project")
public class ProjectController {

    @Autowired
    private ProjectMapper projectMapper;

    /**
     * 分页查询项目列表
     * 
     * @param pageQuery 分页查询参数
     * @return 分页结果
     */
    @Operation(summary = "分页查询项目", description = "分页查询项目列表，支持关键词搜索")
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('project:list:query')")
    public Result<Page<Project>> list(PageQuery pageQuery) {
        log.info("分页查询项目列表, pageNum: {}, pageSize: {}", pageQuery.getPageNum(), pageQuery.getPageSize());

        Page<Project> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();

        // 关键词搜索
        if (pageQuery.getKeyword() != null && !pageQuery.getKeyword().isEmpty()) {
            wrapper.and(w -> w
                    .like(Project::getProjectName, pageQuery.getKeyword())
                    .or()
                    .like(Project::getProjectCode, pageQuery.getKeyword())
                    .or()
                    .like(Project::getDescription, pageQuery.getKeyword())
            );
        }

        // 状态筛选
        if (pageQuery.getStatus() != null) {
            wrapper.eq(Project::getStatus, pageQuery.getStatus());
        }

        // 排序
        wrapper.orderByDesc(Project::getCreateTime);

        Page<Project> result = projectMapper.selectPage(page, wrapper);
        return Result.success(result);
    }

    /**
     * 查询所有项目（下拉列表用）
     * 
     * @return 项目列表
     */
    @Operation(summary = "查询所有项目", description = "查询所有项目，用于下拉列表选择")
    @GetMapping("/all")
    @PreAuthorize("hasAuthority('project:list:query')")
    public Result<List<Project>> getAll() {
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Project::getStatus, 1)
               .eq(Project::getIsDeleted, 0)
               .orderByAsc(Project::getSort)
               .orderByDesc(Project::getCreateTime);
        
        List<Project> projects = projectMapper.selectList(wrapper);
        return Result.success(projects);
    }

    /**
     * 根据ID查询项目详情
     * 
     * @param id 项目ID
     * @return 项目详情
     */
    @Operation(summary = "查询项目详情", description = "根据ID查询项目详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('project:list:query')")
    public Result<Project> getById(@PathVariable Long id) {
        log.info("查询项目详情, id: {}", id);
        Project project = projectMapper.selectById(id);
        
        if (project == null) {
            return Result.error("项目不存在");
        }
        
        return Result.success(project);
    }

    /**
     * 新增项目
     * 
     * @param project 项目信息
     * @return 新增结果
     */
    @Operation(summary = "新增项目", description = "创建新项目")
    @PostMapping
    @PreAuthorize("hasAuthority('project:list:add')")
    public Result<Project> save(@RequestBody Project project) {
        log.info("新增项目: {}", project.getProjectName());

        // 检查项目编码是否已存在
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Project::getProjectCode, project.getProjectCode())
               .eq(Project::getIsDeleted, 0);
        
        Project existProject = projectMapper.selectOne(wrapper);
        if (existProject != null) {
            return Result.error("项目编码已存在");
        }

        // 设置默认值
        if (project.getStatus() == null) {
            project.setStatus(1);
        }

        int result = projectMapper.insert(project);
        if (result > 0) {
            log.info("项目新增成功: {}", project.getProjectName());
            return Result.success(project);
        } else {
            log.error("项目新增失败: {}", project.getProjectName());
            return Result.error("新增失败");
        }
    }

    /**
     * 更新项目
     * 
     * @param project 项目信息
     * @return 更新结果
     */
    @Operation(summary = "更新项目", description = "更新项目信息")
    @PutMapping
    @PreAuthorize("hasAuthority('project:list:edit')")
    public Result<Project> update(@RequestBody Project project) {
        log.info("更新项目, id: {}", project.getId());

        // 检查项目是否存在
        Project existProject = projectMapper.selectById(project.getId());
        if (existProject == null) {
            return Result.error("项目不存在");
        }

        // 检查项目编码是否与其他项目重复
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Project::getProjectCode, project.getProjectCode())
               .ne(Project::getId, project.getId())
               .eq(Project::getIsDeleted, 0);
        
        Project duplicateProject = projectMapper.selectOne(wrapper);
        if (duplicateProject != null) {
            return Result.error("项目编码已存在");
        }

        int result = projectMapper.updateById(project);
        if (result > 0) {
            log.info("项目更新成功: {}", project.getId());
            return Result.success(project);
        } else {
            log.error("项目更新失败: {}", project.getId());
            return Result.error("更新失败");
        }
    }

    /**
     * 删除项目
     * 
     * @param id 项目ID
     * @return 删除结果
     */
    @Operation(summary = "删除项目", description = "根据ID删除项目")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('project:list:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        log.info("删除项目, id: {}", id);

        // 检查项目是否存在
        Project project = projectMapper.selectById(id);
        if (project == null) {
            return Result.error("项目不存在");
        }

        // 逻辑删除
        int result = projectMapper.deleteById(id);
        if (result > 0) {
            log.info("项目删除成功: {}", id);
            return Result.success();
        } else {
            log.error("项目删除失败: {}", id);
            return Result.error("删除失败");
        }
    }

    /**
     * 批量删除项目
     * 
     * @param ids 项目ID列表
     * @return 删除结果
     */
    @Operation(summary = "批量删除项目", description = "批量删除项目")
    @DeleteMapping("/batch")
    @PreAuthorize("hasAuthority('project:list:delete')")
    public Result<Void> deleteBatch(@RequestBody List<Long> ids) {
        log.info("批量删除项目, ids: {}", ids);

        if (ids == null || ids.isEmpty()) {
            return Result.error("请选择要删除的项目");
        }

        // 逻辑删除（MyBatis-Plus BaseMapper提供的批量删除方法）
        int result = projectMapper.deleteBatchIds(ids);
        if (result > 0) {
            log.info("批量删除项目成功, 删除数量: {}", result);
            return Result.success();
        } else {
            log.error("批量删除项目失败");
            return Result.error("删除失败");
        }
    }

    /**
     * 统计项目数量
     * 
     * @return 项目数量
     */
    @Operation(summary = "统计项目数量", description = "统计所有项目数量")
    @GetMapping("/count")
    @PreAuthorize("hasAuthority('project:list:query')")
    public Result<Long> count() {
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Project::getIsDeleted, 0);
        Long count = projectMapper.selectCount(wrapper);
        return Result.success(count);
    }
}
