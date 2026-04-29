package com.apiplatform.entity;

import com.apiplatform.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 测试报告实体类
 * 对应数据库表：test_report
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("test_report")
public class TestReport extends BaseEntity {

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 报告名称
     */
    private String reportName;

    /**
     * 报告类型: 1-单接口测试, 2-测试套件, 3-定时任务
     */
    private Integer reportType;

    /**
     * 执行记录ID
     */
    private Long executionId;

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
     * 跳过数
     */
    private Integer skipCount;

    /**
     * 成功率(%)
     */
    private BigDecimal successRate;

    /**
     * 报告详情(JSON)
     */
    private String reportData;

    /**
     * 报告链接
     */
    private String reportUrl;

    /**
     * 状态: 0-生成失败, 1-生成成功
     */
    private Integer status;

    /**
     * 创建人ID
     */
    private Long createUserId;
}
