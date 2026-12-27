package com.yx.mapper;
import com.yx.domain.BookTypeCountRow;
import com.yx.domain.ReaderInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
@Mapper
public interface ReaderInfoMapper {
    List<ReaderInfo>
    queryAll(@Param("readerNumber") String
                     readerNumber,

             @Param("username") String username,
             @Param("tel")
             String tel);
    ReaderInfo
    findByUsername(@Param("username") String
                           username);
    ReaderInfo
    findByReaderNumber(@Param("readerNumber")
                       String readerNumber);
    int insert(ReaderInfo readerInfo);
    int update(ReaderInfo readerInfo);
    int updatePassword(@Param("id") Integer
                               id, @Param("password") String password);
    int deleteByIds(@Param("ids")
                    List<Integer> ids);

    List<BookTypeCountRow> getBookCountByType();


}