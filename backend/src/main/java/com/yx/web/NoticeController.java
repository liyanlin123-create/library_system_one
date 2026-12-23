package com.yx.web;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.yx.common.Constants;
import com.yx.common.DataInfo;
import com.yx.domain.Admin;
import com.yx.domain.Notice;
import com.yx.mapper.NoticeMapper;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notices")
public class NoticeController {
    private final NoticeMapper noticeMapper;

    public NoticeController(NoticeMapper noticeMapper) {
        this.noticeMapper = noticeMapper;
    }

    @GetMapping
    public DataInfo<List<Notice>> list(@RequestParam(defaultValue = "1") int pageNum,
                                       @RequestParam(defaultValue = "10") int limit,
                                       @RequestParam(required = false) String topic) {
        PageHelper.startPage(pageNum, limit);
        List<Notice> list = noticeMapper.queryAll(topic);
        PageInfo<Notice> pageInfo = PageInfo.of(list);
        return DataInfo.ok(list, pageInfo.getTotal());
    }

    @GetMapping("/{id}")
    public DataInfo<Notice> detail(@PathVariable Integer id) {
        Notice n = noticeMapper.findById(id);
        return DataInfo.ok(n);
    }

    @PostMapping
    public DataInfo<Void> create(@Valid @RequestBody Notice notice, HttpSession session) {
        Object type = session.getAttribute(Constants.SESSION_TYPE);
        Object user = session.getAttribute(Constants.SESSION_USER);
        if (!"admin".equals(type) || !(user instanceof Admin admin)) {
            return DataInfo.fail("无权限");
        }
        Notice toSave = new Notice();
        toSave.setTopic(notice.getTopic());
        toSave.setContent(notice.getContent());
        toSave.setAuthor(admin.getUsername());
        toSave.setCreateDate(LocalDateTime.now());
        noticeMapper.insert(toSave);
        return DataInfo.ok(null);
    }

    @DeleteMapping
    public DataInfo<Void> delete(@RequestParam String ids) {
        List<Integer> idList = Arrays.stream(ids.split(","))
                .filter(s -> !s.isBlank())
                .map(Integer::valueOf)
                .collect(Collectors.toList());
        if (!idList.isEmpty()) {
            noticeMapper.deleteByIds(idList);
        }
        return DataInfo.ok(null);
    }
}

