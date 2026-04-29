package com.apiplatform;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 企业级接口文档自动生成与测试平台 主启动类
 * 
 * 功能模块：
 * - 接口自动扫描与文档生成
 * - 接口在线调试
 * - 请求参数校验
 * - 响应结果对比
 * - 测试用例管理
 * - 测试报告生成
 * - 接口版本控制
 * - 权限分级管理
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
@SpringBootApplication
@MapperScan("com.apiplatform.mapper")
public class ApiDocTestPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiDocTestPlatformApplication.class, args);
        System.out.println("========================================");
        System.out.println("  企业级接口文档自动生成与测试平台启动成功！");
        System.out.println("  访问地址：http://localhost:8080/api");
        System.out.println("  接口文档：http://localhost:8080/api/doc.html");
        System.out.println("========================================");
    }
}
