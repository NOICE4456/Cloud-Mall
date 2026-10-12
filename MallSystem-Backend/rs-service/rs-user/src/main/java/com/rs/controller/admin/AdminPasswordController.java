package com.rs.controller.admin;

import com.rs.model.dto.request.AdminPasswordChangeReqDTO;
import com.rs.service.AdminProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理员密码相关接口。
 * 前端管理端 api/auth.js 的 changePassword 调用的是 /admin/password/change，
 * 项目原先没有该接口，导致「个人中心 → 修改密码」必然 501。
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "管理员-密码")
@RequestMapping("/admin/password")
public class AdminPasswordController {

    private final AdminProfileService adminProfileService;

    @PostMapping("/change")
    @Operation(summary = "修改当前登录管理员密码")
    public void changePassword(@Valid @RequestBody AdminPasswordChangeReqDTO reqDTO) {
        adminProfileService.changePassword(reqDTO.getOldPassword(), reqDTO.getNewPassword());
    }
}
