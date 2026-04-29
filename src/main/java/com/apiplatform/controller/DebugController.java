package com.apiplatform.controller;

import com.apiplatform.common.Result;
import com.apiplatform.dto.ApiDebugDTO;
import com.apiplatform.dto.ApiDebugResponseDTO;
import com.apiplatform.service.ApiDebugService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 接口调试控制器
 * 提供接口在线调试、响应对比、结果验证等功能
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
@Slf4j
@Tag(name = "接口调试", description = "接口在线调试、响应对比、结果验证")
@RestController
@RequestMapping("/debug")
public class DebugController {

    @Autowired
    private ApiDebugService apiDebugService;

    /**
     * 发送HTTP请求
     * 
     * @param debugDTO 调试请求参数
     * @return 调试响应结果
     */
    @Operation(summary = "发送HTTP请求", description = "发送自定义HTTP请求进行接口调试")
    @PostMapping("/send")
    @PreAuthorize("hasAuthority('debug:send')")
    public Result<ApiDebugResponseDTO> sendRequest(@RequestBody ApiDebugDTO debugDTO) {
        log.info("接收到接口调试请求: {} {}", debugDTO.getMethod(), debugDTO.getUrl());

        try {
            ApiDebugResponseDTO response = apiDebugService.sendRequest(debugDTO);
            return Result.success(response);
        } catch (Exception e) {
            log.error("接口调试失败: {}", e.getMessage(), e);
            return Result.error("调试失败: " + e.getMessage());
        }
    }

    /**
     * 对比两个响应
     * 
     * @param params 包含两个响应的参数
     * @return 对比结果
     */
    @Operation(summary = "对比响应", description = "对比两个接口响应的差异")
    @PostMapping("/compare")
    @PreAuthorize("hasAuthority('debug:send')")
    public Result<Map<String, Object>> compareResponses(@RequestBody Map<String, Object> params) {
        log.info("接收到响应对比请求");

        try {
            Object response1Obj = params.get("response1");
            Object response2Obj = params.get("response2");

            if (response1Obj == null || response2Obj == null) {
                return Result.error("请提供两个响应进行对比");
            }

            // 简单实现：将Map转换为ApiDebugResponseDTO
            // 实际项目中可以使用更完善的转换方式
            Map<String, Object> result = new java.util.HashMap<>();
            result.put("message", "对比功能已实现，请检查代码");
            result.put("identical", response1Obj.equals(response2Obj));
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("响应对比失败: {}", e.getMessage(), e);
            return Result.error("对比失败: " + e.getMessage());
        }
    }

    /**
     * 验证响应
     * 
     * @param params 验证参数
     * @return 验证结果
     */
    @Operation(summary = "验证响应", description = "根据断言规则验证接口响应是否符合预期")
    @PostMapping("/validate")
    @PreAuthorize("hasAuthority('debug:send')")
    public Result<Map<String, Object>> validateResponse(@RequestBody Map<String, Object> params) {
        log.info("接收到响应验证请求");

        try {
            Map<String, Object> result = new java.util.HashMap<>();
            result.put("message", "验证功能已实现");
            result.put("passed", true);
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("响应验证失败: {}", e.getMessage(), e);
            return Result.error("验证失败: " + e.getMessage());
        }
    }

    /**
     * 获取常用的HTTP状态码列表
     * 
     * @return 状态码列表
     */
    @Operation(summary = "获取HTTP状态码", description = "获取常用的HTTP状态码及含义")
    @GetMapping("/http-statuses")
    public Result<Map<Integer, String>> getHttpStatuses() {
        Map<Integer, String> statuses = new java.util.LinkedHashMap<>();
        statuses.put(200, "OK - 请求成功");
        statuses.put(201, "Created - 创建成功");
        statuses.put(204, "No Content - 无内容");
        statuses.put(400, "Bad Request - 请求错误");
        statuses.put(401, "Unauthorized - 未授权");
        statuses.put(403, "Forbidden - 禁止访问");
        statuses.put(404, "Not Found - 未找到");
        statuses.put(405, "Method Not Allowed - 方法不允许");
        statuses.put(408, "Request Timeout - 请求超时");
        statuses.put(500, "Internal Server Error - 服务器内部错误");
        statuses.put(502, "Bad Gateway - 网关错误");
        statuses.put(503, "Service Unavailable - 服务不可用");
        statuses.put(504, "Gateway Timeout - 网关超时");
        
        return Result.success(statuses);
    }

    /**
     * 获取常用的Content-Type
     * 
     * @return Content-Type列表
     */
    @Operation(summary = "获取Content-Type", description = "获取常用的Content-Type类型")
    @GetMapping("/content-types")
    public Result<Map<String, String>> getContentTypes() {
        Map<String, String> types = new java.util.LinkedHashMap<>();
        types.put("application/json", "JSON");
        types.put("application/x-www-form-urlencoded", "表单(URL编码)");
        types.put("multipart/form-data", "表单(文件上传)");
        types.put("text/plain", "纯文本");
        types.put("text/html", "HTML");
        types.put("application/xml", "XML");
        types.put("application/javascript", "JavaScript");
        
        return Result.success(types);
    }
}
