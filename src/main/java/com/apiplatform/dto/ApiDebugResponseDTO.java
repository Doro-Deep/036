package com.apiplatform.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 接口调试响应DTO
 * 用于封装接口在线调试的响应结果
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
@Data
public class ApiDebugResponseDTO {

    /**
     * 是否成功
     */
    private Boolean success;

    /**
     * HTTP状态码
     */
    private Integer statusCode;

    /**
     * 响应状态文本
     */
    private String statusText;

    /**
     * 响应时间（毫秒）
     */
    private Long responseTime;

    /**
     * 响应体大小（字节）
     */
    private Long responseSize;

    /**
     * 响应头
     */
    private Map<String, List<String>> headers;

    /**
     * 响应体（原始文本）
     */
    private String body;

    /**
     * 响应体类型（JSON/HTML/XML/TEXT等）
     */
    private String contentType;

    /**
     * 格式化后的响应体（如JSON格式化）
     */
    private String formattedBody;

    /**
     * Cookie
     */
    private Map<String, String> cookies;

    /**
     * 重定向信息
     */
    private List<String> redirectUrls;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 请求信息（用于调试）
     */
    private RequestInfo requestInfo;

    /**
     * 内部请求信息类
     */
    @Data
    public static class RequestInfo {
        private String method;
        private String url;
        private Map<String, String> headers;
        private String body;
    }
}
