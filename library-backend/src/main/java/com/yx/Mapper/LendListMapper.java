package com.yx.mapper;

import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Description: `LendListMapper`
 */
public interface LendListMapper {

    int insertOne(@Param("bookId") Integer bookId,
                  @Param("readerId") Integer readerId,
                  @Param("lendDate") LocalDateTime lendDate);


    int returnByIds(@Param("lendIds") List<Integer> lendIds,
                    @Param("backDate") LocalDateTime backDate,
                    @Param("backType") Integer backType);



}
