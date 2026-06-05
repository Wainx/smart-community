package com.community.module.repair.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.constant.Constants;
import com.community.common.enums.RepairStatus;
import com.community.common.exception.BusinessException;
import com.community.common.result.PageResult;
import com.community.common.result.ResultCode;
import com.community.module.repair.dto.RepairEvaluateDTO;
import com.community.module.repair.dto.RepairQueryDTO;
import com.community.module.repair.dto.RepairSubmitDTO;
import com.community.module.repair.entity.RepairLog;
import com.community.module.repair.entity.RepairOrder;
import com.community.module.repair.lock.RepairDistributedLock;
import com.community.module.repair.mapper.RepairLogMapper;
import com.community.module.repair.mapper.RepairOrderMapper;
import com.community.module.repair.service.RepairService;
import com.community.module.repair.state.RepairStateMachine;
import com.community.module.repair.vo.RepairVO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 报修服务实现类
 * <p>
 * 核心功能：
 * 1. 提交报修工单
 * 2. 并发抢单（Redis分布式锁 + 数据库乐观锁）
 * 3. 状态机管理工单状态流转
 * 4. 验收评价
 *
 * @author community
 */
@Slf4j
@Service
public class RepairServiceImpl implements RepairService {

    private final RepairOrderMapper repairOrderMapper;
    private final RepairLogMapper repairLogMapper;
    private final RepairDistributedLock distributedLock;
    private final ObjectMapper objectMapper;

