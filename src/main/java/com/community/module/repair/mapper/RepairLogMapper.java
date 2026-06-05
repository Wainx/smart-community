package com.community.module.repair.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.module.repair.entity.RepairLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 工单日志 Mapper 接口
 *
 * @author community
 */
@Mapper
public interface RepairLogMapper extends BaseMapper<RepairLog> {

}
