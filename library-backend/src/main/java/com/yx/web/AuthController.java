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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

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

    @PostMapping("/logout")
    public DataInfo<Void> logout(HttpSession session) {
        session.invalidate();
        return DataInfo.ok(null);
    }

    @GetMapping("/me")
    public ResponseEntity<DataInfo<Map<String, Object>>> me(HttpSession session) {
        Object user = session.getAttribute(Constants.SESSION_USER);
        Object type = session.getAttribute(Constants.SESSION_TYPE);
        if (user == null || type == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(DataInfo.fail("未登录"));
        }

        Map<String, Object> res = new HashMap<>();
        res.put("role", type);
        if (user instanceof Admin a) {
            Admin safe = new Admin();
            safe.setId(a.getId());
            safe.setUsername(a.getUsername());
            safe.setAdminType(a.getAdminType());
            res.put("user", safe);
        } else if (user instanceof ReaderInfo r) {
            ReaderInfo safe = new ReaderInfo();
            safe.setId(r.getId());
            safe.setUsername(r.getUsername());
            safe.setRealName(r.getRealName());
            safe.setSex(r.getSex());
            safe.setBirthday(r.getBirthday());
            safe.setAddress(r.getAddress());
            safe.setTel(r.getTel());
            safe.setEmail(r.getEmail());
            safe.setRegisterDate(r.getRegisterDate());
            safe.setReaderNumber(r.getReaderNumber());
            res.put("user", safe);
        } else {
            res.put("user", null);
        }

        return ResponseEntity.ok(DataInfo.ok(res));
    }
}