    public RepairServiceImpl(RepairOrderMapper repairOrderMapper, RepairLogMapper repairLogMapper,
                             RepairDistributedLock distributedLock, ObjectMapper objectMapper) {
        this.repairOrderMapper = repairOrderMapper;
        this.repairLogMapper = repairLogMapper;
        this.distributedLock = distributedLock;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitRepair(RepairSubmitDTO dto, Long userId, Long tenantId) {
        // 1. 创建工单
        RepairOrder order = new RepairOrder();
        order.setTenantId(tenantId);
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setCategory(dto.getCategory());
        order.setTitle(dto.getTitle());
        order.setDescription(dto.getDescription());
        order.setAddress(dto.getAddress());
        order.setStatus(RepairStatus.PENDING.getCode());

        // 图片列表转JSON
        if (!CollectionUtils.isEmpty(dto.getImages())) {
            try {
                order.setImages(objectMapper.writeValueAsString(dto.getImages()));
            } catch (JsonProcessingException e) {
                log.error("图片列表序列化失败", e);
            }
        }

        // 2. 插入数据库
        repairOrderMapper.insert(order);

        // 3. 记录状态日志
        saveRepairLog(order.getId(), tenantId, null, RepairStatus.PENDING.getCode(), userId, "提交报修");

        log.info("报修工单创建成功: orderNo={}, userId={}", order.getOrderNo(), userId);
        return order.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void acceptOrder(Long orderId, Long workerId) {
        // 1. 获取分布式锁（防止并发抢单）
        boolean locked = distributedLock.tryLock(orderId, workerId);
        if (!locked) {
            throw new BusinessException(ResultCode.REPAIR_ORDER_LOCKED);
        }

        try {
            // 2. 查询工单（带乐观锁）
            RepairOrder order = repairOrderMapper.selectById(orderId);
            if (order == null) {
                throw new BusinessException(ResultCode.REPAIR_ORDER_NOT_FOUND);
            }

            // 3. 验证状态
            if (!RepairStatus.PENDING.getCode().equals(order.getStatus())) {
                throw new BusinessException(ResultCode.REPAIR_ORDER_ALREADY_ACCEPTED);
            }

            // 4. 验证状态流转合法性
            if (!RepairStateMachine.isValidTransition(order.getStatus(), RepairStatus.ACCEPTED.getCode())) {
                throw new BusinessException(ResultCode.REPAIR_ORDER_STATUS_ERROR);
            }

            // 5. 更新工单状态（乐观锁）
            order.setStatus(RepairStatus.ACCEPTED.getCode());
            order.setWorkerId(workerId);
            order.setAcceptTime(LocalDateTime.now());
            int rows = repairOrderMapper.updateById(order);
            if (rows == 0) {
                throw new BusinessException(ResultCode.REPAIR_ORDER_ALREADY_ACCEPTED);
            }

            // 6. 记录状态日志
            saveRepairLog(orderId, order.getTenantId(),
                    RepairStatus.PENDING.getCode(), RepairStatus.ACCEPTED.getCode(),
                    workerId, "接单");

            log.info("接单成功: orderId={}, workerId={}", orderId, workerId);
        } finally {
            // 7. 释放锁
            distributedLock.unlock(orderId, workerId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long orderId, Integer targetStatus, Long operatorId) {
        // 1. 查询工单
        RepairOrder order = repairOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.REPAIR_ORDER_NOT_FOUND);
        }

        // 2. 验证状态流转合法性
        if (!RepairStateMachine.isValidTransition(order.getStatus(), targetStatus)) {
            throw new BusinessException(ResultCode.REPAIR_ORDER_STATUS_ERROR);
        }

        // 3. 更新状态
        Integer oldStatus = order.getStatus();
        order.setStatus(targetStatus);

        // 根据目标状态设置对应时间
        RepairStatus target = RepairStatus.fromCode(targetStatus);
        switch (target) {
            case REPAIRING:
                // 开始维修
                break;
            case PENDING_REVIEW:
                order.setRepairTime(LocalDateTime.now());
                break;
            case COMPLETED:
                order.setCompleteTime(LocalDateTime.now());
                break;
            default:
                break;
        }

        repairOrderMapper.updateById(order);

        // 4. 记录状态日志
        String remark = RepairStateMachine.getTransitionDesc(oldStatus, targetStatus);
        saveRepairLog(orderId, order.getTenantId(), oldStatus, targetStatus, operatorId, remark);

        log.info("工单状态更新: orderId={}, {} -> {}", orderId, oldStatus, targetStatus);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void evaluate(Long orderId, RepairEvaluateDTO dto, Long userId) {
        // 1. 查询工单
        RepairOrder order = repairOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.REPAIR_ORDER_NOT_FOUND);
        }

        // 2. 验证是否是自己的工单
        if (!userId.equals(order.getUserId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只能评价自己的工单");
        }

        // 3. 验证状态
        if (!RepairStatus.COMPLETED.getCode().equals(order.getStatus())) {
            throw new BusinessException(ResultCode.REPAIR_ORDER_STATUS_ERROR);
        }

        // 4. 更新评价
        order.setStatus(RepairStatus.EVALUATED.getCode());
        order.setRating(dto.getRating());
        order.setComment(dto.getComment());
        repairOrderMapper.updateById(order);

        // 5. 记录状态日志
        saveRepairLog(orderId, order.getTenantId(),
                RepairStatus.COMPLETED.getCode(), RepairStatus.EVALUATED.getCode(),
                userId, "评价: " + dto.getRating() + "星");

        log.info("工单评价完成: orderId={}, rating={}", orderId, dto.getRating());
    }

    @Override
    public RepairVO getOrderDetail(Long orderId) {
        RepairOrder order = repairOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.REPAIR_ORDER_NOT_FOUND);
        }
        return convertToVO(order);
    }

    @Override
    public PageResult<RepairVO> getMyOrders(Long userId, Long tenantId, RepairQueryDTO dto) {
        Page<RepairOrder> page = new Page<>(dto.getPageNum(), dto.getPageSize());

        LambdaQueryWrapper<RepairOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RepairOrder::getUserId, userId)
                .eq(RepairOrder::getTenantId, tenantId);

        if (dto.getStatus() != null) {
            wrapper.eq(RepairOrder::getStatus, dto.getStatus());
        }
        if (dto.getCategory() != null) {
            wrapper.eq(RepairOrder::getCategory, dto.getCategory());
        }

