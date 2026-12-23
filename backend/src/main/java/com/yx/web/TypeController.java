package com.yx.web;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.yx.common.DataInfo;
import com.yx.domain.TypeInfo;
import com.yx.mapper.TypeInfoMapper;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/types")
public class TypeController {
    private final TypeInfoMapper typeInfoMapper;

    public TypeController(TypeInfoMapper typeInfoMapper) {
        this.typeInfoMapper = typeInfoMapper;
    }

    @GetMapping
    public DataInfo<List<TypeInfo>> list(@RequestParam(defaultValue = "1") int pageNum,
                                         @RequestParam(defaultValue = "10") int limit,
                                         @RequestParam(required = false) String name) {
        PageHelper.startPage(pageNum, limit);
        List<TypeInfo> list = typeInfoMapper.queryAll(name);
        PageInfo<TypeInfo> pageInfo = PageInfo.of(list);
        return DataInfo.ok(list, pageInfo.getTotal());
    }

    @GetMapping("/options")
    public DataInfo<List<TypeInfo>> options() {
        return DataInfo.ok(typeInfoMapper.findAll());
    }

    @PostMapping
    public DataInfo<Void> create(@Valid @RequestBody TypeInfo typeInfo) {
        typeInfoMapper.insert(typeInfo);
        return DataInfo.ok(null);
    }

    @PutMapping("/{id}")
    public DataInfo<Void> update(@PathVariable Integer id, @Valid @RequestBody TypeInfo typeInfo) {
        typeInfo.setId(id);
        typeInfoMapper.update(typeInfo);
        return DataInfo.ok(null);
    }

    @DeleteMapping
    public DataInfo<Void> delete(@RequestParam String ids) {
        List<Integer> idList = Arrays.stream(ids.split(","))
                .filter(s -> !s.isBlank())
                .map(Integer::valueOf)
                .collect(Collectors.toList());
        if (!idList.isEmpty()) {
            typeInfoMapper.deleteByIds(idList);
        }
        return DataInfo.ok(null);
    }
}

