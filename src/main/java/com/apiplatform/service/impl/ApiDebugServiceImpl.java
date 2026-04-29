package com.apiplatform.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.Method;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.apiplatform.dto.ApiDebugDTO;
import com.apiplatform.dto.ApiDebugResponseDTO;
import com.apiplatform.service.ApiDebugService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * 接口调试服务实现类
 * 实现HTTP请求发送、响应处理、结果对比等功能
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
@Slf4j
@Service
public class ApiDebugServiceImpl implements ApiDebugService {

    /**
     * 默认超时时间（30秒）
     */
    private static final int DEFAULT_TIMEOUT = 30000;

    @Override
    public ApiDebugResponseDTO sendRequest(ApiDebugDTO debugDTO) {
        log.info("开始发送HTTP请求: {} {}", debugDTO.getMethod(), debugDTO.getUrl());
        
        long startTime = System.currentTimeMillis();
        ApiDebugResponseDTO response = new ApiDebugResponseDTO();
        
        try {
            // 构建完整URL
            String url = debugDTO.getUrl();
            if (StrUtil.isNotBlank(debugDTO.getBaseUrl()) && !url.startsWith("http")) {
                url = debugDTO.getBaseUrl() + url;
            }

            // 替换路径参数
            if (debugDTO.getPathParams() != null && !debugDTO.getPathParams().isEmpty()) {
                url = replacePathParams(url, debugDTO.getPathParams());
            }

            // 构建查询参数
            if (debugDTO.getQueryParams() != null && !debugDTO.getQueryParams().isEmpty()) {
                url = buildUrl(url, debugDTO.getQueryParams());
            }

            // 确定HTTP方法
            Method method = Method.valueOf(debugDTO.getMethod().toUpperCase());
            
            // 创建请求
            HttpRequest request = HttpRequest.of(url)
                    .method(method)
                    .timeout(debugDTO.getTimeout() != null ? debugDTO.getTimeout() : DEFAULT_TIMEOUT);

            // 设置请求头
            if (debugDTO.getHeaders() != null && !debugDTO.getHeaders().isEmpty()) {
                debugDTO.getHeaders().forEach(request::header);
            }

            // 设置请求体
            if (debugDTO.getBodyType() != null) {
                switch (debugDTO.getBodyType()) {
                    case "raw":
                        if (StrUtil.isNotBlank(debugDTO.getBody())) {
                            request.body(debugDTO.getBody());
                        }
                        break;
                    case "form-data":
                        if (debugDTO.getFormParams() != null && !debugDTO.getFormParams().isEmpty()) {
                            request.form(buildFormMap(debugDTO.getFormParams()));
                        }
                        break;
                    case "x-www-form-urlencoded":
                        if (debugDTO.getFormParams() != null && !debugDTO.getFormParams().isEmpty()) {
                            request.form(buildFormMap(debugDTO.getFormParams()));
                        }
                        break;
                }
            }

            // 记录请求信息
            ApiDebugResponseDTO.RequestInfo requestInfo = new ApiDebugResponseDTO.RequestInfo();
            requestInfo.setMethod(method.name());
            requestInfo.setUrl(url);
            requestInfo.setHeaders(debugDTO.getHeaders());
            requestInfo.setBody(debugDTO.getBody());
            response.setRequestInfo(requestInfo);

            // 执行请求
            log.debug("执行HTTP请求: {} {}", method, url);
            HttpResponse httpResponse = request.execute();
            
            // 处理响应
            response.setSuccess(true);
            response.setStatusCode(httpResponse.getStatus());
            response.setStatusText(httpResponse.getStatus() + " " + httpResponse.getStatus());
            response.setResponseTime(System.currentTimeMillis() - startTime);
            response.setHeaders(httpResponse.headers());
            response.setBody(httpResponse.body());
            response.setResponseSize((long) httpResponse.bodyBytes().length);

            // 解析Content-Type
            String contentType = httpResponse.header("Content-Type");
            if (contentType != null) {
                response.setContentType(contentType);
            }

            // 格式化响应体
            response.setFormattedBody(formatResponseBody(response.getBody(), response.getContentType()));

            log.info("HTTP请求完成: {} {} - 状态码: {}, 耗时: {}ms", 
                    method, url, response.getStatusCode(), response.getResponseTime());

        } catch (Exception e) {
            log.error("HTTP请求失败: {}", e.getMessage(), e);
            response.setSuccess(false);
            response.setErrorMessage(e.getMessage());
            response.setResponseTime(System.currentTimeMillis() - startTime);
        }

        return response;
    }

