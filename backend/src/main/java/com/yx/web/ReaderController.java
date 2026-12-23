package com.yx.web;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.yx.common.DataInfo;
import com.yx.domain.ReaderInfo;
import com.yx.mapper.ReaderInfoMapper;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/readers")
public class ReaderController {
    private final ReaderInfoMapper readerInfoMapper;

    public ReaderController(ReaderInfoMapper readerInfoMapper) {
        this.readerInfoMapper = readerInfoMapper;
    }

    @GetMapping
    public DataInfo<List<ReaderInfo>> list(@RequestParam(defaultValue = "1") int pageNum,
                                           @RequestParam(defaultValue = "10") int limit,
                                           @RequestParam(required = false) String readerNumber,
                                           @RequestParam(required = false) String username,
                                           @RequestParam(required = false) String tel) {
        PageHelper.startPage(pageNum, limit);
        List<ReaderInfo> list = readerInfoMapper.queryAll(readerNumber, username, tel);
        PageInfo<ReaderInfo> pageInfo = PageInfo.of(list);
        list.forEach(r -> r.setPassword(null));
        return DataInfo.ok(list, pageInfo.getTotal());
    }

    @PostMapping
    public DataInfo<Void> create(@Valid @RequestBody ReaderInfo readerInfo) {
        ReaderInfo toSave = new ReaderInfo();
        toSave.setUsername(readerInfo.getUsername());
        toSave.setPassword("123456");
        toSave.setRealName(readerInfo.getRealName());
        toSave.setSex(readerInfo.getSex());
        toSave.setBirthday(readerInfo.getBirthday());
        toSave.setAddress(readerInfo.getAddress());
        toSave.setTel(readerInfo.getTel());
        toSave.setEmail(readerInfo.getEmail());
        toSave.setRegisterDate(readerInfo.getRegisterDate() != null ? readerInfo.getRegisterDate() : LocalDateTime.now());
        toSave.setReaderNumber(readerInfo.getReaderNumber());
        readerInfoMapper.insert(toSave);
        return DataInfo.ok(null);
    }

    @PutMapping("/{id}")
    public DataInfo<Void> update(@PathVariable Integer id, @Valid @RequestBody ReaderInfo readerInfo) {
        readerInfo.setId(id);
        readerInfoMapper.update(readerInfo);
        return DataInfo.ok(null);
    }

    @DeleteMapping
    public DataInfo<Void> delete(@RequestParam String ids) {
        List<Integer> idList = Arrays.stream(ids.split(","))
                .filter(s -> !s.isBlank())
                .map(Integer::valueOf)
                .collect(Collectors.toList());
        if (!idList.isEmpty()) {
            readerInfoMapper.deleteByIds(idList);
        }
        return DataInfo.ok(null);
    }
}

