package com.apiplatform.entity;

import com.apiplatform.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 测试执行记录实体类
 * 对应数据库表：test_execution
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("test_execution")
public class TestExecution extends BaseEntity {

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 接口ID
     */
    private Long apiId;

    /**
     * 用例ID
     */
    private Long caseId;

    /**
     * 套件ID
     */
    private Long suiteId;

    /**
     * 执行类型: 1-单接口, 2-单测试用例, 3-测试套件
     */
    private Integer executionType;

    /**
     * 执行状态: 0-失败, 1-成功, 2-部分成功
     */
    private Integer executionStatus;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 执行时长(毫秒)
     */
    private Long duration;

    /**
     * 总用例数
     */
    private Integer totalCount;

    /**
     * 成功数
     */
    private Integer successCount;

    /**
     * 失败数
     */
    private Integer failCount;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 请求数据
     */
    private String requestData;

    /**
     * 响应数据
     */
    private String responseData;

    /**
     * 执行人ID
     */
    private Long createUserId;
}
