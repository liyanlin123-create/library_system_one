package com.yx.web;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.yx.common.Constants;
import com.yx.common.DataInfo;
import com.yx.domain.LendList;
import com.yx.domain.ReaderInfo;
import com.yx.mapper.LendListMapper;
import com.yx.service.LendService;
import com.yx.web.dto.LendCreateRequest;
import com.yx.web.dto.LendReturnExceptionRequest;
import com.yx.web.dto.LendReturnRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/lends")
public class LendController {
    private final LendListMapper lendListMapper;
    private final LendService lendService;

    public LendController(LendListMapper lendListMapper, LendService lendService) {
        this.lendListMapper = lendListMapper;
        this.lendService = lendService;
    }

    @GetMapping
    public DataInfo<List<LendList>> list(@RequestParam(defaultValue = "1") int pageNum,
                                         @RequestParam(defaultValue = "10") int limit,
                                         @RequestParam(required = false) String readerNumber,
                                         @RequestParam(required = false) String name,
                                         @RequestParam(required = false) Integer backType,
                                         @RequestParam(required = false) Integer status) {
        PageHelper.startPage(pageNum, limit);
        List<LendList> list = lendListMapper.queryAll(readerNumber, name, backType, status);
        PageInfo<LendList> pageInfo = PageInfo.of(list);
        return DataInfo.ok(list, pageInfo.getTotal());
    }

    @PostMapping
    public DataInfo<Void> lend(@Valid @RequestBody LendCreateRequest req) {
        lendService.lendBooks(req.getReaderNumber(), req.getBookIds());
        return DataInfo.ok(null);
    }

    @PostMapping("/return")
    public DataInfo<Void> returnBooks(@Valid @RequestBody LendReturnRequest req) {
        lendService.returnBooks(req.getLendIds(), req.getBookIds(), 0);
        return DataInfo.ok(null);
    }

    @PostMapping("/return-exception")
    public DataInfo<Void> returnException(@Valid @RequestBody LendReturnExceptionRequest req) {
        lendService.returnException(req.getId(), req.getBookId(), req.getBackType(), req.getExceptRemarks());
        return DataInfo.ok(null);
    }

    @DeleteMapping
    public DataInfo<Void> delete(@RequestParam String lendIds, @RequestParam String bookIds) {
        List<Integer> lendIdList = Arrays.stream(lendIds.split(","))
                .filter(s -> !s.isBlank())
                .map(Integer::valueOf)
                .collect(Collectors.toList());
        List<Integer> bookIdList = Arrays.stream(bookIds.split(","))
                .filter(s -> !s.isBlank())
                .map(Integer::valueOf)
                .collect(Collectors.toList());
        if (!lendIdList.isEmpty()) {
            lendService.deleteLends(lendIdList, bookIdList);
        }
        return DataInfo.ok(null);
    }

    @GetMapping("/timeline")
    public DataInfo<List<LendList>> timeline(@RequestParam String flag, @RequestParam Integer id) {
        if ("book".equals(flag)) {
            return DataInfo.ok(lendListMapper.timelineByBookId(id));
        }
        if ("user".equals(flag)) {
            return DataInfo.ok(lendListMapper.timelineByReaderId(id));
        }
        throw new IllegalArgumentException("flag 只能是 book 或 user");
    }

    @GetMapping("/timeline/me")
    public DataInfo<List<LendList>> myTimeline(HttpSession session) {
        Object type = session.getAttribute(Constants.SESSION_TYPE);
        Object user = session.getAttribute(Constants.SESSION_USER);
        if (!"reader".equals(type) || !(user instanceof ReaderInfo r)) {
            return DataInfo.fail("无权限");
        }
        return DataInfo.ok(lendListMapper.timelineByReaderId(r.getId()));
    }
}