    /**
     * 构建表单参数Map
     */
    private Map<String, Object> buildFormMap(Map<String, Object> formParams) {
        Map<String, Object> formMap = new HashMap<>();
        for (Map.Entry<String, Object> entry : formParams.entrySet()) {
            Object value = entry.getValue();
            if (value instanceof List) {
                // 处理多值参数
                List<?> values = (List<?>) value;
                for (int i = 0; i < values.size(); i++) {
                    formMap.put(entry.getKey(), values.get(i));
                }
            } else {
                formMap.put(entry.getKey(), value);
            }
        }
        return formMap;
    }

    /**
     * 格式化响应体
     */
    private String formatResponseBody(String body, String contentType) {
        if (StrUtil.isBlank(body)) {
            return body;
        }

        try {
            // JSON格式化
            if (contentType != null && contentType.contains("application/json")) {
                Object json = JSON.parse(body);
                return JSON.toJSONString(json, true);
            }
        } catch (Exception e) {
            log.debug("JSON格式化失败: {}", e.getMessage());
        }

        return body;
    }

    @Override
    public ApiDebugResponseDTO sendGet(String url, Map<String, String> headers, 
                                         Map<String, Object> queryParams, Integer timeout) {
        ApiDebugDTO dto = new ApiDebugDTO();
        dto.setMethod("GET");
        dto.setUrl(url);
        dto.setHeaders(headers);
        dto.setQueryParams(queryParams);
        dto.setTimeout(timeout);
        return sendRequest(dto);
    }

    @Override
    public ApiDebugResponseDTO sendPost(String url, Map<String, String> headers,
                                          Map<String, Object> queryParams, Object body,
                                          String bodyType, Integer timeout) {
        ApiDebugDTO dto = new ApiDebugDTO();
        dto.setMethod("POST");
        dto.setUrl(url);
        dto.setHeaders(headers);
        dto.setQueryParams(queryParams);
        dto.setBodyType(bodyType != null ? bodyType : "raw");
        if (body != null) {
            if (body instanceof String) {
                dto.setBody((String) body);
            } else {
                dto.setBody(JSON.toJSONString(body));
            }
        }
        dto.setTimeout(timeout);
        return sendRequest(dto);
    }

    @Override
    public ApiDebugResponseDTO sendPut(String url, Map<String, String> headers,
                                         Map<String, Object> queryParams, Object body,
                                         String bodyType, Integer timeout) {
        ApiDebugDTO dto = new ApiDebugDTO();
        dto.setMethod("PUT");
        dto.setUrl(url);
        dto.setHeaders(headers);
        dto.setQueryParams(queryParams);
        dto.setBodyType(bodyType != null ? bodyType : "raw");
        if (body != null) {
            if (body instanceof String) {
                dto.setBody((String) body);
            } else {
                dto.setBody(JSON.toJSONString(body));
            }
        }
        dto.setTimeout(timeout);
        return sendRequest(dto);
    }

    @Override
    public ApiDebugResponseDTO sendDelete(String url, Map<String, String> headers,
                                            Map<String, Object> queryParams, Integer timeout) {
        ApiDebugDTO dto = new ApiDebugDTO();
        dto.setMethod("DELETE");
        dto.setUrl(url);
        dto.setHeaders(headers);
        dto.setQueryParams(queryParams);
        dto.setTimeout(timeout);
        return sendRequest(dto);
    }

    @Override
    public ApiDebugResponseDTO sendPatch(String url, Map<String, String> headers,
                                           Map<String, Object> queryParams, Object body,
                                           String bodyType, Integer timeout) {
        ApiDebugDTO dto = new ApiDebugDTO();
        dto.setMethod("PATCH");
        dto.setUrl(url);
        dto.setHeaders(headers);
        dto.setQueryParams(queryParams);
        dto.setBodyType(bodyType != null ? bodyType : "raw");
        if (body != null) {
            if (body instanceof String) {
                dto.setBody((String) body);
            } else {
                dto.setBody(JSON.toJSONString(body));
            }
        }
        dto.setTimeout(timeout);
        return sendRequest(dto);
    }

    @Override
    public String replacePathParams(String url, Map<String, Object> pathParams) {
        if (pathParams == null || pathParams.isEmpty()) {
            return url;
        }

        String result = url;
        for (Map.Entry<String, Object> entry : pathParams.entrySet()) {
            String placeholder = "{" + entry.getKey() + "}";
            String value = String.valueOf(entry.getValue());
            try {
                value = URLEncoder.encode(value, StandardCharsets.UTF_8.name());
            } catch (UnsupportedEncodingException e) {
                // 忽略编码异常
            }
            result = result.replace(placeholder, value);
        }
        return result;
    }

