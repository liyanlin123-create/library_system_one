package com.yx.service;

import com.yx.domain.ReaderInfo;
import com.yx.mapper.BookInfoMapper;
import com.yx.mapper.LendListMapper;
import com.yx.mapper.ReaderInfoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Description: 借阅Service
 */
@Service
public class LendService {

    private final ReaderInfoMapper readerInfoMapper;
    private final LendListMapper lendListMapper;
    private final BookInfoMapper bookInfoMapper;

    public LendService(ReaderInfoMapper readerInfoMapper,
                       LendListMapper lendListMapper,
                       BookInfoMapper bookInfoMapper) {
        this.readerInfoMapper = readerInfoMapper;
        this.lendListMapper = lendListMapper;
        this.bookInfoMapper = bookInfoMapper;
    }

    /**
     * 借书：为读者登记借阅记录，并把对应图书状态置为「已借出」。
     *
     * @param readerNumber 读者卡号
     * @param bookIds      要借的图书 ID 列表
     */
    @Transactional(rollbackFor = Exception.class)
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
}
