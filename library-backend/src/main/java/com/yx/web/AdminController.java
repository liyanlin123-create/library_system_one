package com.yx.web;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.yx.common.DataInfo;
import com.yx.domain.Admin;
import com.yx.mapper.AdminMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admins")
public class AdminController {

    private final AdminMapper adminMapper;

    public AdminController(AdminMapper adminMapper) {
        this.adminMapper = adminMapper;
    }

    @GetMapping
    public DataInfo<List<Admin>> list(@RequestParam(defaultValue = "1") int pageNum,
                                      @RequestParam(defaultValue = "10") int limit,
                                      @RequestParam(required = false) String username,
                                      @RequestParam(required = false) Integer adminType) {
        PageHelper.startPage(pageNum, limit);
        List<Admin> list = adminMapper.queryAll(username, adminType);
        PageInfo<Admin> pageInfo = PageInfo.of(list);
        list.forEach(a -> a.setPassword(null));
        return DataInfo.ok(list, pageInfo.getTotal());
    }
}
