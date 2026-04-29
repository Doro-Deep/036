package com.apiplatform.entity;

import com.apiplatform.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 接口信息实体类
 * 对应数据库表：api_info
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("api_info")
public class ApiInfo extends BaseEntity {

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 分组ID
     */
    private Long groupId;

    /**
     * 接口名称
     */
    private String apiName;

    /**
     * 请求方式: GET,POST,PUT,DELETE,PATCH
     */
    private String apiMethod;

    /**
     * 接口路径
     */
    private String apiPath;

    /**
     * 接口描述
     */
    private String description;

    /**
     * 请求头(JSON格式)
     */
    private String requestHeader;

    /**
     * 请求参数(JSON格式)
     */
    private String requestParams;

    /**
     * 请求体(JSON格式)
     */
    private String requestBody;

    /**
     * 响应结构(JSON格式)
     */
    private String responseSchema;

    /**
     * 响应示例(JSON格式)
     */
    private String responseExample;

    /**
     * 状态: 0-禁用, 1-正常, 2-待开发, 3-已废弃
     */
    private Integer status;

    /**
     * 接口版本
     */
    private String version;

    /**
     * 标签(逗号分隔)
     */
    private String tags;

    /**
     * 创建人ID
     */
    private Long createUserId;
}
