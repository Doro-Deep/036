package com.apiplatform.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 接口调试请求DTO
 * 用于封装接口在线调试的请求参数
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
@Data
public class ApiDebugDTO {

    /**
     * 请求方式: GET, POST, PUT, DELETE, PATCH
     */
    private String method;

    /**
     * 请求URL（完整URL或路径）
     */
    private String url;

    /**
     * 基础URL（当url是相对路径时使用）
     */
    private String baseUrl;

    /**
     * 请求头（键值对）
     */
    private Map<String, String> headers;

    /**
     * 查询参数（URL参数）
     */
    private Map<String, Object> queryParams;

    /**
     * 路径参数（用于替换URL中的占位符）
     */
    private Map<String, Object> pathParams;

    /**
     * 请求体类型: form-data, x-www-form-urlencoded, raw, binary
     */
    private String bodyType;

    /**
     * 请求体内容（当bodyType为raw时使用）
     */
    private String body;

    /**
     * 表单参数（当bodyType为form-data或x-www-form-urlencoded时使用）
     */
    private Map<String, Object> formParams;

    /**
     * 超时时间（毫秒）
     */
    private Integer timeout;

    /**
     * 是否启用代理
     */
    private Boolean useProxy;

    /**
     * 代理主机
     */
    private String proxyHost;

    /**
     * 代理端口
     */
    private Integer proxyPort;

    /**
     * 是否启用SSL验证
     */
    private Boolean sslVerify;

    /**
     * 环境ID（用于获取环境配置）
     */
    private Long environmentId;
}
