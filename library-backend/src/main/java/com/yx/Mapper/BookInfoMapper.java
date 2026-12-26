package com.yx.Mapper;

import org.apache.ibatis.annotations.Param;

public interface BookInfoMapper {

    int updateStatus(@Param("id") Integer id,
                     @Param("status") Integer status);
}
