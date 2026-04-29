package com.apiplatform.service;

import com.apiplatform.entity.ApiInfo;

import java.util.List;
import java.util.Map;

/**
 * 接口扫描服务接口
 * 用于扫描Java代码中的接口并自动生成文档
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
public interface ApiScanService {

    /**
     * 扫描指定包路径下的所有接口
     * 
     * @param basePackage 基础包路径，如 "com.example.controller"
     * @param projectId   项目ID
     * @return 扫描到的接口信息列表
     */
    List<ApiInfo> scanApiFromPackage(String basePackage, Long projectId);

    /**
     * 从Spring ApplicationContext中扫描所有Controller的接口
     * 
     * @param projectId 项目ID
     * @return 扫描到的接口信息列表
     */
    List<ApiInfo> scanApiFromSpringContext(Long projectId);

    /**
     * 解析类中的方法为接口信息
     * 
     * @param clazz         类对象
     * @param projectId     项目ID
     * @param groupId       分组ID
     * @return 接口信息列表
     */
    List<ApiInfo> parseClassToApiInfo(Class<?> clazz, Long projectId, Long groupId);

    /**
     * 保存或更新扫描到的接口信息
     * 
     * @param apiInfos   接口信息列表
     * @param projectId  项目ID
     * @param overwrite  是否覆盖已有接口
     * @return 保存结果（新增、更新、忽略的数量）
     */
    Map<String, Integer> saveOrUpdateApiInfos(List<ApiInfo> apiInfos, Long projectId, boolean overwrite);

    /**
     * 从Swagger/OpenAPI文档中扫描接口
     * 
     * @param swaggerUrl Swagger文档URL，如 "http://localhost:8080/v3/api-docs"
     * @param projectId  项目ID
     * @return 扫描到的接口信息列表
     */
    List<ApiInfo> scanFromSwagger(String swaggerUrl, Long projectId);

    /**
     * 从Postman导出的JSON文件中导入接口
     * 
     * @param postmanJson Postman导出的JSON内容
     * @param projectId   项目ID
     * @return 导入的接口信息列表
     */
    List<ApiInfo> importFromPostman(String postmanJson, Long projectId);
}
