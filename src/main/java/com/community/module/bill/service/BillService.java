package com.community.module.bill.service;

import com.community.common.result.PageResult;
import com.community.module.bill.dto.BillPayDTO;
import com.community.module.bill.dto.BillQueryDTO;
import com.community.module.bill.vo.BillVO;

import java.util.Map;

/**
 * 缴费服务接口
 *
 * @author community
 */
public interface BillService {

    /**
     * 查询账单列表
     *
     * @param userId   用户ID
     * @param tenantId 租户ID
     * @param dto      查询条件
     * @return 分页结果
     */
    PageResult<BillVO> getBillList(Long userId, Long tenantId, BillQueryDTO dto);

    /**
     * 查询账单详情
     *
     * @param billId 账单ID
     * @return 账单详情
     */
    BillVO getBillDetail(Long billId);

    /**
     * 缴费
     *
     * @param billId 账单ID
     * @param dto    缴费信息
     * @param userId 用户ID
     */
    void payBill(Long billId, BillPayDTO dto, Long userId);

    /**
     * 查询缴费统计
     *
     * @param userId   用户ID
     * @param tenantId 租户ID
     * @return 统计数据
     */
    Map<String, Object> getStatistics(Long userId, Long tenantId);
}
