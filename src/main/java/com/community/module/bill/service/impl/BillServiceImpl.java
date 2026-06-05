package com.community.module.bill.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.enums.BillStatus;
import com.community.common.exception.BusinessException;
import com.community.common.result.PageResult;
import com.community.common.result.ResultCode;
import com.community.module.bill.dto.BillPayDTO;
import com.community.module.bill.dto.BillQueryDTO;
import com.community.module.bill.entity.Bill;
import com.community.module.bill.mapper.BillMapper;
import com.community.module.bill.service.BillService;
import com.community.module.bill.vo.BillVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 缴费服务实现类
 *
 * @author community
 */
@Slf4j
@Service
public class BillServiceImpl implements BillService {

    private final BillMapper billMapper;

    public BillServiceImpl(BillMapper billMapper) {
        this.billMapper = billMapper;
    }

    @Override
    public PageResult<BillVO> getBillList(Long userId, Long tenantId, BillQueryDTO dto) {
        Page<Bill> page = new Page<>(dto.getPageNum(), dto.getPageSize());

        LambdaQueryWrapper<Bill> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Bill::getUserId, userId)
                .eq(Bill::getTenantId, tenantId);

        if (dto.getBillType() != null) {
            wrapper.eq(Bill::getBillType, dto.getBillType());
        }
        if (dto.getStatus() != null) {
            wrapper.eq(Bill::getStatus, dto.getStatus());
        }
        if (dto.getBillMonth() != null) {
            wrapper.eq(Bill::getBillMonth, dto.getBillMonth());
        }

        wrapper.orderByDesc(Bill::getBillMonth)
                .orderByDesc(Bill::getCreateTime);

        billMapper.selectPage(page, wrapper);

        List<BillVO> records = page.getRecords().stream()
                .map(this::convertToVO)
                .toList();

        return new PageResult<>(page.getTotal(), page.getCurrent(), page.getSize(), records);
    }

    @Override
    public BillVO getBillDetail(Long billId) {
        Bill bill = billMapper.selectById(billId);
        if (bill == null) {
            throw new BusinessException(ResultCode.BILL_NOT_FOUND);
        }
        return convertToVO(bill);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payBill(Long billId, BillPayDTO dto, Long userId) {
        // 1. 查询账单
        Bill bill = billMapper.selectById(billId);
        if (bill == null) {
            throw new BusinessException(ResultCode.BILL_NOT_FOUND);
        }

        // 2. 验证是否是自己的账单
        if (!userId.equals(bill.getUserId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只能缴纳自己的账单");
        }

        // 3. 验证账单状态
        if (BillStatus.PAID.getCode().equals(bill.getStatus())) {
            throw new BusinessException(ResultCode.BILL_ALREADY_PAID);
        }

        // 4. 验证缴费金额
        BigDecimal unpaidAmount = bill.getAmount().subtract(bill.getPaidAmount());
        if (dto.getAmount().compareTo(unpaidAmount) > 0) {
            throw new BusinessException(ResultCode.BILL_AMOUNT_ERROR, "缴费金额超过待缴金额");
        }

        // 5. 更新账单
        bill.setPaidAmount(bill.getPaidAmount().add(dto.getAmount()));
        bill.setPayMethod(dto.getPayMethod());
        bill.setPayTime(LocalDateTime.now());

        // 判断是否缴清
        if (bill.getPaidAmount().compareTo(bill.getAmount()) >= 0) {
            bill.setStatus(BillStatus.PAID.getCode());
        } else {
            bill.setStatus(BillStatus.PARTIAL_PAID.getCode());
        }

        billMapper.updateById(bill);

        log.info("缴费成功: billId={}, amount={}, payMethod={}", billId, dto.getAmount(), dto.getPayMethod());
    }

    @Override
    public Map<String, Object> getStatistics(Long userId, Long tenantId) {
        Map<String, Object> stats = new HashMap<>();

        // 查询各种状态的账单数量
        LambdaQueryWrapper<Bill> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Bill::getUserId, userId)
                .eq(Bill::getTenantId, tenantId);

        // 总账单数
        stats.put("total", billMapper.selectCount(wrapper));

        // 未缴账单数
        wrapper.eq(Bill::getStatus, BillStatus.UNPAID.getCode());
        stats.put("unpaid", billMapper.selectCount(wrapper));

        // 已缴账单数
        wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Bill::getUserId, userId)
                .eq(Bill::getTenantId, tenantId)
                .eq(Bill::getStatus, BillStatus.PAID.getCode());
        stats.put("paid", billMapper.selectCount(wrapper));

        // 待缴金额
        wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Bill::getUserId, userId)
                .eq(Bill::getTenantId, tenantId)
                .ne(Bill::getStatus, BillStatus.PAID.getCode());
        List<Bill> unpaidBills = billMapper.selectList(wrapper);
        BigDecimal totalUnpaid = unpaidBills.stream()
                .map(bill -> bill.getAmount().subtract(bill.getPaidAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("unpaidAmount", totalUnpaid);

        return stats;
    }

    // ==================== 私有方法 ====================

    /**
     * 实体转VO
     */
    private BillVO convertToVO(Bill bill) {
        BillVO vo = new BillVO();
        BeanUtils.copyProperties(bill, vo);

        // 计算待缴金额
        vo.setUnpaidAmount(bill.getAmount().subtract(bill.getPaidAmount()));

        // 设置状态描述
        vo.setStatusDesc(BillStatus.fromCode(bill.getStatus()).getDescription());

        return vo;
    }
}
