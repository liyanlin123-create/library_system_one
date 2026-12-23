package com.yx.mapper;

import com.yx.domain.Admin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AdminMapper {

    List<Admin> queryAll(@Param("username") String username,
                         @Param("adminType") Integer adminType);

    Admin findByUsername(@Param("username") String username);

    int insert(Admin admin);

    int updatePassword(@Param("id") Integer id, @Param("password") String password);

    int deleteByIds(@Param("ids") List<Integer> ids);
}
