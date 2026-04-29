package com.apiplatform.entity;

import com.apiplatform.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 接口分组实体类
 * 对应数据库表：api_group
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("api_group")
public class ApiGroup extends BaseEntity {

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 分组名称
     */
    private String groupName;

    /**
     * 分组编码
     */
    private String groupCode;

    /**
     * 分组描述
     */
    private String description;

    /**
     * 父分组ID
     */
    private Long parentId;

    /**
     * 排序
     */
    private Integer sort;
}
