package com.community.module.repair.service;

import com.community.common.result.PageResult;
import com.community.module.repair.dto.RepairEvaluateDTO;
import com.community.module.repair.dto.RepairQueryDTO;
import com.community.module.repair.dto.RepairSubmitDTO;
import com.community.module.repair.vo.RepairVO;

/**
 * 报修服务接口
 *
 * @author community
 */
public interface RepairService {

    /**
     * 提交报修
     *
     * @param dto     报修信息
     * @param userId  报修用户ID
     * @param tenantId 租户ID
     * @return 工单ID
     */
    Long submitRepair(RepairSubmitDTO dto, Long userId, Long tenantId);

    /**
     * 接单
     *
     * @param orderId  工单ID
     * @param workerId 物业人员ID
     */
    void acceptOrder(Long orderId, Long workerId);

    /**
     * 更新维修状态
     *
     * @param orderId    工单ID
     * @param targetStatus 目标状态
     * @param operatorId 操作人ID
     */
    void updateStatus(Long orderId, Integer targetStatus, Long operatorId);

    /**
     * 验收评价
     *
     * @param orderId 工单ID
     * @param dto     评价信息
     * @param userId  用户ID
     */
    void evaluate(Long orderId, RepairEvaluateDTO dto, Long userId);

    /**
     * 查询工单详情
     *
     * @param orderId 工单ID
     * @return 工单详情
     */
    RepairVO getOrderDetail(Long orderId);

    /**
     * 查询我的报修列表（居民）
     *
     * @param userId   用户ID
     * @param tenantId 租户ID
     * @param dto      查询条件
     * @return 分页结果
     */
    PageResult<RepairVO> getMyOrders(Long userId, Long tenantId, RepairQueryDTO dto);

    /**
     * 查询待接单列表（物业）
     *
     * @param tenantId 租户ID
     * @param dto      查询条件
     * @return 分页结果
     */
    PageResult<RepairVO> getPendingOrders(Long tenantId, RepairQueryDTO dto);

    /**
     * 查询我的工单列表（物业）
     *
     * @param workerId 物业人员ID
     * @param tenantId 租户ID
     * @param dto      查询条件
     * @return 分页结果
     */
    PageResult<RepairVO> getWorkerOrders(Long workerId, Long tenantId, RepairQueryDTO dto);

    /**
     * 查询全部工单列表（管理员）
     *
     * @param tenantId 租户ID
     * @param dto      查询条件
     * @return 分页结果
     */
    PageResult<RepairVO> getAllOrders(Long tenantId, RepairQueryDTO dto);
}
