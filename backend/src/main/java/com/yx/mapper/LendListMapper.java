package com.yx.mapper;

import com.yx.domain.LendList;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface LendListMapper {
    List<LendList> queryAll(@Param("readerNumber") String readerNumber,
                            @Param("name") String name,
                            @Param("backType") Integer backType,
                            @Param("status") Integer status);

    int insertOne(@Param("bookId") Integer bookId,
                  @Param("readerId") Integer readerId,
                  @Param("lendDate") LocalDateTime lendDate);

    int returnByIds(@Param("lendIds") List<Integer> lendIds,
                    @Param("backDate") LocalDateTime backDate,
                    @Param("backType") Integer backType);

    int returnException(@Param("id") Integer id,
                        @Param("backDate") LocalDateTime backDate,
                        @Param("backType") Integer backType,
                        @Param("exceptRemarks") String exceptRemarks);

    int deleteByIds(@Param("lendIds") List<Integer> lendIds);

    List<LendList> timelineByBookId(@Param("bookId") Integer bookId);

    List<LendList> timelineByReaderId(@Param("readerId") Integer readerId);
}

