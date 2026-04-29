package com.apiplatform.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.apiplatform.entity.ApiInfo;
import com.apiplatform.mapper.ApiInfoMapper;
import com.apiplatform.service.ApiScanService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.reflections.Reflections;
import org.reflections.scanners.Scanners;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.*;

/**
 * 接口扫描服务实现类
 * 实现接口自动扫描和文档生成功能
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
@Slf4j
@Service
public class ApiScanServiceImpl implements ApiScanService {

    @Autowired
    private ApiInfoMapper apiInfoMapper;

    /**
     * HTTP请求方法映射
     */
    private static final Map<Class<?>, String> METHOD_ANNOTATIONS = new HashMap<>();

    static {
        METHOD_ANNOTATIONS.put(GetMapping.class, "GET");
        METHOD_ANNOTATIONS.put(PostMapping.class, "POST");
        METHOD_ANNOTATIONS.put(PutMapping.class, "PUT");
        METHOD_ANNOTATIONS.put(DeleteMapping.class, "DELETE");
        METHOD_ANNOTATIONS.put(PatchMapping.class, "PATCH");
        METHOD_ANNOTATIONS.put(RequestMapping.class, "GET");
    }

    @Override
    public List<ApiInfo> scanApiFromPackage(String basePackage, Long projectId) {
        log.info("开始扫描包路径: {} 下的接口", basePackage);
        List<ApiInfo> apiInfoList = new ArrayList<>();

        try {
            // 使用Reflections扫描指定包下的所有类
            Reflections reflections = new Reflections(basePackage, Scanners.TypesAnnotated);
            
            // 获取所有带有@RestController或@Controller注解的类
            Set<Class<?>> controllerClasses = new HashSet<>();
            controllerClasses.addAll(reflections.getTypesAnnotatedWith(RestController.class));
            controllerClasses.addAll(reflections.getTypesAnnotatedWith(Controller.class));

            log.info("扫描到 {} 个Controller类", controllerClasses.size());

            // 解析每个Controller类中的接口
            for (Class<?> clazz : controllerClasses) {
                List<ApiInfo> apiInfos = parseClassToApiInfo(clazz, projectId, null);
                apiInfoList.addAll(apiInfos);
            }

            log.info("包路径扫描完成，共扫描到 {} 个接口", apiInfoList.size());
            return apiInfoList;

        } catch (Exception e) {
            log.error("扫描包路径失败: {}", e.getMessage(), e);
            throw new RuntimeException("扫描包路径失败: " + e.getMessage());
        }
    }

    @Override
    public List<ApiInfo> scanApiFromSpringContext(Long projectId) {
        log.info("从Spring上下文扫描接口");
        // 这里可以通过ApplicationContext获取所有Controller Bean
        // 简单实现：返回空列表，实际项目中可以通过ApplicationContext获取
        return new ArrayList<>();
    }

    @Override
    public List<ApiInfo> parseClassToApiInfo(Class<?> clazz, Long projectId, Long groupId) {
        List<ApiInfo> apiInfoList = new ArrayList<>();
        
        // 获取类级别的路径前缀
        String classPath = "";
        if (clazz.isAnnotationPresent(RequestMapping.class)) {
            RequestMapping classMapping = clazz.getAnnotation(RequestMapping.class);
            String[] paths = classMapping.value();
            if (paths.length > 0) {
                classPath = paths[0];
            }
        }

        // 获取所有方法
        Method[] methods = clazz.getDeclaredMethods();

        for (Method method : methods) {
            ApiInfo apiInfo = parseMethodToApiInfo(method, classPath, projectId, groupId);
            if (apiInfo != null) {
                apiInfoList.add(apiInfo);
            }
        }

        return apiInfoList;
    }

    /**
     * 解析方法为接口信息
     */
    private ApiInfo parseMethodToApiInfo(Method method, String classPath, Long projectId, Long groupId) {
        String httpMethod = null;
        String path = "";

        // 检查方法上的HTTP映射注解
        for (Map.Entry<Class<?>, String> entry : METHOD_ANNOTATIONS.entrySet()) {
            Class<?> annotationClass = entry.getKey();
            if (method.isAnnotationPresent((Class<? extends java.lang.annotation.Annotation>) annotationClass)) {
                // 获取注解
                if (annotationClass == GetMapping.class) {
                    GetMapping mapping = method.getAnnotation(GetMapping.class);
                    httpMethod = "GET";
                    path = mapping.value().length > 0 ? mapping.value()[0] : "";
                } else if (annotationClass == PostMapping.class) {
                    PostMapping mapping = method.getAnnotation(PostMapping.class);
                    httpMethod = "POST";
                    path = mapping.value().length > 0 ? mapping.value()[0] : "";
                } else if (annotationClass == PutMapping.class) {
                    PutMapping mapping = method.getAnnotation(PutMapping.class);
                    httpMethod = "PUT";
                    path = mapping.value().length > 0 ? mapping.value()[0] : "";
                } else if (annotationClass == DeleteMapping.class) {
                    DeleteMapping mapping = method.getAnnotation(DeleteMapping.class);
                    httpMethod = "DELETE";
                    path = mapping.value().length > 0 ? mapping.value()[0] : "";
                } else if (annotationClass == PatchMapping.class) {
                    PatchMapping mapping = method.getAnnotation(PatchMapping.class);
                    httpMethod = "PATCH";
                    path = mapping.value().length > 0 ? mapping.value()[0] : "";
                } else if (annotationClass == RequestMapping.class) {
                    RequestMapping mapping = method.getAnnotation(RequestMapping.class);
                    httpMethod = mapping.method().length > 0 ? mapping.method()[0].name() : "GET";
                    path = mapping.value().length > 0 ? mapping.value()[0] : "";
                }
                break;
            }
        }

        // 如果没有找到HTTP映射注解，跳过该方法
        if (httpMethod == null) {
            return null;
        }

        // 构建完整路径
        String fullPath = classPath + path;
        if (!fullPath.startsWith("/")) {
            fullPath = "/" + fullPath;
        }

        // 创建接口信息
        ApiInfo apiInfo = new ApiInfo();
        apiInfo.setProjectId(projectId);
        apiInfo.setGroupId(groupId);
        apiInfo.setApiName(method.getName());
        apiInfo.setApiMethod(httpMethod);
        apiInfo.setApiPath(fullPath);
        apiInfo.setDescription("自动扫描生成");
        apiInfo.setStatus(1);
        apiInfo.setVersion("1.0.0");

        // 解析请求参数
        List<Map<String, Object>> params = new ArrayList<>();
        Parameter[] parameters = method.getParameters();
        for (Parameter parameter : parameters) {
            Map<String, Object> param = new HashMap<>();
            param.put("name", parameter.getName());
            param.put("type", parameter.getType().getSimpleName());
            param.put("required", true);
            
            // 检查参数注解
            if (parameter.isAnnotationPresent(RequestParam.class)) {
                RequestParam requestParam = parameter.getAnnotation(RequestParam.class);
                param.put("name", requestParam.value().isEmpty() ? parameter.getName() : requestParam.value());
                param.put("required", requestParam.required());
                param.put("source", "query");
            } else if (parameter.isAnnotationPresent(PathVariable.class)) {
                PathVariable pathVariable = parameter.getAnnotation(PathVariable.class);
                param.put("name", pathVariable.value().isEmpty() ? parameter.getName() : pathVariable.value());
                param.put("source", "path");
            } else if (parameter.isAnnotationPresent(RequestBody.class)) {
                param.put("source", "body");
            } else if (parameter.isAnnotationPresent(RequestHeader.class)) {
                RequestHeader requestHeader = parameter.getAnnotation(RequestHeader.class);
                param.put("name", requestHeader.value().isEmpty() ? parameter.getName() : requestHeader.value());
                param.put("source", "header");
                param.put("required", requestHeader.required());
            }
            
            params.add(param);
        }
        apiInfo.setRequestParams(JSON.toJSONString(params));

        // 解析返回类型
        Class<?> returnType = method.getReturnType();
        Map<String, Object> responseSchema = new HashMap<>();
        responseSchema.put("type", returnType.getSimpleName());
        apiInfo.setResponseSchema(JSON.toJSONString(responseSchema));

        return apiInfo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Integer> saveOrUpdateApiInfos(List<ApiInfo> apiInfos, Long projectId, boolean overwrite) {
        log.info("开始保存接口信息，数量: {}, 项目ID: {}, 是否覆盖: {}", 
                apiInfos.size(), projectId, overwrite);
        
        Map<String, Integer> result = new HashMap<>();
        int addCount = 0;
        int updateCount = 0;
        int ignoreCount = 0;

        for (ApiInfo apiInfo : apiInfos) {
            // 检查是否已存在
            ApiInfo existApi = apiInfoMapper.selectByProjectIdAndPath(
                    apiInfo.getProjectId(),
                    apiInfo.getApiMethod(),
                    apiInfo.getApiPath()
            );

            if (existApi == null) {
                // 新增
                apiInfoMapper.insert(apiInfo);
                addCount++;
                log.debug("新增接口: {} {}", apiInfo.getApiMethod(), apiInfo.getApiPath());
            } else {
                if (overwrite) {
                    // 更新
                    apiInfo.setId(existApi.getId());
                    apiInfoMapper.updateById(apiInfo);
                    updateCount++;
                    log.debug("更新接口: {} {}", apiInfo.getApiMethod(), apiInfo.getApiPath());
                } else {
                    // 忽略
                    ignoreCount++;
                    log.debug("忽略已有接口: {} {}", apiInfo.getApiMethod(), apiInfo.getApiPath());
                }
            }
        }

        result.put("addCount", addCount);
        result.put("updateCount", updateCount);
        result.put("ignoreCount", ignoreCount);
        result.put("total", apiInfos.size());

        log.info("接口保存完成: 新增{}, 更新{}, 忽略{}", addCount, updateCount, ignoreCount);
        return result;
    }

    @Override
    public List<ApiInfo> scanFromSwagger(String swaggerUrl, Long projectId) {
        log.info("从Swagger文档扫描接口: {}", swaggerUrl);
        List<ApiInfo> apiInfoList = new ArrayList<>();

        try {
            // 简单实现：模拟从Swagger获取数据
            // 实际项目中可以使用RestTemplate获取swaggerUrl的内容并解析
            
            log.info("Swagger扫描完成，共扫描到 {} 个接口", apiInfoList.size());
            return apiInfoList;

        } catch (Exception e) {
            log.error("从Swagger扫描失败: {}", e.getMessage(), e);
            throw new RuntimeException("从Swagger扫描失败: " + e.getMessage());
        }
    }

    @Override
    public List<ApiInfo> importFromPostman(String postmanJson, Long projectId) {
        log.info("从Postman JSON导入接口");
        List<ApiInfo> apiInfoList = new ArrayList<>();

        try {
            JSONObject postmanObj = JSON.parseObject(postmanJson);
            JSONArray items = postmanObj.getJSONArray("item");

            if (items != null) {
                for (int i = 0; i < items.size(); i++) {
                    JSONObject item = items.getJSONObject(i);
                    ApiInfo apiInfo = parsePostmanItem(item, projectId);
                    if (apiInfo != null) {
                        apiInfoList.add(apiInfo);
                    }
                }
            }

            log.info("Postman导入完成，共导入 {} 个接口", apiInfoList.size());
            return apiInfoList;

        } catch (Exception e) {
            log.error("从Postman导入失败: {}", e.getMessage(), e);
            throw new RuntimeException("从Postman导入失败: " + e.getMessage());
        }
    }

    /**
     * 解析Postman的item为接口信息
     */
    private ApiInfo parsePostmanItem(JSONObject item, Long projectId) {
        JSONObject request = item.getJSONObject("request");
        if (request == null) {
            return null;
        }

        ApiInfo apiInfo = new ApiInfo();
        apiInfo.setProjectId(projectId);
        apiInfo.setApiName(item.getString("name"));
        apiInfo.setApiMethod(request.getString("method"));
        apiInfo.setStatus(1);
        apiInfo.setVersion("1.0.0");

        // 解析URL
        JSONObject url = request.getJSONObject("url");
        if (url != null) {
            JSONArray path = url.getJSONArray("path");
            if (path != null) {
                StringBuilder pathStr = new StringBuilder();
                for (int i = 0; i < path.size(); i++) {
                    pathStr.append("/").append(path.getString(i));
                }
                apiInfo.setApiPath(pathStr.toString());
            }
        }

        // 解析请求头
        JSONArray headers = request.getJSONArray("header");
        if (headers != null && headers.size() > 0) {
            List<Map<String, Object>> headerList = new ArrayList<>();
            for (int i = 0; i < headers.size(); i++) {
                JSONObject header = headers.getJSONObject(i);
                Map<String, Object> headerMap = new HashMap<>();
                headerMap.put("key", header.getString("key"));
                headerMap.put("value", header.getString("value"));
                headerList.add(headerMap);
            }
            apiInfo.setRequestHeader(JSON.toJSONString(headerList));
        }

        // 解析请求体
        JSONObject body = request.getJSONObject("body");
        if (body != null) {
            String mode = body.getString("mode");
            if ("raw".equals(mode)) {
                apiInfo.setRequestBody(body.getString("raw"));
            }
        }

        return apiInfo;
    }
}
