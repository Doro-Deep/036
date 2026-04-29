package com.apiplatform.entity;

import com.apiplatform.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 测试用例实体类
 * 对应数据库表：test_case
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("test_case")
public class TestCase extends BaseEntity {

    /**
     * 接口ID
     */
    private Long apiId;

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 用例名称
     */
    private String caseName;

    /**
     * 用例描述
     */
    private String description;

    /**
     * 请求头(JSON)
     */
    private String requestHeader;

    /**
     * 请求参数(JSON)
     */
    private String requestParams;

    /**
     * 请求体(JSON)
     */
    private String requestBody;

    /**
     * 期望HTTP状态码
     */
    private Integer expectedStatus;

    /**
     * 期望响应内容(JSON)
     */
    private String expectedResponse;

    /**
     * 断言规则(JSON)
     */
    private String assertRules;

    /**
     * 优先级: 1-高, 2-中, 3-低
     */
    private Integer priority;

    /**
     * 状态: 0-禁用, 1-启用
     */
    private Integer status;

    /**
     * 创建人ID
     */
    private Long createUserId;
}
