package com.yx.domain;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class LendList {
    private Integer id;
    private Integer bookId;
    private Integer readerId;
    private LocalDateTime lendDate;
    private LocalDateTime backDate;
    private Integer backType;
    private String exceptRemarks;

    private BookInfo bookInfo;
    private ReaderInfo readerInfo;
}

