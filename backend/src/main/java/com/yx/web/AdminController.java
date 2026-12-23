package com.yx.web;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.yx.common.DataInfo;
import com.yx.domain.Admin;
import com.yx.mapper.AdminMapper;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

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

    @PostMapping
    public DataInfo<Void> create(@Valid @RequestBody Admin admin) {
        if (admin.getPassword() == null || admin.getPassword().isBlank()) {
            admin.setPassword("123456");
        }
        adminMapper.insert(admin);
        return DataInfo.ok(null);
    }

    @DeleteMapping
    public DataInfo<Void> delete(@RequestParam String ids) {
        List<Integer> idList = Arrays.stream(ids.split(","))
                .filter(s -> !s.isBlank())
                .map(Integer::valueOf)
                .collect(Collectors.toList());
        if (!idList.isEmpty()) {
            adminMapper.deleteByIds(idList);
        }
        return DataInfo.ok(null);
    }
}

