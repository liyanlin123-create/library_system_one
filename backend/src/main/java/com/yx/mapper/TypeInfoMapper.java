package com.yx.mapper;

import com.yx.domain.TypeInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TypeInfoMapper {
    List<TypeInfo> queryAll(@Param("name") String name);

    List<TypeInfo> findAll();

    int insert(TypeInfo typeInfo);

    int update(TypeInfo typeInfo);

    int deleteByIds(@Param("ids") List<Integer> ids);
}