    @Override
    public String buildUrl(String baseUrl, Map<String, Object> queryParams) {
        if (queryParams == null || queryParams.isEmpty()) {
            return baseUrl;
        }

        StringBuilder sb = new StringBuilder(baseUrl);
        boolean hasQuestionMark = baseUrl.contains("?");

        for (Map.Entry<String, Object> entry : queryParams.entrySet()) {
            Object value = entry.getValue();
            if (value == null) {
                continue;
            }

            if (value instanceof List) {
                // 处理多值参数
                List<?> values = (List<?>) value;
                for (Object v : values) {
                    appendParam(sb, hasQuestionMark, entry.getKey(), v);
                    hasQuestionMark = true;
                }
            } else {
                appendParam(sb, hasQuestionMark, entry.getKey(), value);
                hasQuestionMark = true;
            }
        }

        return sb.toString();
    }

    /**
     * 追加参数
     */
    private void appendParam(StringBuilder sb, boolean hasQuestionMark, String key, Object value) {
        if (hasQuestionMark) {
            sb.append("&");
        } else {
            sb.append("?");
        }
        try {
            sb.append(URLEncoder.encode(key, StandardCharsets.UTF_8.name()))
              .append("=")
              .append(URLEncoder.encode(String.valueOf(value), StandardCharsets.UTF_8.name()));
        } catch (UnsupportedEncodingException e) {
            // 忽略编码异常
        }
    }

    @Override
    public Map<String, Object> compareResponses(ApiDebugResponseDTO response1, ApiDebugResponseDTO response2) {
        Map<String, Object> result = new HashMap<>();
        List<String> differences = new ArrayList<>();

        // 比较状态码
        if (!Objects.equals(response1.getStatusCode(), response2.getStatusCode())) {
            differences.add(String.format("状态码不同: %d vs %d", 
                    response1.getStatusCode(), response2.getStatusCode()));
        }

        // 比较响应时间
        if (response1.getResponseTime() != null && response2.getResponseTime() != null) {
            long timeDiff = Math.abs(response1.getResponseTime() - response2.getResponseTime());
            result.put("timeDifference", timeDiff);
        }

        // 比较响应体（JSON深度比较）
        String body1 = response1.getBody();
        String body2 = response2.getBody();
        
        if (body1 != null && body2 != null) {
            try {
                Object json1 = JSON.parse(body1);
                Object json2 = JSON.parse(body2);
                
                if (!json1.equals(json2)) {
                    differences.add("响应体内容不同");
                    result.put("bodyDifferent", true);
                    result.put("body1Summary", summarizeJson(json1));
                    result.put("body2Summary", summarizeJson(json2));
                }
            } catch (Exception e) {
                // 非JSON格式，直接比较字符串
                if (!Objects.equals(body1, body2)) {
                    differences.add("响应体内容不同");
                    result.put("bodyDifferent", true);
                }
            }
        } else if (!Objects.equals(body1, body2)) {
            differences.add("响应体一个为空，一个不为空");
            result.put("bodyDifferent", true);
        }

        result.put("identical", differences.isEmpty());
        result.put("differences", differences);
        result.put("totalDifferences", differences.size());

        return result;
    }

    /**
     * 简化JSON摘要
     */
    private String summarizeJson(Object json) {
        if (json instanceof JSONObject) {
            JSONObject obj = (JSONObject) json;
            return "Object with keys: " + obj.keySet();
        } else if (json instanceof com.alibaba.fastjson2.JSONArray) {
            com.alibaba.fastjson2.JSONArray arr = (com.alibaba.fastjson2.JSONArray) json;
            return "Array with " + arr.size() + " items";
        } else {
            return String.valueOf(json);
        }
    }

    @Override
    public Map<String, Object> validateResponse(ApiDebugResponseDTO response, 
                                                  Integer expectedStatus, 
                                                  String expectedBody,
                                                  String assertRules) {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> assertions = new ArrayList<>();
        int passedCount = 0;
        int failedCount = 0;

        // 验证状态码
        if (expectedStatus != null) {
            Map<String, Object> assertion = new HashMap<>();
            assertion.put("name", "状态码验证");
            assertion.put("expected", expectedStatus);
            assertion.put("actual", response.getStatusCode());
            
            boolean passed = Objects.equals(expectedStatus, response.getStatusCode());
            assertion.put("passed", passed);
            
            if (passed) {
                passedCount++;
            } else {
                failedCount++;
                assertion.put("message", String.format("期望状态码 %d，实际 %d", 
                        expectedStatus, response.getStatusCode()));
            }
            assertions.add(assertion);
        }

        // 验证响应体
        if (expectedBody != null && !expectedBody.isEmpty()) {
            Map<String, Object> assertion = new HashMap<>();
            assertion.put("name", "响应体验证");
            assertion.put("expected", expectedBody);
            assertion.put("actual", response.getBody());
            
            try {
                // 尝试JSON比较
                Object expectedJson = JSON.parse(expectedBody);
                Object actualJson = JSON.parse(response.getBody());
                boolean passed = expectedJson.equals(actualJson);
                assertion.put("passed", passed);
                
                if (passed) {
                    passedCount++;
                } else {
                    failedCount++;
                    assertion.put("message", "响应体与期望不符");
                }
            } catch (Exception e) {
                // 字符串比较
                boolean passed = Objects.equals(expectedBody, response.getBody());
                assertion.put("passed", passed);
                
                if (passed) {
                    passedCount++;
                } else {
                    failedCount++;
                    assertion.put("message", "响应体与期望不符");
                }
            }
            assertions.add(assertion);
        }

        // 应用断言规则
        if (assertRules != null && !assertRules.isEmpty()) {
            try {
                JSONArray rules = JSON.parseArray(assertRules);
                for (int i = 0; i < rules.size(); i++) {
                    JSONObject rule = rules.getJSONObject(i);
                    Map<String, Object> assertion = applyAssertionRule(rule, response.getBody());
                    assertions.add(assertion);
                    
                    if (Boolean.TRUE.equals(assertion.get("passed"))) {
                        passedCount++;
                    } else {
                        failedCount++;
                    }
                }
            } catch (Exception e) {
                log.error("解析断言规则失败: {}", e.getMessage());
            }
        }

        result.put("passed", failedCount == 0);
        result.put("passedCount", passedCount);
        result.put("failedCount", failedCount);
        result.put("totalCount", passedCount + failedCount);
        result.put("assertions", assertions);

        return result;
    }