        wrapper.orderByDesc(RepairOrder::getCreateTime);

        repairOrderMapper.selectPage(page, wrapper);
        return buildPageResult(page);
    }

    @Override
    public PageResult<RepairVO> getPendingOrders(Long tenantId, RepairQueryDTO dto) {
        Page<RepairOrder> page = new Page<>(dto.getPageNum(), dto.getPageSize());

        LambdaQueryWrapper<RepairOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RepairOrder::getTenantId, tenantId)
                .eq(RepairOrder::getStatus, RepairStatus.PENDING.getCode());

        wrapper.orderByAsc(RepairOrder::getCreateTime);

        repairOrderMapper.selectPage(page, wrapper);
        return buildPageResult(page);
    }

    @Override
    public PageResult<RepairVO> getWorkerOrders(Long workerId, Long tenantId, RepairQueryDTO dto) {
        Page<RepairOrder> page = new Page<>(dto.getPageNum(), dto.getPageSize());

        LambdaQueryWrapper<RepairOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RepairOrder::getWorkerId, workerId)
                .eq(RepairOrder::getTenantId, tenantId);

        if (dto.getStatus() != null) {
            wrapper.eq(RepairOrder::getStatus, dto.getStatus());
        }

        wrapper.orderByDesc(RepairOrder::getCreateTime);

        repairOrderMapper.selectPage(page, wrapper);
        return buildPageResult(page);
    }

    @Override
    public PageResult<RepairVO> getAllOrders(Long tenantId, RepairQueryDTO dto) {
        Page<RepairOrder> page = new Page<>(dto.getPageNum(), dto.getPageSize());

        LambdaQueryWrapper<RepairOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RepairOrder::getTenantId, tenantId);

        if (dto.getStatus() != null) {
            wrapper.eq(RepairOrder::getStatus, dto.getStatus());
        }
        if (dto.getCategory() != null) {
            wrapper.eq(RepairOrder::getCategory, dto.getCategory());
        }

        wrapper.orderByDesc(RepairOrder::getCreateTime);

        repairOrderMapper.selectPage(page, wrapper);
        return buildPageResult(page);
    }

    // ==================== 私有方法 ====================

    /**
     * 生成工单编号
     */
    private String generateOrderNo() {
        return "RX" + IdUtil.getSnowflakeNextIdStr();
    }

    /**
     * 保存工单状态日志
     */
    private void saveRepairLog(Long orderId, Long tenantId, Integer fromStatus,
                               Integer toStatus, Long operatorId, String remark) {
        RepairLog log = new RepairLog();
        log.setOrderId(orderId);
        log.setTenantId(tenantId);
        log.setFromStatus(fromStatus);
        log.setToStatus(toStatus);
        log.setOperatorId(operatorId);
        log.setRemark(remark);
        repairLogMapper.insert(log);
    }

    /**
     * 实体转VO
     */
    private RepairVO convertToVO(RepairOrder order) {
        RepairVO vo = new RepairVO();
        BeanUtils.copyProperties(order, vo);

        // 设置状态描述
        vo.setStatusDesc(RepairStatus.fromCode(order.getStatus()).getDescription());

        // 解析图片JSON
        if (order.getImages() != null) {
            try {
                List<String> images = objectMapper.readValue(order.getImages(),
                        objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
                vo.setImages(images);
            } catch (JsonProcessingException e) {
                log.error("图片JSON解析失败", e);
            }
        }

        return vo;
    }

    /**
     * 构建分页结果
     */
    private PageResult<RepairVO> buildPageResult(Page<RepairOrder> page) {
        List<RepairVO> records = page.getRecords().stream()
                .map(this::convertToVO)
                .toList();

        return new PageResult<>(page.getTotal(), page.getCurrent(), page.getSize(), records);
    }
}
