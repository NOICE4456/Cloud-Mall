package com.rs.controller.user;

import com.rs.model.PageResult;
import com.rs.model.dto.res.BalanceHistoryResDTO;
import com.rs.model.dto.res.BalanceInfoResDTO;
import com.rs.service.BalanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户余额相关接口。
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "用户余额相关接口")
@RequestMapping("/customer/balance")
public class BalanceController {

    private final BalanceService balanceService;

    @GetMapping("/info")
    @Operation(summary = "查询当前用户余额")
    public BalanceInfoResDTO info() {
        return balanceService.info();
    }

    @GetMapping("/history")
    @Operation(summary = "分页查询余额明细")
    public PageResult<BalanceHistoryResDTO> history(
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size,
            @RequestParam(value = "type", required = false) Integer type) {
        return balanceService.history(page, size, type);
    }
}
