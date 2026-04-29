package com.apiplatform.entity;

import com.apiplatform.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 项目实体类
 * 对应数据库表：api_project
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("api_project")
public class Project extends BaseEntity {

    /**
     * 项目名称
     */
    private String projectName;

    /**
     * 项目编码
     */
    private String projectCode;

    /**
     * 项目描述
     */
    private String description;

    /**
     * 基础URL
     */
    private String baseUrl;

    /**
     * 状态: 0-禁用, 1-正常
     */
    private Integer status;

    /**
     * 负责人ID
     */
    private Long ownerId;

    /**
     * 创建人ID
     */
    private Long createUserId;
}
