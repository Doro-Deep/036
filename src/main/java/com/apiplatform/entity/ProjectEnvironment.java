package com.apiplatform.entity;

import com.apiplatform.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 项目环境配置实体类
 * 对应数据库表：project_environment
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("project_environment")
public class ProjectEnvironment extends BaseEntity {

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 环境名称: dev, test, prod
     */
    private String envName;

    /**
     * 环境编码
     */
    private String envCode;

    /**
     * 基础URL
     */
    private String baseUrl;

    /**
     * 环境全局请求头(JSON)
     */
    private String headers;

    /**
     * 环境变量(JSON)
     */
    private String variables;

    /**
     * 状态: 0-禁用, 1-启用
     */
    private Integer status;

    /**
     * 创建人ID
     */
    private Long createUserId;
}
