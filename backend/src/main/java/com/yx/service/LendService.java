package com.yx.service;

import com.yx.domain.ReaderInfo;
import com.yx.mapper.BookInfoMapper;
import com.yx.mapper.LendListMapper;
import com.yx.mapper.ReaderInfoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class LendService {
    private final LendListMapper lendListMapper;
    private final ReaderInfoMapper readerInfoMapper;
    private final BookInfoMapper bookInfoMapper;

    public LendService(LendListMapper lendListMapper, ReaderInfoMapper readerInfoMapper, BookInfoMapper bookInfoMapper) {
        this.lendListMapper = lendListMapper;
        this.readerInfoMapper = readerInfoMapper;
        this.bookInfoMapper = bookInfoMapper;
    }

    @Transactional
    public void lendBooks(String readerNumber, List<Integer> bookIds) {
        ReaderInfo reader = readerInfoMapper.findByReaderNumber(readerNumber);
        if (reader == null) {
            throw new IllegalArgumentException("卡号信息不存在");
        }
        LocalDateTime now = LocalDateTime.now();
        for (Integer bookId : bookIds) {
            lendListMapper.insertOne(bookId, reader.getId(), now);
            bookInfoMapper.updateStatus(bookId, 1);
        }
    }

    @Transactional
    public void returnBooks(List<Integer> lendIds, List<Integer> bookIds, Integer backType) {
        LocalDateTime now = LocalDateTime.now();
        lendListMapper.returnByIds(lendIds, now, backType);
        for (Integer bookId : bookIds) {
            bookInfoMapper.updateStatus(bookId, 0);
        }
    }

    @Transactional
    public void returnException(Integer lendId, Integer bookId, Integer backType, String exceptRemarks) {
        LocalDateTime now = LocalDateTime.now();
        lendListMapper.returnException(lendId, now, backType, exceptRemarks);
        bookInfoMapper.updateStatus(bookId, 0);
    }

    @Transactional
    public void deleteLends(List<Integer> lendIds, List<Integer> bookIds) {
        lendListMapper.deleteByIds(lendIds);
        for (Integer bookId : bookIds) {
            bookInfoMapper.updateStatus(bookId, 0);
        }
    }
}

