package com.apiplatform.service;

import com.apiplatform.dto.ApiDebugDTO;
import com.apiplatform.dto.ApiDebugResponseDTO;

import java.util.List;
import java.util.Map;

/**
 * 接口调试服务接口
 * 用于发送HTTP请求并处理响应
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
public interface ApiDebugService {

    /**
     * 发送HTTP请求
     * 
     * @param debugDTO 调试请求参数
     * @return 调试响应结果
     */
    ApiDebugResponseDTO sendRequest(ApiDebugDTO debugDTO);

    /**
     * 发送GET请求
     * 
     * @param url         请求URL
     * @param headers     请求头
     * @param queryParams 查询参数
     * @param timeout     超时时间
     * @return 调试响应结果
     */
    ApiDebugResponseDTO sendGet(String url, Map<String, String> headers, 
                                 Map<String, Object> queryParams, Integer timeout);

    /**
     * 发送POST请求
     * 
     * @param url         请求URL
     * @param headers     请求头
     * @param queryParams 查询参数
     * @param body        请求体
     * @param bodyType    请求体类型
     * @param timeout     超时时间
     * @return 调试响应结果
     */
    ApiDebugResponseDTO sendPost(String url, Map<String, String> headers,
                                  Map<String, Object> queryParams, Object body, 
                                  String bodyType, Integer timeout);

    /**
     * 发送PUT请求
     */
    ApiDebugResponseDTO sendPut(String url, Map<String, String> headers,
                                 Map<String, Object> queryParams, Object body,
                                 String bodyType, Integer timeout);

    /**
     * 发送DELETE请求
     */
    ApiDebugResponseDTO sendDelete(String url, Map<String, String> headers,
                                    Map<String, Object> queryParams, Integer timeout);

    /**
     * 发送PATCH请求
     */
    ApiDebugResponseDTO sendPatch(String url, Map<String, String> headers,
                                   Map<String, Object> queryParams, Object body,
                                   String bodyType, Integer timeout);

    /**
     * 替换URL中的路径参数
     * 
     * @param url        原始URL
     * @param pathParams 路径参数
     * @return 替换后的URL
     */
    String replacePathParams(String url, Map<String, Object> pathParams);

    /**
     * 构建完整URL（包含查询参数）
     * 
     * @param baseUrl     基础URL
     * @param queryParams 查询参数
     * @return 完整URL
     */
    String buildUrl(String baseUrl, Map<String, Object> queryParams);

    /**
     * 对比两个响应
     * 
     * @param response1 第一个响应
     * @param response2 第二个响应
     * @return 对比结果
     */
    Map<String, Object> compareResponses(ApiDebugResponseDTO response1, ApiDebugResponseDTO response2);

    /**
     * 验证响应是否符合预期
     * 
     * @param response       实际响应
     * @param expectedStatus 预期状态码
     * @param expectedBody   预期响应体
     * @param assertRules    断言规则
     * @return 验证结果
     */
    Map<String, Object> validateResponse(ApiDebugResponseDTO response, 
                                          Integer expectedStatus, 
                                          String expectedBody,
                                          String assertRules);
}
