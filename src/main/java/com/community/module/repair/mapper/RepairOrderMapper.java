package com.community.module.repair.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.module.repair.entity.RepairOrder;
import org.apache.ibatis.annotations.Mapper;

/**
 * 报修工单 Mapper 接口
 *
 * @author community
 */
@Mapper
public interface RepairOrderMapper extends BaseMapper<RepairOrder> {

}