    /**
     * 应用断言规则
     */
    private Map<String, Object> applyAssertionRule(JSONObject rule, String responseBody) {
        Map<String, Object> result = new HashMap<>();
        String path = rule.getString("path");
        String operator = rule.getString("operator");
        Object expectedValue = rule.get("expectedValue");

        result.put("name", rule.getString("name") != null ? rule.getString("name()") : "自定义断言");
        result.put("path", path);
        result.put("operator", operator);
        result.put("expectedValue", expectedValue);

        try {
            // 解析响应体为JSON
            Object json = JSON.parse(responseBody);
            
            // 使用JSONPath获取值（简化实现）
            Object actualValue = getValueByPath(json, path);
            result.put("actualValue", actualValue);

            // 应用比较操作
            boolean passed = compareValues(actualValue, expectedValue, operator);
            result.put("passed", passed);

            if (!passed) {
                result.put("message", String.format("断言失败: %s %s %s (实际: %s)", 
                        path, operator, expectedValue, actualValue));
            }

        } catch (Exception e) {
            result.put("passed", false);
            result.put("message", "断言执行异常: " + e.getMessage());
        }

        return result;
    }

    /**
     * 根据路径获取JSON值（简化实现）
     */
    private Object getValueByPath(Object json, String path) {
        if (path == null || path.isEmpty()) {
            return json;
        }

        String[] parts = path.split("\\.");
        Object current = json;

        for (String part : parts) {
            if (current instanceof JSONObject) {
                current = ((JSONObject) current).get(part);
            } else if (current instanceof com.alibaba.fastjson2.JSONArray) {
                // 处理数组索引，如 items[0]
                if (part.matches(".*\\[\\d+\\]")) {
                    int start = part.indexOf('[');
                    int end = part.indexOf(']');
                    String key = part.substring(0, start);
                    int index = Integer.parseInt(part.substring(start + 1, end));
                    
                    Object arr = ((JSONObject) current).get(key);
                    if (arr instanceof com.alibaba.fastjson2.JSONArray) {
                        current = ((com.alibaba.fastjson2.JSONArray) arr).get(index);
                    } else {
                        return null;
                    }
                } else {
                    return null;
                }
            } else {
                return null;
            }
        }

        return current;
    }

    /**
     * 比较值
     */
    private boolean compareValues(Object actual, Object expected, String operator) {
        if ("equals".equals(operator) || "==".equals(operator)) {
            return Objects.equals(actual, expected);
        } else if ("notEquals".equals(operator) || "!=".equals(operator)) {
            return !Objects.equals(actual, expected);
        } else if ("contains".equals(operator)) {
            return actual != null && String.valueOf(actual).contains(String.valueOf(expected));
        } else if ("greaterThan".equals(operator) || ">".equals(operator)) {
            if (actual instanceof Number && expected instanceof Number) {
                return ((Number) actual).doubleValue() > ((Number) expected).doubleValue();
            }
        } else if ("lessThan".equals(operator) || "<".equals(operator)) {
            if (actual instanceof Number && expected instanceof Number) {
                return ((Number) actual).doubleValue() < ((Number) expected).doubleValue();
            }
        } else if ("notNull".equals(operator)) {
            return actual != null;
        } else if ("isNull".equals(operator)) {
            return actual == null;
        } else if ("startsWith".equals(operator)) {
            return actual != null && String.valueOf(actual).startsWith(String.valueOf(expected));
        } else if ("endsWith".equals(operator)) {
            return actual != null && String.valueOf(actual).endsWith(String.valueOf(expected));
        }

        return false;
    }
}
