package com.community.module.bill.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.module.bill.entity.Bill;
import org.apache.ibatis.annotations.Mapper;

/**
 * 缴费账单 Mapper 接口
 *
 * @author community
 */
@Mapper
public interface BillMapper extends BaseMapper<Bill> {

}
