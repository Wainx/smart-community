package com.community.module.repair.controller;

import com.community.common.result.PageResult;
import com.community.common.result.Result;
import com.community.module.repair.dto.RepairQueryDTO;
import com.community.module.repair.service.RepairService;
import com.community.module.repair.vo.RepairVO;
import com.community.security.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 报修管理控制器（管理员端）
 *
 * @author community
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/repair")
@Tag(name = "报修管理-管理员", description = "管理员报修管理接口")
@PreAuthorize("hasRole('ADMIN')")
public class RepairAdminController {

    private final RepairService repairService;

    public RepairAdminController(RepairService repairService) {
        this.repairService = repairService;
    }

    /**
     * 查询全部工单列表
     */
    @GetMapping("/list")
    @Operation(summary = "全部工单", description = "管理员查询全部工单列表")
    public Result<PageResult<RepairVO>> getAllOrders(RepairQueryDTO dto,
                                                     @AuthenticationPrincipal LoginUser loginUser) {
        PageResult<RepairVO> result = repairService.getAllOrders(loginUser.getTenantId(), dto);
        return Result.success(result);
    }

    /**
     * 查询工单详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "工单详情", description = "管理员查询工单详情")
    public Result<RepairVO> getOrderDetail(@PathVariable Long id) {
        RepairVO vo = repairService.getOrderDetail(id);
        return Result.success(vo);
    }
}
