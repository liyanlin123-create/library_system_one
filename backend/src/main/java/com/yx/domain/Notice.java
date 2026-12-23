package com.yx.domain;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Notice {
    private Integer id;
    private String topic;
    private String content;
    private String author;
    private LocalDateTime createDate;
}

