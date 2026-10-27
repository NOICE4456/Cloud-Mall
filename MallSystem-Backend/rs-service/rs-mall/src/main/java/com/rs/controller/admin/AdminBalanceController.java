package com.rs.controller.admin;

import com.rs.model.dto.req.BalanceAdjustReqDTO;
import com.rs.service.BalanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端余额管理接口：可对指定用户增加或减少余额。
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "管理端-余额管理")
@RequestMapping("/admin/balance")
public class AdminBalanceController {

    private final BalanceService balanceService;

    @PostMapping("/adjust")
    @Operation(summary = "调整指定用户余额（amount 正数增加、负数减少，单位分）")
    public void adjust(@Valid @RequestBody BalanceAdjustReqDTO reqDTO) {
        balanceService.adjust(reqDTO);
    }
}
