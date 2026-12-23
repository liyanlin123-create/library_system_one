package com.yx.web;

import com.yx.common.Constants;
import com.yx.common.DataInfo;
import com.yx.domain.Admin;
import com.yx.domain.ReaderInfo;
import com.yx.mapper.AdminMapper;
import com.yx.mapper.ReaderInfoMapper;
import com.yx.web.dto.ChangePasswordRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/account")
public class AccountController {
    private final AdminMapper adminMapper;
    private final ReaderInfoMapper readerInfoMapper;

    public AccountController(AdminMapper adminMapper, ReaderInfoMapper readerInfoMapper) {
        this.adminMapper = adminMapper;
        this.readerInfoMapper = readerInfoMapper;
    }

    @PostMapping("/password")
    public DataInfo<Void> changePassword(@Valid @RequestBody ChangePasswordRequest req, HttpSession session) {
        Object type = session.getAttribute(Constants.SESSION_TYPE);
        Object user = session.getAttribute(Constants.SESSION_USER);
        if ("admin".equals(type) && user instanceof Admin admin) {
            if (admin.getPassword() == null || !admin.getPassword().equals(req.getOldPwd())) {
                return DataInfo.fail("旧密码不正确");
            }
            adminMapper.updatePassword(admin.getId(), req.getNewPwd());
            admin.setPassword(req.getNewPwd());
            return DataInfo.ok(null);
        }

        if ("reader".equals(type) && user instanceof ReaderInfo reader) {
            if (reader.getPassword() == null || !reader.getPassword().equals(req.getOldPwd())) {
                return DataInfo.fail("旧密码不正确");
            }
            readerInfoMapper.updatePassword(reader.getId(), req.getNewPwd());
            reader.setPassword(req.getNewPwd());
            return DataInfo.ok(null);
        }

        return DataInfo.fail("未登录");
    }
}

