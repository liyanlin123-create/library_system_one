package com.yx.mapper;

import com.yx.domain.Notice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface NoticeMapper {
    List<Notice> queryAll(@Param("topic") String topic);

    Notice findById(@Param("id") Integer id);

    int insert(Notice notice);

    int deleteByIds(@Param("ids") List<Integer> ids);
}

