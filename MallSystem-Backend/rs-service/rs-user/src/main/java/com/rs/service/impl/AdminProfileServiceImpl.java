package com.rs.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.rs.enums.RespCode;
import com.rs.exception.CommonException;
import com.rs.mapper.AdminMapper;
import com.rs.model.customer.Admin;
import com.rs.model.dto.request.AdminProfileReqDTO;
import com.rs.model.dto.response.admin.AdminProfileResDTO;
import com.rs.service.AdminProfileService;
import com.rs.util.EncoderUtil;
import com.rs.util.OssUtil;
import com.rs.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class AdminProfileServiceImpl implements AdminProfileService {

    private final AdminMapper adminMapper;

    private final OssUtil ossUtil;

    @Override
    public AdminProfileResDTO info() {
        Admin admin = adminMapper.queryAdminById(UserContext.get());
        AdminProfileResDTO adminProfileResDTO = new AdminProfileResDTO();
        BeanUtil.copyProperties(admin, adminProfileResDTO);
        return adminProfileResDTO;
    }

    @Override
    public String updateIcon(MultipartFile file) {
        String upload = ossUtil.upload(file);
        adminMapper.updateIcon(UserContext.get(), upload);
        return upload;
    }

    @Override
    public void updateInfo(AdminProfileReqDTO reqDTO) {
        Admin admin = BeanUtil.toBean(reqDTO, Admin.class);
        adminMapper.updateInfo(admin);
    }

    @Override
    public void changePassword(String oldPassword, String newPassword) {
        Long adminId = UserContext.get();
        Admin admin = adminMapper.queryAdminById(adminId);
        if (admin == null) {
            throw new CommonException(RespCode.DATA_NOT_CONSISTENT, "管理员不存在");
        }
        // 密码为 BCrypt 存储，必须用 matches 校验，不能直接字符串比较
        if (!EncoderUtil.matches(oldPassword, admin.getPassword())) {
            throw new CommonException(RespCode.DATA_NOT_CONSISTENT, "原密码错误");
        }
        adminMapper.updatePassword(adminId, EncoderUtil.encrypt(newPassword));
    }
}
