package com.apiplatform.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 分页查询请求参数
 * 用于封装分页查询的通用参数
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
@Data
public class PageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 当前页码，默认1
     */
    private Integer pageNum = 1;

    /**
     * 每页显示条数，默认10
     */
    private Integer pageSize = 10;

    /**
     * 排序字段
     */
    private String orderBy;

    /**
     * 排序方式：asc-升序，desc-降序
     */
    private String orderType = "desc";

    /**
     * 搜索关键词
     */
    private String keyword;

    /**
     * 状态筛选
     */
    private Integer status;

    /**
     * 开始时间（用于时间范围筛选）
     */
    private String startTime;

    /**
     * 结束时间（用于时间范围筛选）
     */
    private String endTime;
}
