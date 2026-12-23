package com.yx.web;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.yx.common.DataInfo;
import com.yx.domain.BookInfo;
import com.yx.mapper.BookInfoMapper;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final BookInfoMapper bookInfoMapper;

    public BookController(BookInfoMapper bookInfoMapper) {
        this.bookInfoMapper = bookInfoMapper;
    }

    @GetMapping
    public DataInfo<List<BookInfo>> list(@RequestParam(defaultValue = "1") int pageNum,
                                         @RequestParam(defaultValue = "10") int limit,
                                         @RequestParam(required = false) String isbn,
                                         @RequestParam(required = false) String name,
                                         @RequestParam(required = false) Integer typeId) {
        PageHelper.startPage(pageNum, limit);
        List<BookInfo> list = bookInfoMapper.queryAll(isbn, name, typeId);
        PageInfo<BookInfo> pageInfo = PageInfo.of(list);
        return DataInfo.ok(list, pageInfo.getTotal());
    }

    @PostMapping
    public DataInfo<Void> create(@Valid @RequestBody BookInfo bookInfo) {
        if (bookInfo.getStatus() == null) {
            bookInfo.setStatus(0);
        }
        bookInfoMapper.insert(bookInfo);
        return DataInfo.ok(null);
    }

    @PutMapping("/{id}")
    public DataInfo<Void> update(@PathVariable Integer id, @Valid @RequestBody BookInfo bookInfo) {
        bookInfo.setId(id);
        if (bookInfo.getStatus() == null) {
            bookInfo.setStatus(0);
        }
        bookInfoMapper.update(bookInfo);
        return DataInfo.ok(null);
    }

    @DeleteMapping
    public DataInfo<Void> delete(@RequestParam String ids) {
        List<Integer> idList = Arrays.stream(ids.split(","))
                .filter(s -> !s.isBlank())
                .map(Integer::valueOf)
                .collect(Collectors.toList());
        if (!idList.isEmpty()) {
            bookInfoMapper.deleteByIds(idList);
        }
        return DataInfo.ok(null);
    }
}

