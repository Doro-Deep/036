package com.apiplatform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 接口版本历史实体类
 * 对应数据库表：api_version_history
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
@Data
@TableName("api_version_history")
public class ApiVersionHistory {

    /**
     * 版本历史ID
     */
    private Long id;

    /**
     * 接口ID
     */
    private Long apiId;

    /**
     * 版本号
     */
    private String version;

    /**
     * 版本名称
     */
    private String versionName;

    /**
     * 变更日志
     */
    private String changeLog;

    /**
     * 接口快照(JSON)
     */
    private String apiSnapshot;

    /**
     * 创建人ID
     */
    private Long createUserId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
