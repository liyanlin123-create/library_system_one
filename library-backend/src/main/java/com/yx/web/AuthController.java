package com.yx.web;

import com.yx.common.Constants;
import com.yx.common.DataInfo;
import com.yx.domain.Admin;
import com.yx.domain.ReaderInfo;
import com.yx.mapper.AdminMapper;
import com.yx.mapper.ReaderInfoMapper;
import com.yx.web.dto.LoginRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AdminMapper adminMapper;
    private final ReaderInfoMapper readerInfoMapper;

    public AuthController(AdminMapper adminMapper, ReaderInfoMapper readerInfoMapper) {
        this.adminMapper = adminMapper;
        this.readerInfoMapper = readerInfoMapper;
    }

    @PostMapping("/login")
    public DataInfo<Void> login(@Valid @RequestBody LoginRequest req, HttpSession session) {
        if ("admin".equals(req.getRole())) {
            Admin admin = adminMapper.findByUsername(req.getUsername());
            if (admin == null || admin.getPassword() == null
                    || !admin.getPassword().equals(req.getPassword())) {
                return DataInfo.fail("账号或密码错误");
            }
            session.setAttribute(Constants.SESSION_USER, admin);
            session.setAttribute(Constants.SESSION_TYPE, "admin");
            return DataInfo.ok(null);
        }

        ReaderInfo reader = readerInfoMapper.findByUsername(req.getUsername());
        if (reader == null || reader.getPassword() == null
                || !reader.getPassword().equals(req.getPassword())) {
            return DataInfo.fail("账号或密码错误");
        }
        session.setAttribute(Constants.SESSION_USER, reader);
        session.setAttribute(Constants.SESSION_TYPE, "reader");
        return DataInfo.ok(null);
    }
}
