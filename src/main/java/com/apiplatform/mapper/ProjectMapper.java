package com.apiplatform.mapper;

import com.apiplatform.entity.Project;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 项目Mapper接口
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
@Mapper
public interface ProjectMapper extends BaseMapper<Project> {
    
}
