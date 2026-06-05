package com.community.module.bill.controller;

import com.community.common.result.PageResult;
import com.community.common.result.Result;
import com.community.module.bill.dto.BillPayDTO;
import com.community.module.bill.dto.BillQueryDTO;
import com.community.module.bill.service.BillService;
import com.community.module.bill.vo.BillVO;
import com.community.security.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 缴费控制器
 *
 * @author community
 */
@Slf4j
@RestController
@RequestMapping("/api/bill")
@Tag(name = "缴费管理", description = "缴费账单相关接口")
public class BillController {

    private final BillService billService;

    public BillController(BillService billService) {
        this.billService = billService;
    }

    /**
     * 查询账单列表
     */
    @GetMapping("/list")
    @Operation(summary = "账单列表", description = "查询当前用户的账单列表")
    public Result<PageResult<BillVO>> getBillList(BillQueryDTO dto,
                                                   @AuthenticationPrincipal LoginUser loginUser) {
        PageResult<BillVO> result = billService.getBillList(
                loginUser.getUserId(), loginUser.getTenantId(), dto);
        return Result.success(result);
    }

    /**
     * 查询账单详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "账单详情", description = "查询账单详情")
    public Result<BillVO> getBillDetail(@PathVariable Long id) {
        BillVO vo = billService.getBillDetail(id);
        return Result.success(vo);
    }

    /**
     * 缴费
     */
    @PostMapping("/{id}/pay")
    @Operation(summary = "缴费", description = "缴纳账单费用")
    public Result<Void> payBill(@PathVariable Long id,
                                @Valid @RequestBody BillPayDTO dto,
                                @AuthenticationPrincipal LoginUser loginUser) {
        log.info("用户 {} 缴费: billId={}, amount={}", loginUser.getUsername(), id, dto.getAmount());
        billService.payBill(id, dto, loginUser.getUserId());
        return Result.success();
    }

    /**
     * 查询缴费统计
     */
    @GetMapping("/statistics")
    @Operation(summary = "缴费统计", description = "查询当前用户的缴费统计数据")
    public Result<Map<String, Object>> getStatistics(@AuthenticationPrincipal LoginUser loginUser) {
        Map<String, Object> stats = billService.getStatistics(
                loginUser.getUserId(), loginUser.getTenantId());
        return Result.success(stats);
    }
}
