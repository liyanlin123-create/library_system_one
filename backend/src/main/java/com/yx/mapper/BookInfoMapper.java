package com.yx.mapper;

import com.yx.domain.BookTypeCountRow;
import com.yx.domain.BookInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface BookInfoMapper {
    List<BookInfo> queryAll(@Param("isbn") String isbn,
                            @Param("name") String name,
                            @Param("typeId") Integer typeId);

    int insert(BookInfo bookInfo);

    int update(BookInfo bookInfo);

    int deleteByIds(@Param("ids") List<Integer> ids);

    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    List<BookTypeCountRow> getBookCountByType();
}

