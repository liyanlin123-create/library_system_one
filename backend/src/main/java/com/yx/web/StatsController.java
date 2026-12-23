package com.yx.web;

import com.yx.common.DataInfo;
import com.yx.domain.BookTypeCountRow;
import com.yx.mapper.BookInfoMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stats")
public class StatsController {
    private final BookInfoMapper bookInfoMapper;

    public StatsController(BookInfoMapper bookInfoMapper) {
        this.bookInfoMapper = bookInfoMapper;
    }

    @GetMapping("/books-by-type")
    public DataInfo<List<BookTypeCountRow>> booksByType() {
        return DataInfo.ok(bookInfoMapper.getBookCountByType());
    }
}

