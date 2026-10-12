package com.rs.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 管理员修改密码请求
 */
@Data
public class AdminPasswordChangeReqDTO {

    @NotBlank(message = "原密码不能为空")
    private String oldPassword;

    @NotBlank(message = "新密码不能为空")
    private String newPassword;
}
