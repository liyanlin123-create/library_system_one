package com.yx.mapper;

import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

/**
 * @Description: `LendListMapper`
 */
public interface LendListMapper {

    int insertOne(@Param("bookId") Integer bookId,
                  @Param("readerId") Integer readerId,
                  @Param("lendDate") LocalDateTime lendDate);

}
