package com.apiplatform.entity;

import com.apiplatform.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 测试套件实体类
 * 对应数据库表：test_suite
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("test_suite")
public class TestSuite extends BaseEntity {

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 套件名称
     */
    private String suiteName;

    /**
     * 套件描述
     */
    private String description;

    /**
     * 用例ID列表(JSON数组)
     */
    private String caseIds;

    /**
     * 状态: 0-禁用, 1-启用
     */
    private Integer status;

    /**
     * 创建人ID
     */
    private Long createUserId;
}
